package com.ifpr.backend.controler;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ifpr.backend.dto.CarteiraRequest;
import com.ifpr.backend.dto.CarteiraResponse;
import com.ifpr.backend.service.CarteiraService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/carteiras")
public class CarteiraControler {

    private final CarteiraService carteiraService;

    public CarteiraControler(CarteiraService carteiraService) {
        this.carteiraService = carteiraService;
    }

    @GetMapping
    public ResponseEntity<List<CarteiraResponse>> listarTodas() {
        return ResponseEntity.ok(carteiraService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarteiraResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(carteiraService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<CarteiraResponse> cadastrar(@Valid @RequestBody CarteiraRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carteiraService.cadastrar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CarteiraResponse> atualizar(@PathVariable Long id, @Valid @RequestBody CarteiraRequest request) {
        return ResponseEntity.ok(carteiraService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        carteiraService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
