package com.ifpr.backend.dto;

import java.time.LocalDateTime;

import com.ifpr.backend.enums.PapelCarteira;
import com.ifpr.backend.model.CarteiraMembro;

public record CarteiraMembroResponse(
        Long id,
        Long carteiraId,
        UsuarioResumo usuario,
        PapelCarteira papel,
        LocalDateTime entradoEm) {

    public static CarteiraMembroResponse de(CarteiraMembro membro) {
        return new CarteiraMembroResponse(
                membro.getId(),
                membro.getCarteira().getId(),
                UsuarioResumo.de(membro.getUsuario()),
                membro.getPapel(),
                membro.getEntradoEm());
    }
}
