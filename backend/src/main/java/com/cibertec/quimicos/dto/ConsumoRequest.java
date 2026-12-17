package com.cibertec.quimicos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record ConsumoRequest(
        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 dígitos")
        String dni,

        @NotNull(message = "El químico es obligatorio")
        Integer idQuimico,

        @NotNull(message = "Los kg usados son obligatorios")
        @DecimalMin(value = "0.1", message = "Los kg usados deben ser 0.1 o más")
        @Digits(integer = 6, fraction = 1, message = "Los kg admiten solo un decimal")
        BigDecimal kg) {
}
