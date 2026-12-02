package com.ifpr.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ResumoMensalResponse(
        int ano,
        int mes,
        LocalDate inicio,
        LocalDate fim,
        Long carteiraId,
        BigDecimal totalReceitas,
        BigDecimal totalDespesas,
        BigDecimal saldoPeriodo,
        long quantidadeTransacoes,
        BigDecimal despesasMesAnterior,
        BigDecimal variacaoDespesasPercentual,
        List<TotalCategoria> despesasPorCategoria,
        List<TotalCategoria> receitasPorCategoria,
        List<TotalDia> evolucaoDiaria) {
}
