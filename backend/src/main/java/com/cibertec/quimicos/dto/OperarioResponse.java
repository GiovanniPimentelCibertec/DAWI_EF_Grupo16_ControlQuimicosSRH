package com.cibertec.quimicos.dto;

import com.cibertec.quimicos.model.Operario;

public record OperarioResponse(Integer idOperario, String dni, String nombres, boolean activo) {

    public static OperarioResponse de(Operario o) {
        return new OperarioResponse(o.getIdOperario(), o.getDni(), o.getNombres(), o.isActivo());
    }
}
