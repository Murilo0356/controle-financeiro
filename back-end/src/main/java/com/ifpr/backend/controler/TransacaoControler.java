package com.ifpr.backend.controler;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ifpr.backend.dto.TransacaoRequest;
import com.ifpr.backend.dto.TransacaoResponse;
import com.ifpr.backend.service.TransacaoService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/transacoes")
@Tag(name = "Transações", description = "Lançamentos de receitas e despesas.")
@SecurityRequirement(name = "bearerAuth")
public class TransacaoControler {

    private final TransacaoService transacaoService;

    public TransacaoControler(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @GetMapping
    @Operation(summary = "Lista as transações")
    public ResponseEntity<List<TransacaoResponse>> listarTodos() {
        return ResponseEntity.ok(transacaoService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma transação por ID")
    public ResponseEntity<TransacaoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(transacaoService.buscar(id));
    }

    @PostMapping
    @Operation(summary = "Cadastra uma transação")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Transação cadastrada")
    public ResponseEntity<TransacaoResponse> cadastrar(@Valid @RequestBody TransacaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transacaoService.cadastrar(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma transação")
    public ResponseEntity<TransacaoResponse> atualizar(@PathVariable Long id, @Valid @RequestBody TransacaoRequest request) {
        return ResponseEntity.ok(transacaoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma transação")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Transação excluída")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        transacaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
