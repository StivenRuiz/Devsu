package com.bank.account.infrastructure.rest;

import com.bank.account.application.ReportService.Statement;
import com.bank.account.application.ReportService.StatementAccount;
import com.bank.account.application.ReportService.StatementMovement;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.apache.commons.csv.CSVFormat;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

final class ReportExporter {
    private static final String[] HEADERS = {
        "Fecha", "Cliente", "Numero Cuenta", "Tipo", "Estado", "Saldo Apertura Cuenta",
        "Saldo Inicial", "Movimiento", "Saldo Disponible", "Saldo Al Cierre"
    };
    private static final CSVFormat CSV = CSVFormat.RFC4180.builder().setHeader(HEADERS).get();

    private ReportExporter() {
    }

    static byte[] csv(Statement statement) throws IOException {
        var output = new StringWriter();
        try (var printer = CSV.print(output)) {
            var rows = rows(statement).iterator();
            while (rows.hasNext()) {
                printer.printRecord(csvRow(rows.next()));
            }
        }
        return output.toString().getBytes(StandardCharsets.UTF_8);
    }

    static byte[] xlsx(Statement statement) throws IOException {
        try (var workbook = new XSSFWorkbook(); var output = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Estado de cuenta");
            sheet.createFreezePane(0, 1);
            var header = sheet.createRow(0);
            for (int column = 0; column < HEADERS.length; column++) {
                header.createCell(column).setCellValue(HEADERS[column]);
                sheet.setColumnWidth(column, (column == 1 ? 30 : 23) * 256);
            }
            int index = 1;
            var rows = rows(statement).iterator();
            while (rows.hasNext()) {
                var values = rows.next();
                var row = sheet.createRow(index++);
                for (int column = 0; column < values.length; column++) {
                    var value = values[column];
                    if (value instanceof BigDecimal amount && amount.stripTrailingZeros().precision() <= 15) {
                        row.createCell(column).setCellValue(amount.doubleValue());
                    } else if (value instanceof Boolean state) {
                        row.createCell(column).setCellValue(state);
                    } else if (value != null) {
                        row.createCell(column).setCellValue(value.toString());
                    }
                }
            }
            workbook.write(output);
            return output.toByteArray();
        }
    }

    private static Stream<Object[]> rows(Statement statement) {
        return statement.cuentas().stream().flatMap(account -> account.movimientos().isEmpty()
            ? Stream.<Object[]>of(row(statement, account, null))
            : account.movimientos().stream().map(movement -> row(statement, account, movement)));
    }

    private static Object[] row(Statement statement, StatementAccount account, StatementMovement movement) {
        return new Object[] {
            movement == null ? null : movement.fecha(), statement.cliente(), account.numeroCuenta(),
            account.tipo(), account.estado(), account.saldoAperturaCuenta(),
            movement == null ? null : movement.saldoAnterior(),
            movement == null ? null : movement.movimiento(),
            movement == null ? null : movement.saldoDisponible(),
            account.saldoAlCierre()
        };
    }

    private static Object[] csvRow(Object[] row) {
        // Only customer names and account numbers come directly from user input.
        row[1] = spreadsheetText((String) row[1]);
        row[2] = spreadsheetText((String) row[2]);
        return row;
    }

    private static String spreadsheetText(String value) {
        var trimmed = value.stripLeading();
        if ((!trimmed.isEmpty() && "=+-@＝＋－＠".indexOf(trimmed.charAt(0)) >= 0)
            || (!value.isEmpty() && "\t\r\n".indexOf(value.charAt(0)) >= 0)) {
            return "'" + value;
        }
        return value;
    }
}
