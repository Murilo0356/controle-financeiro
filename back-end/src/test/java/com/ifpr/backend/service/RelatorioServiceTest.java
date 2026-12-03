package com.ifpr.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.ifpr.backend.dto.ResumoMensalResponse;
import com.ifpr.backend.enums.TipoTransacao;
import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.Transacao;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.CarteiraRepository;
import com.ifpr.backend.repository.TransacaoRepository;
import com.ifpr.backend.security.UsuarioLogado;

@ExtendWith(MockitoExtension.class)
class RelatorioServiceTest {

    @Mock
    private TransacaoRepository transacaoRepository;

    @Mock
    private CarteiraRepository carteiraRepository;

    @Mock
    private AcessoCarteira acesso;

    @Mock
    private UsuarioLogado usuarioLogado;

    private RelatorioService service;
    private Usuario usuario;
    private Carteira carteira;

    @BeforeEach
    void preparar() {
        service = new RelatorioService(transacaoRepository, carteiraRepository, acesso, usuarioLogado);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Ana");
        usuario.setEmail("ana@example.com");

        carteira = new Carteira();
        carteira.setId(10L);
        carteira.setDono(usuario);

        when(usuarioLogado.obter()).thenReturn(usuario);
    }

    @Test
    void deveCalcularReceitasDespesasSaldoEComparacaoMensal() {
        when(carteiraRepository.findAcessiveis(usuario)).thenReturn(List.of(carteira));
        Transacao receita = transacao(TipoTransacao.RECEITA, "100.00", LocalDate.of(2026, 2, 5));
        Transacao despesa = transacao(TipoTransacao.DESPESA, "40.00", LocalDate.of(2026, 2, 10));
        Transacao despesaAnterior = transacao(TipoTransacao.DESPESA, "20.00", LocalDate.of(2026, 1, 12));

        when(transacaoRepository.buscarPorPeriodo(any(), any(), any()))
                .thenAnswer(invocacao -> {
                    LocalDate inicio = invocacao.getArgument(1);
                    return inicio.getMonthValue() == 2
                            ? List.of(receita, despesa)
                            : List.of(despesaAnterior);
                });

        ResumoMensalResponse resumo = service.resumoMensal(2026, 2, null);

        assertEquals(new BigDecimal("100.00"), resumo.totalReceitas());
        assertEquals(new BigDecimal("40.00"), resumo.totalDespesas());
        assertEquals(new BigDecimal("60.00"), resumo.saldoPeriodo());
        assertEquals(2, resumo.quantidadeTransacoes());
        assertEquals(new BigDecimal("20.00"), resumo.despesasMesAnterior());
    }

    @Test
    void deveImpedirRelatorioDeCarteiraSemAcesso() {
        when(acesso.carregar(99L, usuario, false, false))
                .thenThrow(new ApiException(HttpStatus.NOT_FOUND, "Carteira não encontrada."));

        ApiException erro = assertThrows(ApiException.class,
                () -> service.resumoMensal(2026, 2, 99L));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatus());
    }

    private Transacao transacao(TipoTransacao tipo, String valor, LocalDate data) {
        Transacao transacao = new Transacao();
        transacao.setCarteira(carteira);
        transacao.setCriadoPor(usuario);
        transacao.setTipo(tipo);
        transacao.setValor(new BigDecimal(valor));
        transacao.setData(data);
        return transacao;
    }
}
