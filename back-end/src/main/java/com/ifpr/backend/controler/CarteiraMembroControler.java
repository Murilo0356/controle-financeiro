package com.ifpr.backend.controler;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ifpr.backend.dto.CarteiraMembroRequest;
import com.ifpr.backend.dto.CarteiraMembroResponse;
import com.ifpr.backend.service.CarteiraMembroService;

@RestController
@RequestMapping("/carteira-membros")
public class CarteiraMembroControler {

    private final CarteiraMembroService carteiraMembroService;

    public CarteiraMembroControler(CarteiraMembroService carteiraMembroService) {
        this.carteiraMembroService = carteiraMembroService;
    }

    @GetMapping
    public ResponseEntity<List<CarteiraMembroResponse>> listarTodos(@RequestParam(required = false) Long carteiraId) {
        return ResponseEntity.ok(carteiraMembroService.listar(carteiraId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarteiraMembroResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(carteiraMembroService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<CarteiraMembroResponse> cadastrar(@RequestBody CarteiraMembroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carteiraMembroService.cadastrar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CarteiraMembroResponse> atualizar(
            @PathVariable Long id, @RequestBody CarteiraMembroRequest request) {
        return ResponseEntity.ok(carteiraMembroService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        carteiraMembroService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
