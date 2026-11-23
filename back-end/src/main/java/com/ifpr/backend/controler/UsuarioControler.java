package com.ifpr.backend.controler;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

import com.ifpr.backend.dto.AlterarSenhaRequest;
import com.ifpr.backend.dto.LoginRequest;
import com.ifpr.backend.dto.UsuarioAtualizarRequest;
import com.ifpr.backend.dto.UsuarioCadastroRequest;
import com.ifpr.backend.dto.UsuarioResponse;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.security.UsuarioLogado;
import com.ifpr.backend.service.TokenService;
import com.ifpr.backend.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuarios")
public class UsuarioControler {

    private final UsuarioService usuarioService;
    private final TokenService tokenService;
    private final UsuarioLogado usuarioLogado;

    public UsuarioControler(UsuarioService usuarioService, TokenService tokenService, UsuarioLogado usuarioLogado) {
        this.usuarioService = usuarioService;
        this.tokenService = tokenService;
        this.usuarioLogado = usuarioLogado;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            Usuario usuario = usuarioService.login(request.email(), request.senha());
            String token = tokenService.gerarTokenJwt(usuario.getId());

            return ResponseEntity.ok(Map.of(
                    "usuario", UsuarioResponse.de(usuario),
                    "token", token));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> logado() {
        return ResponseEntity.ok(UsuarioResponse.de(usuarioService.buscarPorId(usuarioLogado.obter().getId())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(UsuarioResponse.de(usuarioService.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody UsuarioCadastroRequest request) {
        Usuario novoUsuario = usuarioService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.de(novoUsuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> atualizar(
            @PathVariable Long id, @Valid @RequestBody UsuarioAtualizarRequest request) {
        return ResponseEntity.ok(UsuarioResponse.de(usuarioService.atualizar(id, request)));
    }

    @PutMapping("/{id}/alterar-senha")
    public ResponseEntity<?> alterarSenha(@PathVariable Long id, @Valid @RequestBody AlterarSenhaRequest request) {
        try {
            usuarioService.alterarSenha(id, request.senhaAtual(), request.novaSenha());
            return ResponseEntity.ok().build();
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
