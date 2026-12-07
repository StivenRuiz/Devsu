package com.bank.account.infrastructure.rest;

import com.bank.account.domain.Movement;
import com.bank.account.infrastructure.rest.MovementController.MovementResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
interface MovementMapper {
    @Mapping(target = "movimientoId", source = "id")
    @Mapping(target = "cuentaId", source = "accountId")
    @Mapping(target = "fecha", source = "date")
    @Mapping(target = "tipo", source = "type")
    @Mapping(target = "valor", source = "amount")
    @Mapping(target = "saldoAnterior", source = "previousBalance")
    @Mapping(target = "saldoDisponible", source = "balance")
    @Mapping(target = "descripcion", source = "description")
    MovementResponse toResponse(Movement source);
}
