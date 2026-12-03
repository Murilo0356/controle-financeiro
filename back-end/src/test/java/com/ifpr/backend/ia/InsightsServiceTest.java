package com.ifpr.backend.ia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ifpr.backend.dto.InsightsRequest;
import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.security.UsuarioLogado;
import com.ifpr.backend.service.RelatorioService;

@ExtendWith(MockitoExtension.class)
class InsightsServiceTest {

    @Mock
    private RelatorioService relatorioService;

    @Mock
    private GeradorDeTexto gerador;

    @Mock
    private UsuarioLogado usuarioLogado;

    @Mock
    private ObjectMapper mapper;

    private InsightsService service;

    @BeforeEach
    void preparar() {
        service = new InsightsService(relatorioService, gerador, usuarioLogado, mapper, 10, 30);

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        when(usuarioLogado.obter()).thenReturn(usuario);
    }

    @Test
    void naoDeveChamarIaQuandoUsuarioNaoTemAcessoAoRelatorio() {
        when(relatorioService.resumoMensal(2026, 2, 99L))
                .thenThrow(new ApiException(HttpStatus.NOT_FOUND, "Carteira não encontrada."));

        ApiException erro = assertThrows(ApiException.class,
                () -> service.gerar(new InsightsRequest(2026, 2, 99L)));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatus());
        verifyNoInteractions(gerador);
    }
}
