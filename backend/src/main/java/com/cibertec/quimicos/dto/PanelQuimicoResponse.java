package com.cibertec.quimicos.dto;

import java.math.BigDecimal;

public record PanelQuimicoResponse(
        Integer idQuimico,
        String codigo,
        String nombre,
        BigDecimal stockKg,
        BigDecimal stockGalones,
        BigDecimal stockMinimoKg,
        Integer leadTimeDias,
        BigDecimal consumoDiarioKg,
        BigDecimal puntoPedidoKg,
        BigDecimal diasCobertura,
        String estado,
        BigDecimal ingresadoKg,
        BigDecimal consumidoKg,
        BigDecimal consumoManana,
        BigDecimal consumoTarde,
        BigDecimal consumoNoche) {
}
