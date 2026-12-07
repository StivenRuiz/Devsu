package com.bank.account.infrastructure.rest.model;

import com.bank.account.domain.Account;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateAccount(
    @NotBlank @Size(max = 40) String numeroCuenta,
    @NotNull Account.Type tipo,
    @NotNull @PositiveOrZero @Digits(integer = 17, fraction = 2) BigDecimal saldoInicial,
    @NotNull Boolean estado,
    @NotNull @Positive Long clienteId
) {
}
