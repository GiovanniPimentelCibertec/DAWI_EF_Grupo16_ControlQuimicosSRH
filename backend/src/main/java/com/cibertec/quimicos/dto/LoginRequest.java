package com.cibertec.quimicos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(max = 30, message = "El usuario admite máximo 30 caracteres")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(max = 50, message = "La contraseña admite máximo 50 caracteres")
        String password) {
}
