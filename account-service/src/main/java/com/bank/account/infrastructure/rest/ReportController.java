package com.bank.account.infrastructure.rest;

import com.bank.account.application.ReportService;
import com.bank.account.infrastructure.rest.model.ReportQuery;
import jakarta.validation.Valid;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class ReportController {
    private static final Set<String> FORMATS = Set.of("json", "csv", "xlsx");
    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);
    private static final MediaType XLSX = MediaType.parseMediaType(
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ReportService reports;

    ReportController(ReportService reports) {
        this.reports = reports;
    }

    @InitBinder("reportQuery")
    void bindReportQuery(WebDataBinder binder) {
        binder.setDeclarativeBinding(true);
    }

    @GetMapping("/api/reportes")
    ResponseEntity<?> report(@Valid @ModelAttribute("reportQuery") ReportQuery query,
                             @RequestParam(defaultValue = "json") String formato) throws IOException {
        if (!FORMATS.contains(formato)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato inválido. Usa json, csv o xlsx");
        }
        var statement = reports.statement(query.cliente(), query.fecha().getFirst(), query.fecha().getLast());
        return switch (formato) {
            case "csv" -> attachment(statement.clienteId(), "csv", CSV, ReportExporter.csv(statement));
            case "xlsx" -> attachment(statement.clienteId(), "xlsx", XLSX, ReportExporter.xlsx(statement));
            default -> ResponseEntity.ok(statement);
        };
    }

    private ResponseEntity<byte[]> attachment(long customerId, String extension, MediaType type, byte[] bytes) {
        var filename = "estado-de-cuenta-" + customerId + "." + extension;
        return ResponseEntity.ok().contentType(type)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
            .body(bytes);
    }
}
