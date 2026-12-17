package com.cibertec.quimicos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ConsumoCorreccionRequest(
        @NotNull(message = "Los kg usados son obligatorios")
        @DecimalMin(value = "0.1", message = "Los kg usados deben ser 0.1 o más")
        @Digits(integer = 6, fraction = 1, message = "Los kg admiten solo un decimal")
        BigDecimal kg) {
}
