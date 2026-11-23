package com.ifpr.backend.dto;

import com.ifpr.backend.model.Usuario;

public record UsuarioResumo(Long id, String nome) {

    public static UsuarioResumo de(Usuario usuario) {
        if (usuario == null) return null;
        return new UsuarioResumo(usuario.getId(), usuario.getNome());
    }
}
