package com.ifpr.backend.dto;

import com.ifpr.backend.enums.TipoTransacao;
import com.ifpr.backend.model.Categoria;

public record CategoriaResponse(
        Long id,
        String nome,
        TipoTransacao tipo,
        String cor,
        String icone) {

    public static CategoriaResponse de(Categoria categoria) {
        if (categoria == null) return null;
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNome(),
                categoria.getTipo(),
                categoria.getCor(),
                categoria.getIcone());
    }
}
