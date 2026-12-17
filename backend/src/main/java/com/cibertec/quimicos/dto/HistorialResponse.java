package com.cibertec.quimicos.dto;

import com.cibertec.quimicos.model.Historial;

import java.time.LocalDateTime;

public record HistorialResponse(
        Integer idHistorial,
        LocalDateTime fechaHora,
        String username,
        String usuario,
        String rol,
        String modulo,
        String accion,
        Integer idRegistro,
        String detalle) {

    public static HistorialResponse de(Historial h) {
        return new HistorialResponse(h.getIdHistorial(), h.getFechaHora(), h.getUsuario().getUsername(),
                h.getUsuario().getNombres(), h.getUsuario().getRol(), h.getModulo(), h.getAccion(),
                h.getIdRegistro(), h.getDetalle());
    }
}
