package com.cibertec.quimicos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record IngresoRequest(
        @NotBlank(message = "El número de guía es obligatorio")
        @Size(max = 20, message = "El número de guía admite máximo 20 caracteres")
        String numeroGuia,

        @Size(max = 200, message = "La observación admite máximo 200 caracteres")
        String observacion,

        @NotEmpty(message = "Debe registrar al menos un químico")
        List<@NotNull(message = "Hay un químico sin datos en el ingreso") @Valid Detalle> detalles) {

    public record Detalle(
            @NotNull(message = "El químico es obligatorio")
            Integer idQuimico,

            @NotNull(message = "Los galones son obligatorios")
            @Min(value = 1, message = "Los galones deben ser al menos 1")
            @Max(value = 500, message = "Los galones admiten máximo 500")
            Integer galones) {
    }
}
