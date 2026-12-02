package com.ifpr.backend.dto;

import java.math.BigDecimal;

public record TotalCategoria(
        Long categoriaId,
        String nome,
        String cor,
        BigDecimal total,
        BigDecimal percentual) {
}
