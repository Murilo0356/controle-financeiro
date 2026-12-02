package com.ifpr.backend.controler;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ifpr.backend.dto.ResumoMensalResponse;
import com.ifpr.backend.service.RelatorioService;

@RestController
@RequestMapping("/relatorios")
public class RelatorioControler {

    private static final MediaType TEXTO_CSV = MediaType.parseMediaType("text/csv;charset=UTF-8");

    private final RelatorioService relatorioService;

    public RelatorioControler(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/resumo-mensal")
    public ResponseEntity<ResumoMensalResponse> resumoMensal(
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Long carteiraId) {
        return ResponseEntity.ok(relatorioService.resumoMensal(ano, mes, carteiraId));
    }

    @GetMapping("/extrato.csv")
    public ResponseEntity<byte[]> extratoCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) Long carteiraId) {
        byte[] conteudo = relatorioService.extratoCsv(inicio, fim, carteiraId);

        return ResponseEntity.ok()
                .contentType(TEXTO_CSV)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("extrato.csv").build().toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(conteudo);
    }
}
