package com.cibertec.quimicos.dto;

import com.cibertec.quimicos.model.IngresoDetalle;

import java.math.BigDecimal;

public record IngresoDetalleResponse(Integer idQuimico, String quimico, Integer galones, BigDecimal kg) {

    public static IngresoDetalleResponse de(IngresoDetalle d) {
        return new IngresoDetalleResponse(d.getQuimico().getIdQuimico(), d.getQuimico().getNombre(),
                d.getGalones(), d.getKg());
    }
}
