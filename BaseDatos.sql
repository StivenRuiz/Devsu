-- Ejecutar con psql conectado a la base correspondiente.
-- psql -d customer_db -v customer_schema=1 -f BaseDatos.sql
-- psql -d account_db -v account_schema=1 -f BaseDatos.sql
\set ON_ERROR_STOP on
\if :{?customer_schema}
    \ir database/customer/001-schema.sql
    \ir database/customer/002-outbox.sql
\elif :{?account_schema}
    \ir database/account/001-schema.sql
    \ir database/account/002-movements.sql
\else
    \echo Indica -v customer_schema=1 o -v account_schema=1
    \quit
\endif
