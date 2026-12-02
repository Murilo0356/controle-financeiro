package com.ifpr.backend.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class NotificadorTempoReal {

    private static final Logger log = LoggerFactory.getLogger(NotificadorTempoReal.class);

    private static final long TEMPO_LIMITE_MS = 30 * 60 * 1000L;
    private static final int MAXIMO_CONEXOES_POR_USUARIO = 5;

    private final Map<Long, Deque<SseEmitter>> conexoes = new ConcurrentHashMap<>();

    public SseEmitter registrar(Long usuarioId) {
        SseEmitter emissor = new SseEmitter(TEMPO_LIMITE_MS);
        Deque<SseEmitter> doUsuario = conexoes.computeIfAbsent(usuarioId, id -> new ConcurrentLinkedDeque<>());

        doUsuario.addLast(emissor);

        while (doUsuario.size() > MAXIMO_CONEXOES_POR_USUARIO) {
            SseEmitter maisAntigo = doUsuario.pollFirst();
            if (maisAntigo != null) {
                encerrar(maisAntigo);
            }
        }

        emissor.onCompletion(() -> remover(usuarioId, emissor));
        emissor.onTimeout(() -> encerrar(emissor));
        emissor.onError(erro -> remover(usuarioId, emissor));

        enviar(usuarioId, emissor, SseEmitter.event()
                .name("conectado")
                .data(Map.of("em", LocalDateTime.now().toString()), MediaType.APPLICATION_JSON));

        return emissor;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void aoPublicar(EventoCarteiraPublicado publicado) {
        for (Long usuarioId : publicado.destinatarios()) {
            Deque<SseEmitter> doUsuario = conexoes.get(usuarioId);

            if (doUsuario == null) {
                continue;
            }

            for (SseEmitter emissor : doUsuario) {
                enviar(usuarioId, emissor, SseEmitter.event()
                        .name("carteira")
                        .data(publicado.evento(), MediaType.APPLICATION_JSON));
            }
        }
    }

    @Scheduled(fixedRate = 25000)
    public void manterConexoesAbertas() {
        conexoes.forEach((usuarioId, doUsuario) -> {
            for (SseEmitter emissor : doUsuario) {
                enviar(usuarioId, emissor, SseEmitter.event().comment("ping"));
            }
        });
    }

    public int totalDeConexoes() {
        return conexoes.values().stream().mapToInt(Deque::size).sum();
    }

    private void enviar(Long usuarioId, SseEmitter emissor, SseEmitter.SseEventBuilder evento) {
        try {
            emissor.send(evento);
        } catch (IOException | IllegalStateException e) {
            remover(usuarioId, emissor);
            encerrar(emissor);
        }
    }

    private void remover(Long usuarioId, SseEmitter emissor) {
        Deque<SseEmitter> doUsuario = conexoes.get(usuarioId);

        if (doUsuario == null) {
            return;
        }

        doUsuario.remove(emissor);

        if (doUsuario.isEmpty()) {
            conexoes.remove(usuarioId, doUsuario);
        }
    }

    private void encerrar(SseEmitter emissor) {
        try {
            emissor.complete();
        } catch (RuntimeException e) {
            log.debug("Conexão de tempo real já encerrada");
        }
    }
}
