package com.ifpr.backend.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioCadastroRequest(
        @NotBlank(message = "Nome obrigatório")
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
        String nome,

        @NotBlank(message = "Email obrigatório")
        @Email(message = "Insira um email válido")
        @Size(max = 150, message = "E-mail muito longo")
        String email,

        @NotBlank(message = "Senha obrigatória")
        @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres")
        @JsonAlias("senha")
        String senhaCriptografada) {
}
