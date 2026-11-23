package com.ifpr.backend.dto;

import com.ifpr.backend.model.Carteira;

public record CarteiraResumo(Long id, String nome) {

    public static CarteiraResumo de(Carteira carteira) {
        if (carteira == null) return null;
        return new CarteiraResumo(carteira.getId(), carteira.getNome());
    }
}
