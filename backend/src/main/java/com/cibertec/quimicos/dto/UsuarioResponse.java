package com.cibertec.quimicos.dto;

import com.cibertec.quimicos.model.Usuario;

public record UsuarioResponse(Integer idUsuario, String username, String nombres, String rol, boolean activo) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getIdUsuario(), u.getUsername(), u.getNombres(), u.getRol(), u.isActivo());
    }
}
