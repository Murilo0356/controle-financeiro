package com.ifpr.backend.controler;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ifpr.backend.dto.InsightsRequest;
import com.ifpr.backend.dto.InsightsResponse;
import com.ifpr.backend.ia.InsightsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/relatorios")
@Tag(name = "Relatórios", description = "Análises financeiras geradas a partir dos relatórios.")
@SecurityRequirement(name = "bearerAuth")
public class InsightsControler {

    private final InsightsService insightsService;

    public InsightsControler(InsightsService insightsService) {
        this.insightsService = insightsService;
    }

    @PostMapping("/insights")
    @Operation(summary = "Gera análise financeira com IA", description = "Gera ou reaproveita uma análise do período e da carteira informados, utilizando o serviço de IA configurado no backend.")
    public ResponseEntity<InsightsResponse> gerar(@Valid @RequestBody InsightsRequest request) {
        return ResponseEntity.ok(insightsService.gerar(request));
    }
}
