package com.ifpr.backend.controler;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.ifpr.backend.security.UsuarioLogado;
import com.ifpr.backend.service.NotificadorTempoReal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Tempo real", description = "Comunicação de eventos de carteira por Server-Sent Events.")
@SecurityRequirement(name = "bearerAuth")
public class StreamControler {

    private final NotificadorTempoReal notificador;
    private final UsuarioLogado usuarioLogado;

    public StreamControler(NotificadorTempoReal notificador, UsuarioLogado usuarioLogado) {
        this.notificador = notificador;
        this.usuarioLogado = usuarioLogado;
    }

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Abre a conexão de eventos em tempo real", description = "Mantém uma conexão SSE para receber eventos da carteira do usuário autenticado.")
    @ApiResponse(
            responseCode = "200",
            description = "Fluxo de eventos aberto",
            content = @Content(mediaType = MediaType.TEXT_EVENT_STREAM_VALUE, schema = @Schema(implementation = com.ifpr.backend.dto.EventoTempoReal.class)))
    public ResponseEntity<SseEmitter> conectar() {
        SseEmitter emissor = notificador.registrar(usuarioLogado.obter().getId());

        return ResponseEntity.ok()
                .header("Cache-Control", "no-cache")
                .header("X-Accel-Buffering", "no")
                .body(emissor);
    }
}
