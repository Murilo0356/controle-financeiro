package com.ifpr.backend.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.ifpr.backend.dto.EventoTempoReal;
import com.ifpr.backend.dto.TransacaoResponse;
import com.ifpr.backend.dto.UsuarioResumo;
import com.ifpr.backend.enums.TipoEventoTempoReal;
import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.CarteiraMembro;
import com.ifpr.backend.model.Transacao;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.CarteiraMembroRepository;
import com.ifpr.backend.security.UsuarioLogado;

@Component
public class PublicadorEventos {

    private final ApplicationEventPublisher publicador;
    private final CarteiraMembroRepository carteiraMembroRepository;
    private final UsuarioLogado usuarioLogado;

    public PublicadorEventos(
            ApplicationEventPublisher publicador,
            CarteiraMembroRepository carteiraMembroRepository,
            UsuarioLogado usuarioLogado) {
        this.publicador = publicador;
        this.carteiraMembroRepository = carteiraMembroRepository;
        this.usuarioLogado = usuarioLogado;
    }

    public void transacao(TipoEventoTempoReal tipo, Carteira carteira, Transacao transacao) {
        publicar(carteira, Set.of(), new EventoTempoReal(
                tipo,
                carteira.getId(),
                carteira.getNome(),
                carteira.getSaldo(),
                autor(),
                TransacaoResponse.de(transacao),
                null,
                LocalDateTime.now()));
    }

    public void carteira(TipoEventoTempoReal tipo, Carteira carteira) {
        publicar(carteira, Set.of(), new EventoTempoReal(
                tipo,
                carteira.getId(),
                carteira.getNome(),
                carteira.getSaldo(),
                autor(),
                null,
                null,
                LocalDateTime.now()));
    }

    public void membro(TipoEventoTempoReal tipo, Carteira carteira, Usuario afetado) {
        publicar(carteira, Set.of(afetado.getId()), new EventoTempoReal(
                tipo,
                carteira.getId(),
                carteira.getNome(),
                carteira.getSaldo(),
                autor(),
                null,
                UsuarioResumo.de(afetado),
                LocalDateTime.now()));
    }

    private void publicar(Carteira carteira, Set<Long> adicionais, EventoTempoReal evento) {
        Set<Long> destinatarios = new HashSet<>(adicionais);
        destinatarios.add(carteira.getDono().getId());

        for (CarteiraMembro membro : carteiraMembroRepository.findByCarteira(carteira)) {
            destinatarios.add(membro.getUsuario().getId());
        }

        publicador.publishEvent(new EventoCarteiraPublicado(destinatarios, evento));
    }

    private UsuarioResumo autor() {
        return UsuarioResumo.de(usuarioLogado.obter());
    }
}
