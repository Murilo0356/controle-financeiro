package com.ifpr.backend.ia;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

final class CacheComExpiracao<V> {

    private record Entrada<V>(V valor, long expiraEm) {
    }

    private final Map<String, Entrada<V>> entradas = new ConcurrentHashMap<>();
    private final long duracaoMs;
    private final int capacidade;

    CacheComExpiracao(Duration duracao, int capacidade) {
        this.duracaoMs = duracao.toMillis();
        this.capacidade = capacidade;
    }

    V obter(String chave) {
        Entrada<V> entrada = entradas.get(chave);

        if (entrada == null) {
            return null;
        }

        if (entrada.expiraEm() < System.currentTimeMillis()) {
            entradas.remove(chave, entrada);
            return null;
        }

        return entrada.valor();
    }

    void guardar(String chave, V valor) {
        if (entradas.size() >= capacidade) {
            long agora = System.currentTimeMillis();
            entradas.entrySet().removeIf(entrada -> entrada.getValue().expiraEm() < agora);

            if (entradas.size() >= capacidade) {
                entradas.clear();
            }
        }

        entradas.put(chave, new Entrada<>(valor, System.currentTimeMillis() + duracaoMs));
    }
}
