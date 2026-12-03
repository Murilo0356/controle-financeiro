package com.ifpr.backend.controler;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ifpr.backend.dto.CarteiraRequest;
import com.ifpr.backend.dto.CarteiraResponse;
import com.ifpr.backend.service.CarteiraService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/carteiras")
@Tag(name = "Carteiras", description = "Gerenciamento de carteiras pessoais e compartilhadas.")
@SecurityRequirement(name = "bearerAuth")
public class CarteiraControler {

    private final CarteiraService carteiraService;

    public CarteiraControler(CarteiraService carteiraService) {
        this.carteiraService = carteiraService;
    }

    @GetMapping
    @Operation(summary = "Lista as carteiras do usuário autenticado")
    public ResponseEntity<List<CarteiraResponse>> listarTodas() {
        return ResponseEntity.ok(carteiraService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma carteira por ID")
    public ResponseEntity<CarteiraResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(carteiraService.buscar(id));
    }

    @PostMapping
    @Operation(summary = "Cadastra uma carteira")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Carteira cadastrada")
    public ResponseEntity<CarteiraResponse> cadastrar(@Valid @RequestBody CarteiraRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carteiraService.cadastrar(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma carteira")
    public ResponseEntity<CarteiraResponse> atualizar(@PathVariable Long id, @Valid @RequestBody CarteiraRequest request) {
        return ResponseEntity.ok(carteiraService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma carteira")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Carteira excluída")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        carteiraService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
