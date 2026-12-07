# DevsuPrueba

Prueba técnica de microservicios bancarios. `customer-service` administra personas
y clientes. `account-service` administra cuentas, movimientos y estados de cuenta.
Cada servicio tiene su propia base PostgreSQL. Kafka propaga los cambios de clientes
a una proyección local en el servicio de cuentas.

## Despliegue local

Requiere JDK 21 y Docker Compose. Maven Wrapper fija la versión de Maven.
Desde la raíz del repositorio, ejecuta estos comandos en una terminal Bash.

```sh
./mvnw verify

read -rsp 'Contraseña local de clientes: ' CUSTOMER_DB_PASSWORD
printf '\n'
read -rsp 'Contraseña local de cuentas: ' ACCOUNT_DB_PASSWORD
printf '\n'
export CUSTOMER_DB_PASSWORD ACCOUNT_DB_PASSWORD

docker compose --profile app up -d --build --wait
```

En Windows, usa `mvnw.cmd verify` para compilar. Las aplicaciones escuchan en
`127.0.0.1:8091` (clientes) y `127.0.0.1:8092` (cuentas).
`CUSTOMER_HTTP_PORT` y `ACCOUNT_HTTP_PORT` permiten cambiar los puertos publicados.
Cada servicio expone `/actuator/health`.

Para desarrollar sin contenerizar las aplicaciones, levanta la infraestructura con
`docker compose up -d --build --wait customer-db account-db kafka` y ejecuta
`./mvnw -pl customer-service spring-boot:run` y
`./mvnw -pl account-service spring-boot:run` en terminales con las contraseñas
exportadas. PostgreSQL usa los puertos locales 5432 y 5433, y Kafka usa 9092.
Puedes cambiar esos puertos con `CUSTOMER_DB_PORT`, `ACCOUNT_DB_PORT` y
`KAFKA_PORT`. Si cambias el puerto de Kafka, configura también
`KAFKA_BOOTSTRAP_SERVERS=localhost:<puerto>` al ejecutar Spring Boot localmente.

`docker compose --profile app down` detiene los contenedores y conserva los
volúmenes. Las imágenes Docker inicializan el esquema al crear cada volumen.
[BaseDatos.sql](BaseDatos.sql) permite cargar el mismo esquema en instalaciones
manuales con `psql`.

Si ya tienes los volúmenes de un incremento anterior, aplica los scripts nuevos
sin borrar datos. Detén primero las aplicaciones que usen esas bases.

```sh
docker compose exec -T customer-db psql -U customer -d customer_db -v ON_ERROR_STOP=1 < database/customer/002-outbox.sql
docker compose exec -T account-db psql -U account -d account_db -v ON_ERROR_STOP=1 < database/account/002-movements.sql
```

La primera ejecución de la migración de clientes también encola los clientes que
ya existían, para reconstruir su proyección en el servicio de cuentas.

## API

| Método | Ruta | Comportamiento |
| --- | --- | --- |
| POST, GET | `/api/clientes` | Crear y listar clientes |
| GET, PUT, DELETE | `/api/clientes/{id}` | Consultar, reemplazar y eliminar. PUT recibe el cuerpo completo |
| POST, GET | `/api/cuentas` | Abrir cuentas y consultar el listado paginado |
| GET, PUT | `/api/cuentas/{id}` | Consultar y modificar número, tipo y estado |
| POST, GET | `/api/movimientos` | Registrar y listar movimientos |
| GET, PUT | `/api/movimientos/{id}` | Consultar y actualizar la descripción |
| GET | `/api/reportes?fecha=2022-02-08,2022-02-10&cliente=1` | Estado de cuenta por cliente y rango inclusivo |

Ejemplo de creación de cliente con los datos de la prueba.

```sh
curl -fsS http://localhost:8091/api/clientes \
  -H 'Content-Type: application/json' \
  -d '{"nombre":"Jose Lema","genero":"Masculino","edad":30,"identificacion":"PRUEBA-JOSE","direccion":"Otavalo sn y principal","telefono":"098254785","contrasena":"1234","estado":true}'
```

Usa el `clienteId` de la respuesta para abrir una cuenta. Las contraseñas se
guardan con BCrypt y se omiten de las respuestas y de los eventos.

```json
{"numeroCuenta":"478758","tipo":"AHORROS","saldoInicial":2000,"estado":true,"clienteId":1}
```

El listado de cuentas usa `GET /api/cuentas?page=1&size=20`. `page` comienza
en 1 y `size` admite de 1 a 100 registros. La respuesta incluye las cuentas
ordenadas por ID en `content` y los totales en `page`.
Para pasar a la segunda página, usa `page=2`. El metadato `page.number` también comienza en 1.

Los movimientos reciben un importe positivo para depósitos y negativo para
retiros. Usa el `cuentaId` devuelto al abrir la cuenta.

```json
{"cuentaId":1,"fecha":"2022-02-10","valor":-575,"descripcion":"Retiro de ejemplo"}
```

Cada movimiento y su cambio de saldo se confirman en la misma transacción. El
bloqueo de la fila de la cuenta serializa retiros concurrentes. El saldo puede
llegar a cero. Un retiro sin fondos devuelve HTTP 409 con el detalle
`Saldo no disponible`. Se rechazan valores cero, movimientos en cuentas
inactivas y fechas anteriores al último movimiento de la misma cuenta.
PUT de movimientos recibe `{"descripcion":"Texto corregido"}`. El importe, la
fecha y los saldos registrados se conservan.

El reporte incluye las cuentas del cliente aunque no tengan movimientos en el
rango. Calcula el saldo al cierre con el último movimiento previo o del rango,
y usa el saldo de apertura si no hay movimientos hasta esa fecha. En el detalle,
`Saldo Inicial` representa el saldo anterior a ese movimiento. El nombre, el número y tipo de cuenta y el estado provienen de los datos actuales.

### Exportar estados de cuenta

`GET /api/reportes` devuelve JSON por defecto. Usa el mismo rango inclusivo
y el identificador interno del cliente con `formato=csv` o `formato=xlsx`
para descargar el reporte.

```sh
curl -f -o estado-de-cuenta.csv 'http://localhost:8092/api/reportes?fecha=2022-02-08,2022-02-10&cliente=2&formato=csv'
curl -f -o estado-de-cuenta.xlsx 'http://localhost:8092/api/reportes?fecha=2022-02-08,2022-02-10&cliente=2&formato=xlsx'
```

En CMD de Windows, usa comillas dobles alrededor de la URL. En Postman,
usa **Send and Download** para guardar el archivo. La exportación incluye
una fila por movimiento y una fila con el saldo al cierre para cada cuenta
sin movimientos en el rango. Apache Commons CSV escribe el archivo de texto
UTF-8 y Apache POI genera el libro Excel.

Los servicios usan MapStruct para convertir las entidades de clientes, cuentas
y movimientos en sus DTO de respuesta. Maven genera los mapeadores al compilar.

### Validación y errores HTTP

Los modelos de entrada de ambos servicios declaran sus restricciones con
Jakarta Bean Validation. Spring deserializa los cuerpos JSON y ejecuta
`@Valid` antes de llamar a la lógica de negocio. Para el reporte, Spring MVC
enlaza la consulta al modelo `ReportQuery` mediante `@ModelAttribute` y
`WebDataBinder`. Los dos valores de `fecha` se convierten a `LocalDate` y
`cliente` se convierte a un ID numérico positivo.

Cada servicio centraliza los errores HTTP en un `@RestControllerAdvice`
basado en `ResponseEntityExceptionHandler`. Los errores de validación y
conversión y los errores de negocio se devuelven como
`application/problem+json`.

| Estado | Cuándo se devuelve |
| --- | --- |
| 400 | Campo inválido, JSON ilegible o parámetro de formato incorrecto |
| 404 | Cliente, cuenta o movimiento inexistente |
| 409 | Duplicado, titular no disponible, saldo insuficiente u otro conflicto con el estado actual |

Los errores de validación incluyen `campos` y `errores` con el nombre y
mensaje de cada campo. Las respuestas omiten los valores rechazados,
incluidas las contraseñas. La verificación de fondos se hace dentro de
la transacción de registro del movimiento.

## Comunicación y alcance del despliegue

El servicio de clientes escribe un evento en una tabla outbox en la misma
transacción que modifica al cliente. Un publicador entrega los eventos a
`customer.events`, con el ID de cliente como clave. Si hay una falla al
publicar, el evento permanece pendiente. El consumidor aplica solo eventos más
recientes que la versión guardada para ese cliente, por lo que tolera
duplicados. Si falla la escritura de la proyección, el consumidor reintenta
el evento antes de avanzar. Una apertura de cuenta devuelve HTTP 409 mientras el cliente no
esté disponible en la proyección o si está inactivo. Darlo de baja conserva
las cuentas y sus movimientos y bloquea nuevas aperturas.

Ambos servicios usan Spring Data JPA. Los repositorios conservan consultas
nativas de PostgreSQL para el bloqueo del publicador outbox, la actualización
condicional de la proyección y el cálculo del saldo al cierre del reporte.

Compose usa un único broker Kafka para la prueba. Los listados de clientes y
movimientos devuelven todos los registros. Para un despliegue con más volumen
harían falta paginación en esos listados, monitoreo del retraso de eventos y un
plan de recuperación conjunto
para la proyección y sus offsets. La creación de movimientos no admite
claves de idempotencia.

## Pruebas

`./mvnw verify` ejecuta la prueba unitaria de dominio de `Customer`.
La [colección Postman](postman/Banking.postman_collection.json) cubre los datos
del enunciado y se debe ejecutar sobre bases de prueba nuevas. Con Newman,
usa una pausa entre solicitudes para la propagación de los eventos.

```sh
newman run postman/Banking.postman_collection.json --delay-request 750
```
