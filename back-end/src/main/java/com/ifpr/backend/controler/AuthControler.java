package com.ifpr.backend.controler;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ifpr.backend.dto.EsqueciSenhaRequest;
import com.ifpr.backend.dto.RedefinirSenhaRequest;
import com.ifpr.backend.service.RecuperacaoSenhaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthControler {

    private final RecuperacaoSenhaService recuperacaoSenhaService;

    public AuthControler(RecuperacaoSenhaService recuperacaoSenhaService) {
        this.recuperacaoSenhaService = recuperacaoSenhaService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> esqueciSenha(@Valid @RequestBody EsqueciSenhaRequest request) {
        recuperacaoSenhaService.solicitar(request.email());

        return ResponseEntity.ok(Map.of(
                "mensagem", "Se este e-mail estiver cadastrado, você receberá as instruções em instantes."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest request) {
        recuperacaoSenhaService.redefinir(request.token(), request.novaSenha());

        return ResponseEntity.ok(Map.of("mensagem", "Senha redefinida com sucesso."));
    }
}
