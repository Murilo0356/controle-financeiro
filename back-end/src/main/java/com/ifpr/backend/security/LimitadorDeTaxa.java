package com.ifpr.backend.security;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LimitadorDeTaxa {

    private static final int LIMITE_DE_CHAVES = 10_000;

    private final int maximo;
    private final long janelaMs;
    private final Map<String, Deque<Long>> tentativas = new ConcurrentHashMap<>();

    public LimitadorDeTaxa(int maximo, Duration janela) {
        if (maximo < 1) {
            throw new IllegalArgumentException("O limite de tentativas deve ser pelo menos 1.");
        }

        this.maximo = maximo;
        this.janelaMs = janela.toMillis();
    }

    public boolean tentar(String chave) {
        long agora = System.currentTimeMillis();

        limparSeNecessario(agora);

        Deque<Long> historico = tentativas.computeIfAbsent(chave, k -> new ArrayDeque<>());

        synchronized (historico) {
            while (!historico.isEmpty() && historico.peekFirst() <= agora - janelaMs) {
                historico.pollFirst();
            }

            if (historico.size() >= maximo) {
                return false;
            }

            historico.addLast(agora);
            return true;
        }
    }

    private void limparSeNecessario(long agora) {
        if (tentativas.size() < LIMITE_DE_CHAVES) {
            return;
        }

        tentativas.entrySet().removeIf(entrada -> {
            Deque<Long> historico = entrada.getValue();

            synchronized (historico) {
                return historico.isEmpty() || historico.peekLast() <= agora - janelaMs;
            }
        });
    }
}