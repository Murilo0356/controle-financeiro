package com.ifpr.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

public record InsightsResponse(
        String resumo,
        List<String> destaques,
        List<String> sugestoes,
        String modelo,
        LocalDateTime geradoEm,
        boolean reaproveitada) {

    public InsightsResponse comoReaproveitada() {
        return new InsightsResponse(resumo, destaques, sugestoes, modelo, geradoEm, true);
    }
}
