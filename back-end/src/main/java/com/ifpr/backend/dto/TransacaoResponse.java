package com.ifpr.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.ifpr.backend.enums.TipoTransacao;
import com.ifpr.backend.model.Transacao;

public record TransacaoResponse(
        Long id,
        TipoTransacao tipo,
        BigDecimal valor,
        String descricao,
        LocalDate data,
        LocalDateTime criadoEm,
        Long carteiraId,
        Long categoriaId,
        CarteiraResumo carteira,
        CategoriaResponse categoria,
        UsuarioResumo criadoPor) {

    public static TransacaoResponse de(Transacao transacao) {
        return new TransacaoResponse(
                transacao.getId(),
                transacao.getTipo(),
                transacao.getValor(),
                transacao.getDescricao(),
                transacao.getData(),
                transacao.getCriadoEm(),
                transacao.getCarteira() != null ? transacao.getCarteira().getId() : null,
                transacao.getCategoria() != null ? transacao.getCategoria().getId() : null,
                CarteiraResumo.de(transacao.getCarteira()),
                CategoriaResponse.de(transacao.getCategoria()),
                UsuarioResumo.de(transacao.getCriadoPor()));
    }
}
