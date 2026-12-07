package com.bank.account.infrastructure.rest.model;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateMovement(@NotNull @Size(max = 250) String descripcion) {
    @JsonAnySetter
    public void rejectUnsupportedField(String field, JsonNode value) {
        throw new IllegalArgumentException("Solo se puede actualizar la descripción");
    }
}
