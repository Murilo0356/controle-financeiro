package com.ifpr.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ifpr.backend.enums.PapelCarteira;
import com.ifpr.backend.model.Carteira;

public record CarteiraResponse(
        Long id,
        String nome,
        String descricao,
        BigDecimal saldo,
        LocalDateTime criadoEm,
        UsuarioResumo dono,
        PapelCarteira papel) {

    public static CarteiraResponse de(Carteira carteira, PapelCarteira papel) {
        return new CarteiraResponse(
                carteira.getId(),
                carteira.getNome(),
                carteira.getDescricao(),
                carteira.getSaldo(),
                carteira.getCriadoEm(),
                UsuarioResumo.de(carteira.getDono()),
                papel);
    }
}
