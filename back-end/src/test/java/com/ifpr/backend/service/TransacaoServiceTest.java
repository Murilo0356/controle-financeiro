package com.ifpr.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.ifpr.backend.dto.TransacaoRequest;
import com.ifpr.backend.enums.TipoTransacao;
import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.Transacao;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.CarteiraRepository;
import com.ifpr.backend.repository.CategoriaRepository;
import com.ifpr.backend.repository.TransacaoRepository;
import com.ifpr.backend.security.UsuarioLogado;

@ExtendWith(MockitoExtension.class)
class TransacaoServiceTest {

    @Mock
    private TransacaoRepository transacaoRepository;

    @Mock
    private CarteiraRepository carteiraRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private AcessoCarteira acesso;

    @Mock
    private UsuarioLogado usuarioLogado;

    @Mock
    private PublicadorEventos publicadorEventos;

    private TransacaoService service;
    private Usuario usuario;
    private Carteira carteira;

    @BeforeEach
    void preparar() {
        service = new TransacaoService(
                transacaoRepository,
                carteiraRepository,
                categoriaRepository,
                acesso,
                usuarioLogado,
                publicadorEventos);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Ana");
        usuario.setEmail("ana@example.com");

        carteira = new Carteira();
        carteira.setId(10L);
        carteira.setNome("Principal");
        carteira.setDono(usuario);
        carteira.setSaldo(new BigDecimal("100.00"));

        when(usuarioLogado.obter()).thenReturn(usuario);
    }

    @Test
    void deveCadastrarReceitaEAumentarSaldo() {
        TransacaoRequest request = request(TipoTransacao.RECEITA, "25.50");
        when(usuarioLogado.carregar()).thenReturn(usuario);
        when(acesso.carregar(10L, usuario, true, true)).thenReturn(carteira);
        when(transacaoRepository.save(any(Transacao.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        service.cadastrar(request);

        assertEquals(new BigDecimal("125.50"), carteira.getSaldo());
    }

    @Test
    void deveCadastrarDespesaEReduzirSaldo() {
        TransacaoRequest request = request(TipoTransacao.DESPESA, "32.40");
        when(usuarioLogado.carregar()).thenReturn(usuario);
        when(acesso.carregar(10L, usuario, true, true)).thenReturn(carteira);
        when(transacaoRepository.save(any(Transacao.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        service.cadastrar(request);

        assertEquals(new BigDecimal("67.60"), carteira.getSaldo());
    }

    @Test
    void deveAtualizarTransacaoERecalcularSaldo() {
        Transacao transacao = transacao(20L, TipoTransacao.RECEITA, "30.00");
        carteira.setSaldo(new BigDecimal("130.00"));

        when(transacaoRepository.findCarteiraIdById(20L)).thenReturn(Optional.of(10L));
        when(acesso.carregar(10L, usuario, true, true)).thenReturn(carteira);
        when(transacaoRepository.findById(20L)).thenReturn(Optional.of(transacao));
        when(transacaoRepository.save(transacao)).thenReturn(transacao);

        service.atualizar(20L, request(null, "50.00"));

        assertEquals(new BigDecimal("150.00"), carteira.getSaldo());
        assertEquals(new BigDecimal("50.00"), transacao.getValor());
    }

    @Test
    void deveExcluirTransacaoERecalcularSaldo() {
        Transacao transacao = transacao(21L, TipoTransacao.DESPESA, "20.00");
        carteira.setSaldo(new BigDecimal("80.00"));

        when(transacaoRepository.findCarteiraIdById(21L)).thenReturn(Optional.of(10L));
        when(acesso.carregar(10L, usuario, true, true)).thenReturn(carteira);
        when(transacaoRepository.findById(21L)).thenReturn(Optional.of(transacao));

        service.excluir(21L);

        assertEquals(new BigDecimal("100.00"), carteira.getSaldo());
    }

    @Test
    void deveRejeitarCadastroSemValor() {
        TransacaoRequest request = new TransacaoRequest(
                TipoTransacao.RECEITA, null, "Sem valor", LocalDate.of(2026, 1, 10), 10L, null, null, null);

        ApiException erro = assertThrows(ApiException.class, () -> service.cadastrar(request));

        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatus());
    }

    @Test
    void deveImpedirLancamentoDeUsuarioSemPermissaoDeEscrita() {
        when(acesso.carregar(10L, usuario, true, true))
                .thenThrow(new ApiException(HttpStatus.FORBIDDEN, "Sem permissão"));

        ApiException erro = assertThrows(ApiException.class,
                () -> service.cadastrar(request(TipoTransacao.RECEITA, "10.00")));

        assertEquals(HttpStatus.FORBIDDEN, erro.getStatus());
    }

    private TransacaoRequest request(TipoTransacao tipo, String valor) {
        return new TransacaoRequest(
                tipo,
                valor == null ? null : new BigDecimal(valor),
                "Lançamento de teste",
                LocalDate.of(2026, 1, 10),
                10L,
                null,
                null,
                null);
    }

    private Transacao transacao(Long id, TipoTransacao tipo, String valor) {
        Transacao transacao = new Transacao();
        transacao.setId(id);
        transacao.setCarteira(carteira);
        transacao.setCriadoPor(usuario);
        transacao.setTipo(tipo);
        transacao.setValor(new BigDecimal(valor));
        transacao.setData(LocalDate.of(2026, 1, 10));
        transacao.setDescricao("Lançamento de teste");
        return transacao;
    }
}
