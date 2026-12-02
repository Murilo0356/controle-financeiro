
package com.ifpr.backend.dto;

import com.ifpr.backend.enums.PapelCarteira;

public record CarteiraMembroRequest(
        Long carteiraId,
        IdRef carteira,
        Long usuarioId,
        IdRef usuario,
        String email,
        PapelCarteira papel) {
}
