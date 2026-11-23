package com.ifpr.backend.dto;

import com.ifpr.backend.enums.TipoTransacao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank(message = "Nome obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @NotNull(message = "Tipo obrigatório")
        TipoTransacao tipo,

        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Cor inválida")
        String cor,

        @Size(max = 50, message = "Ícone inválido")
        String icone) {
}
