package com.bank.customer.infrastructure.rest.model;

import com.bank.customer.application.CustomerService;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
    @NotBlank @Size(max = 120) String nombre,
    @NotBlank @Size(max = 40) String genero,
    @NotNull @PositiveOrZero Integer edad,
    @NotBlank @Size(max = 40) String identificacion,
    @NotBlank @Size(max = 200) String direccion,
    @NotBlank @Size(max = 40) String telefono,
    @NotBlank @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String contrasena,
    @NotNull Boolean estado
) {
    public CustomerService.Details toDetails() {
        return new CustomerService.Details(nombre, genero, edad, identificacion, direccion,
            telefono, contrasena, estado);
    }

    @Override
    public String toString() {
        return "Customer request";
    }
}
