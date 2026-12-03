package com.ifpr.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.ifpr.backend.enums.PapelCarteira;
import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.CarteiraMembro;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.CarteiraMembroRepository;
import com.ifpr.backend.repository.CarteiraRepository;

@ExtendWith(MockitoExtension.class)
class AcessoCarteiraTest {

    @Mock
    private CarteiraRepository carteiraRepository;

    @Mock
    private CarteiraMembroRepository carteiraMembroRepository;

    private AcessoCarteira acesso;
    private Carteira carteira;
    private Usuario dono;
    private Usuario membro;

    @BeforeEach
    void preparar() {
        acesso = new AcessoCarteira(carteiraRepository, carteiraMembroRepository);
        dono = usuario(1L);
        membro = usuario(2L);
        carteira = new Carteira();
        carteira.setId(10L);
        carteira.setDono(dono);
        when(carteiraRepository.findById(10L)).thenReturn(Optional.of(carteira));
    }

    @Test
    void donoDeveTerAcessoDeLeituraEEscrita() {
        assertSame(carteira, acesso.carregar(10L, dono, false, false));
        assertSame(carteira, acesso.carregar(10L, dono, true, false));
        assertEquals(PapelCarteira.DONO, acesso.papel(carteira, dono));
    }

    @Test
    void editorDeveTerAcessoDeLeituraEEscrita() {
        configurarMembro(PapelCarteira.EDITOR);

        assertSame(carteira, acesso.carregar(10L, membro, false, false));
        assertSame(carteira, acesso.carregar(10L, membro, true, false));
    }

    @Test
    void visualizadorDeveTerAcessoSomenteDeLeitura() {
        configurarMembro(PapelCarteira.VISUALIZADOR);

        assertSame(carteira, acesso.carregar(10L, membro, false, false));

        ApiException erro = assertThrows(ApiException.class,
                () -> acesso.carregar(10L, membro, true, false));

        assertEquals(HttpStatus.FORBIDDEN, erro.getStatus());
    }

    @Test
    void usuarioForaDaCarteiraNaoDeveAcessarSeusDados() {
        when(carteiraMembroRepository.findByCarteiraAndUsuario(carteira, membro))
                .thenReturn(Optional.empty());

        ApiException erro = assertThrows(ApiException.class,
                () -> acesso.carregar(10L, membro, false, false));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatus());
    }

    private void configurarMembro(PapelCarteira papel) {
        CarteiraMembro registro = new CarteiraMembro();
        registro.setCarteira(carteira);
        registro.setUsuario(membro);
        registro.setPapel(papel);
        when(carteiraMembroRepository.findByCarteiraAndUsuario(carteira, membro))
                .thenReturn(Optional.of(registro));
    }

    private Usuario usuario(Long id) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome("Usuário " + id);
        usuario.setEmail("usuario" + id + "@example.com");
        return usuario;
    }
}
