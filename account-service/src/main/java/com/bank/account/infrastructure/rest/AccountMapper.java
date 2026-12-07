package com.bank.account.infrastructure.rest;

import com.bank.account.domain.Account;
import com.bank.account.infrastructure.rest.AccountController.AccountResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
interface AccountMapper {
    @Mapping(target = "cuentaId", source = "id")
    @Mapping(target = "numeroCuenta", source = "accountNumber")
    @Mapping(target = "tipo", source = "accountType")
    @Mapping(target = "saldoInicial", source = "initialBalance")
    @Mapping(target = "saldoDisponible", source = "availableBalance")
    @Mapping(target = "estado", source = "active")
    @Mapping(target = "clienteId", source = "customerId")
    AccountResponse toResponse(Account source);
}
