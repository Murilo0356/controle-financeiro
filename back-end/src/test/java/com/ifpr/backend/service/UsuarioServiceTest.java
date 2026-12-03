package com.ifpr.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private com.ifpr.backend.security.UsuarioLogado usuarioLogado;

    private UsuarioService service;
    private Usuario usuario;

    @BeforeEach
    void preparar() {
        service = new UsuarioService(usuarioRepository, passwordEncoder, usuarioLogado);
        usuario = usuario(1L, "ana@example.com");
    }

    @Test
    void deveAutenticarComCredenciaisValidas() {
        when(usuarioRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("senha-correta", usuario.getSenhaCriptografada())).thenReturn(true);

        Usuario autenticado = service.login("ana@example.com", "senha-correta", "127.0.0.1");

        assertEquals(usuario, autenticado);
    }

    @Test
    void deveRejeitarSenhaIncorretaComRespostaPadronizada() {
        when(usuarioRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("senha-errada", usuario.getSenhaCriptografada())).thenReturn(false);

        ApiException erro = assertThrows(ApiException.class,
                () -> service.login("ana@example.com", "senha-errada", "127.0.0.1"));

        assertEquals(HttpStatus.UNAUTHORIZED, erro.getStatus());
        assertEquals("E-mail ou senha inválidos.", erro.getMessage());
    }

    @Test
    void deveRejeitarEmailInexistenteComAMesmaRespostaDoLoginInvalido() {
        when(usuarioRepository.findByEmail("ausente@example.com")).thenReturn(Optional.empty());

        ApiException erro = assertThrows(ApiException.class,
                () -> service.login("ausente@example.com", "qualquer", "127.0.0.1"));

        assertEquals(HttpStatus.UNAUTHORIZED, erro.getStatus());
        assertEquals("E-mail ou senha inválidos.", erro.getMessage());
    }

    @Test
    void deveBloquearExcessoDeTentativasDeLogin() {
        when(usuarioRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("senha-errada", usuario.getSenhaCriptografada())).thenReturn(false);

        for (int tentativa = 0; tentativa < 5; tentativa++) {
            assertThrows(ApiException.class,
                    () -> service.login("ana@example.com", "senha-errada", "127.0.0.1"));
        }

        ApiException erro = assertThrows(ApiException.class,
                () -> service.login("ana@example.com", "senha-errada", "127.0.0.1"));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, erro.getStatus());
    }

    @Test
    void deveImpedirConsultaDeOutroUsuario() {
        when(usuarioLogado.obter()).thenReturn(usuario);

        ApiException erro = assertThrows(ApiException.class, () -> service.buscarPorId(2L));

        assertEquals(HttpStatus.FORBIDDEN, erro.getStatus());
    }

    private Usuario usuario(Long id, String email) {
        Usuario resultado = new Usuario();
        resultado.setId(id);
        resultado.setNome("Ana");
        resultado.setEmail(email);
        resultado.setSenhaCriptografada("hash");
        return resultado;
    }
}
