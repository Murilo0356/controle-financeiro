package com.ifpr.backend.controler;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuários", description = "Cadastro, autenticação e gerenciamento de usuários.")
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
    @Operation(summary = "Realiza login", description = "Autentica o usuário e retorna o token JWT e seus dados públicos.")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        Usuario usuario = usuarioService.login(request.email(), request.senha(), httpRequest.getRemoteAddr());
        String token = tokenService.gerarTokenJwt(usuario.getId());

        return ResponseEntity.ok(Map.of(
                "usuario", UsuarioResponse.de(usuario),
                "token", token));
    }

    @GetMapping("/me")
    @Operation(summary = "Consulta o usuário autenticado")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UsuarioResponse> logado() {
        return ResponseEntity.ok(UsuarioResponse.de(usuarioService.buscarPorId(usuarioLogado.obter().getId())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um usuário por ID")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(UsuarioResponse.de(usuarioService.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Cadastra um usuário")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Usuário cadastrado")
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody UsuarioCadastroRequest request) {
        Usuario novoUsuario = usuarioService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.de(novoUsuario));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza os dados de um usuário")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UsuarioResponse> atualizar(
            @PathVariable Long id, @Valid @RequestBody UsuarioAtualizarRequest request) {
        return ResponseEntity.ok(UsuarioResponse.de(usuarioService.atualizar(id, request)));
    }

    @PutMapping("/{id}/alterar-senha")
    @Operation(summary = "Altera a senha de um usuário")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> alterarSenha(@PathVariable Long id, @Valid @RequestBody AlterarSenhaRequest request) {
        usuarioService.alterarSenha(id, request.senhaAtual(), request.novaSenha());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um usuário")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Usuário excluído")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
