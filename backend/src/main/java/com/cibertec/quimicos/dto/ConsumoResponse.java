package com.cibertec.quimicos.dto;

import com.cibertec.quimicos.model.Consumo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConsumoResponse(
        Integer idConsumo,
        LocalDateTime fechaHora,
        String turno,
        Integer idQuimico,
        String quimico,
        String dni,
        String operario,
        BigDecimal kg,
        BigDecimal stockKg) {

    public static ConsumoResponse de(Consumo c) {
        return new ConsumoResponse(c.getIdConsumo(), c.getFechaHora(), c.getTurno(), c.getQuimico().getIdQuimico(),
                c.getQuimico().getNombre(), c.getOperario().getDni(), c.getOperario().getNombres(), c.getKg(),
                c.getQuimico().getStockKg());
    }

    public ConsumoResponse conDniOculto() {
        String oculto = "*****" + dni.substring(dni.length() - 3);
        return new ConsumoResponse(idConsumo, fechaHora, turno, idQuimico, quimico, oculto, operario, kg, stockKg);
    }
}
