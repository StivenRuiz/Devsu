package com.bank.account.infrastructure.rest.model;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

public record ReportQuery(
    @NotNull @Size(min = 2, max = 2)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) List<@NotNull LocalDate> fecha,
    @NotNull @Positive Long cliente
) {
    @AssertTrue(message = "La fecha inicial debe ser anterior o igual a la final")
    public boolean isFechaOrdenada() {
        return fecha == null || fecha.size() != 2 || fecha.stream().anyMatch(date -> date == null)
            || !fecha.getFirst().isAfter(fecha.getLast());
    }
}
