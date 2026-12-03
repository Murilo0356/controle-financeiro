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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/relatorios")
@Tag(name = "Relatórios", description = "Resumos financeiros e exportação de extratos.")
@SecurityRequirement(name = "bearerAuth")
public class RelatorioControler {

    private static final MediaType TEXTO_CSV = MediaType.parseMediaType("text/csv;charset=UTF-8");

    private final RelatorioService relatorioService;

    public RelatorioControler(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/resumo-mensal")
    @Operation(summary = "Gera o resumo mensal", description = "Retorna totais, saldo, distribuição por categoria e evolução diária do período informado.")
    public ResponseEntity<ResumoMensalResponse> resumoMensal(
            @Parameter(description = "Ano do relatório") @RequestParam(required = false) Integer ano,
            @Parameter(description = "Mês do relatório, de 1 a 12") @RequestParam(required = false) Integer mes,
            @Parameter(description = "ID da carteira") @RequestParam(required = false) Long carteiraId) {
        return ResponseEntity.ok(relatorioService.resumoMensal(ano, mes, carteiraId));
    }

    @GetMapping("/extrato.csv")
    @Operation(summary = "Exporta o extrato em CSV", description = "Baixa um arquivo CSV com as transações do período e, opcionalmente, da carteira informada.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Arquivo CSV gerado",
            content = @Content(mediaType = "text/csv", schema = @Schema(type = "string", format = "binary")))
    public ResponseEntity<byte[]> extratoCsv(
            @Parameter(description = "Data inicial no formato yyyy-MM-dd") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @Parameter(description = "Data final no formato yyyy-MM-dd") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @Parameter(description = "ID da carteira") @RequestParam(required = false) Long carteiraId) {
        byte[] conteudo = relatorioService.extratoCsv(inicio, fim, carteiraId);

        return ResponseEntity.ok()
                .contentType(TEXTO_CSV)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("extrato.csv").build().toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(conteudo);
    }
}
