package com.bank.account.infrastructure.rest.model;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateMovement(
    @NotNull @Positive Long cuentaId,
    @NotNull @PastOrPresent LocalDate fecha,
    @NotNull @Digits(integer = 17, fraction = 2) BigDecimal valor,
    @Size(max = 250) String descripcion
) {
}
