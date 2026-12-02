package com.ifpr.backend.service;

import java.util.Set;

import com.ifpr.backend.dto.EventoTempoReal;

public record EventoCarteiraPublicado(Set<Long> destinatarios, EventoTempoReal evento) {
}
