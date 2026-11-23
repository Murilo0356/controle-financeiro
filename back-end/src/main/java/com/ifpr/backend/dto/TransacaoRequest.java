package com.ifpr.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.ifpr.backend.enums.TipoTransacao;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;

public record TransacaoRequest(
        TipoTransacao tipo,

        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
        @Digits(integer = 13, fraction = 2, message = "Valor inválido")
        BigDecimal valor,

        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
        String descricao,

        LocalDate data,

        Long carteiraId,

        IdRef carteira,

        @JsonAlias({"categoryId", "category_id"})
        Long categoriaId,

        IdRef categoria) {
}
