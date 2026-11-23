package com.ifpr.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UsuarioAtualizarRequest(
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
        String nome,

        @Email(message = "Insira um email válido")
        @Size(max = 150, message = "E-mail muito longo")
        String email) {
}
