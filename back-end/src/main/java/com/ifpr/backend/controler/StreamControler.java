package com.ifpr.backend.controler;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.ifpr.backend.security.UsuarioLogado;
import com.ifpr.backend.service.NotificadorTempoReal;

@RestController
public class StreamControler {

    private final NotificadorTempoReal notificador;
    private final UsuarioLogado usuarioLogado;

    public StreamControler(NotificadorTempoReal notificador, UsuarioLogado usuarioLogado) {
        this.notificador = notificador;
        this.usuarioLogado = usuarioLogado;
    }

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> conectar() {
        SseEmitter emissor = notificador.registrar(usuarioLogado.obter().getId());

        return ResponseEntity.ok()
                .header("Cache-Control", "no-cache")
                .header("X-Accel-Buffering", "no")
                .body(emissor);
    }
}
