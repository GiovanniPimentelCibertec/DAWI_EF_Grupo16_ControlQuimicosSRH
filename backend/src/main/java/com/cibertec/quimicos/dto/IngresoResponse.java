package com.cibertec.quimicos.dto;

import com.cibertec.quimicos.model.Ingreso;
import com.cibertec.quimicos.model.IngresoDetalle;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record IngresoResponse(
        Integer idIngreso,
        String numeroGuia,
        LocalDateTime fechaHora,
        String usuario,
        String observacion,
        Integer totalGalones,
        BigDecimal totalKg,
        List<IngresoDetalleResponse> detalles) {

    public static IngresoResponse de(Ingreso i) {
        int galones = i.getDetalles().stream().mapToInt(IngresoDetalle::getGalones).sum();
        BigDecimal kg = i.getDetalles().stream().map(IngresoDetalle::getKg).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new IngresoResponse(i.getIdIngreso(), i.getNumeroGuia(), i.getFechaHora(), i.getUsuario().getNombres(),
                i.getObservacion(), galones, kg, i.getDetalles().stream().map(IngresoDetalleResponse::de).toList());
    }
}
