package com.cibertec.quimicos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record QuimicoRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 10, message = "El código admite máximo 10 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre admite máximo 80 caracteres")
        String nombre,

        @NotBlank(message = "La marca es obligatoria")
        @Size(max = 50, message = "La marca admite máximo 50 caracteres")
        String marca,

        @NotNull(message = "Los litros por galón son obligatorios")
        @DecimalMin(value = "0.01", message = "Los litros por galón deben ser mayores a cero")
        @Digits(integer = 4, fraction = 2, message = "Los litros por galón admiten hasta 9999 y dos decimales")
        BigDecimal litrosPorGalon,

        @NotNull(message = "Los kg por galón son obligatorios")
        @DecimalMin(value = "0.1", message = "Los kg por galón deben ser mayores a cero")
        @Digits(integer = 4, fraction = 1, message = "Los kg por galón admiten hasta 9999 y un decimal")
        BigDecimal kgPorGalon,

        @NotNull(message = "El stock mínimo es obligatorio")
        @DecimalMin(value = "0", message = "El stock mínimo no puede ser negativo")
        @Digits(integer = 6, fraction = 1, message = "El stock mínimo admite un decimal")
        BigDecimal stockMinimoKg,

        @NotNull(message = "El lead time es obligatorio")
        @Min(value = 1, message = "El lead time debe ser de al menos 1 día")
        @Max(value = 90, message = "El lead time admite máximo 90 días")
        Integer leadTimeDias) {
}
