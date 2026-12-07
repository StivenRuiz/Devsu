package com.bank.account.infrastructure.rest.model;

import com.bank.account.domain.Account;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateAccount(
    @NotBlank @Size(max = 40) String numeroCuenta,
    @NotNull Account.Type tipo,
    @NotNull Boolean estado
) {
}
