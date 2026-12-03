package com.ifpr.backend.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class LimitadorDeTaxaTest {

    @Test
    void deveBloquearDepoisDoLimiteDaJanela() {
        LimitadorDeTaxa limitador = new LimitadorDeTaxa(2, Duration.ofMinutes(1));

        assertTrue(limitador.tentar("usuario-1"));
        assertTrue(limitador.tentar("usuario-1"));
        assertFalse(limitador.tentar("usuario-1"));
        assertTrue(limitador.tentar("usuario-2"));
    }

}
