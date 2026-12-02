package com.ifpr.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TotalDia(LocalDate data, BigDecimal receitas, BigDecimal despesas) {
}
