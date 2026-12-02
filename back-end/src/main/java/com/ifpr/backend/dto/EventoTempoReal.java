package com.ifpr.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ifpr.backend.enums.TipoEventoTempoReal;

public record EventoTempoReal(
        TipoEventoTempoReal tipo,
        Long carteiraId,
        String carteiraNome,
        BigDecimal saldo,
        UsuarioResumo autor,
        TransacaoResponse transacao,
        UsuarioResumo afetado,
        LocalDateTime em) {
}
