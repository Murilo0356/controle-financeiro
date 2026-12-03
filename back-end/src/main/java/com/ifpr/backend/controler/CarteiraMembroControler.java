package com.ifpr.backend.controler;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ifpr.backend.dto.CarteiraMembroRequest;
import com.ifpr.backend.dto.CarteiraMembroResponse;
import com.ifpr.backend.service.CarteiraMembroService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/carteira-membros")
@Tag(name = "Membros de carteiras", description = "Gerenciamento de usuários com acesso às carteiras compartilhadas.")
@SecurityRequirement(name = "bearerAuth")
public class CarteiraMembroControler {

    private final CarteiraMembroService carteiraMembroService;

    public CarteiraMembroControler(CarteiraMembroService carteiraMembroService) {
        this.carteiraMembroService = carteiraMembroService;
    }

    @GetMapping
    @Operation(summary = "Lista membros de carteiras")
    public ResponseEntity<List<CarteiraMembroResponse>> listarTodos(@RequestParam(required = false) Long carteiraId) {
        return ResponseEntity.ok(carteiraMembroService.listar(carteiraId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um membro por ID")
    public ResponseEntity<CarteiraMembroResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(carteiraMembroService.buscar(id));
    }

    @PostMapping
    @Operation(summary = "Adiciona um membro a uma carteira")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Membro adicionado")
    public ResponseEntity<CarteiraMembroResponse> cadastrar(@RequestBody CarteiraMembroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carteiraMembroService.cadastrar(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um membro de carteira")
    public ResponseEntity<CarteiraMembroResponse> atualizar(
            @PathVariable Long id, @RequestBody CarteiraMembroRequest request) {
        return ResponseEntity.ok(carteiraMembroService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um membro de uma carteira")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Membro removido")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        carteiraMembroService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
