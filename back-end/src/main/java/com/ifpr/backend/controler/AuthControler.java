package com.ifpr.backend.controler;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

import com.ifpr.backend.dto.EsqueciSenhaRequest;
import com.ifpr.backend.dto.RedefinirSenhaRequest;
import com.ifpr.backend.service.RecuperacaoSenhaService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Autenticação", description = "Recuperação e redefinição de senha.")
public class AuthControler {

    private final RecuperacaoSenhaService recuperacaoSenhaService;

    public AuthControler(RecuperacaoSenhaService recuperacaoSenhaService) {
        this.recuperacaoSenhaService = recuperacaoSenhaService;
    }

    @PostMapping({"/auth/forgot-password", "/usuarios/esqueci-senha"})
    @Operation(summary = "Solicita recuperação de senha", description = "Envia instruções quando o e-mail está cadastrado. As duas rotas são equivalentes.")
    public ResponseEntity<Map<String, String>> esqueciSenha(
            @Valid @RequestBody EsqueciSenhaRequest request, HttpServletRequest httpRequest) {
        recuperacaoSenhaService.solicitar(request.email(), httpRequest.getRemoteAddr());

        return ResponseEntity.ok(Map.of(
                "mensagem", "Se este e-mail estiver cadastrado, você receberá as instruções em instantes."));
    }

    @PostMapping({"/auth/reset-password", "/usuarios/redefinir-senha"})
    @Operation(summary = "Redefine a senha", description = "Redefine a senha usando o token de recuperação. As duas rotas são equivalentes.")
    public ResponseEntity<Map<String, String>> redefinirSenha(
            @Valid @RequestBody RedefinirSenhaRequest request, HttpServletRequest httpRequest) {
        recuperacaoSenhaService.redefinir(request.token(), request.novaSenha(), httpRequest.getRemoteAddr());

        return ResponseEntity.ok(Map.of("mensagem", "Senha redefinida com sucesso."));
    }
}
