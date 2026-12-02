package com.ifpr.backend.controler;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ifpr.backend.dto.InsightsRequest;
import com.ifpr.backend.dto.InsightsResponse;
import com.ifpr.backend.ia.InsightsService;

@RestController
@RequestMapping("/relatorios")
public class InsightsControler {

    private final InsightsService insightsService;

    public InsightsControler(InsightsService insightsService) {
        this.insightsService = insightsService;
    }

    @PostMapping("/insights")
    public ResponseEntity<InsightsResponse> gerar(@RequestBody InsightsRequest request) {
        return ResponseEntity.ok(insightsService.gerar(request));
    }
}
