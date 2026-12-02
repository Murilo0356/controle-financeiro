package com.ifpr.backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CarteiraRequest(
        @NotBlank(message = "Nome da carteira obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
        String descricao,

        @Digits(integer = 13, fraction = 2, message = "Saldo inválido")
        BigDecimal saldo) {
}
