package com.ifpr.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record InsightsRequest(
        @Min(value = 2000, message = "Ano inválido") @Max(value = 2100, message = "Ano inválido") Integer ano,
        @Min(value = 1, message = "Mês inválido") @Max(value = 12, message = "Mês inválido") Integer mes,
        @Min(value = 1, message = "Carteira inválida") Long carteiraId) {
}
