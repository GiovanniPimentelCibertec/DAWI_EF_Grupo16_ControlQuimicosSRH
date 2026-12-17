package com.cibertec.quimicos.dto;

import com.cibertec.quimicos.model.Quimico;

import java.math.BigDecimal;

public record QuimicoResponse(
        Integer idQuimico,
        String codigo,
        String nombre,
        String marca,
        BigDecimal litrosPorGalon,
        BigDecimal kgPorGalon,
        BigDecimal stockKg,
        BigDecimal stockMinimoKg,
        Integer leadTimeDias) {

    public static QuimicoResponse de(Quimico q) {
        return new QuimicoResponse(q.getIdQuimico(), q.getCodigo(), q.getNombre(), q.getMarca(),
                q.getLitrosPorGalon(), q.getKgPorGalon(), q.getStockKg(), q.getStockMinimoKg(), q.getLeadTimeDias());
    }
}
