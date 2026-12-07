package com.bank.customer.infrastructure.rest;

import com.bank.customer.domain.Customer;
import com.bank.customer.infrastructure.rest.CustomerController.CustomerResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
interface CustomerMapper {
    @Mapping(target = "clienteId", source = "id")
    @Mapping(target = "nombre", source = "name")
    @Mapping(target = "genero", source = "gender")
    @Mapping(target = "edad", source = "age")
    @Mapping(target = "identificacion", source = "identification")
    @Mapping(target = "direccion", source = "address")
    @Mapping(target = "telefono", source = "phone")
    @Mapping(target = "estado", source = "active")
    CustomerResponse toResponse(Customer source);
}
