package com.ifpr.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Informe o e-mail.") @Email(message = "Insira um e-mail válido") String email,
        @NotBlank(message = "Informe a senha.") @Size(max = 72, message = "A senha deve ter no máximo 72 caracteres") String senha) {
}
