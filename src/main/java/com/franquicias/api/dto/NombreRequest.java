package com.franquicias.api.dto;

import jakarta.validation.constraints.NotBlank;

public record NombreRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre) {
}
