package com.ifpr.backend.dto;

public record IdRef(Long id) {

    public static Long resolver(Long direto, IdRef referencia) {
        if (direto != null) return direto;
        return referencia != null ? referencia.id() : null;
    }
}
