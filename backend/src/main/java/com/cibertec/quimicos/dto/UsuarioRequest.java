package com.cibertec.quimicos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(min = 4, max = 30, message = "El usuario debe tener entre 4 y 30 caracteres")
        String username,

        @Size(max = 50, message = "La contraseña admite máximo 50 caracteres")
        String password,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 100, message = "Los nombres admiten máximo 100 caracteres")
        String nombres,

        @NotBlank(message = "El rol es obligatorio")
        @Pattern(regexp = "SISTEMAS|LOGISTICA|PLANTA|OPERATIVO", message = "El rol debe ser SISTEMAS, LOGISTICA, PLANTA u OPERATIVO")
        String rol,

        @NotNull(message = "Debe indicar si el usuario está activo")
        Boolean activo) {
}
