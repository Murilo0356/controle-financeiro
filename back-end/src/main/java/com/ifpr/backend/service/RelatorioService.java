package com.ifpr.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifpr.backend.dto.ResumoMensalResponse;
import com.ifpr.backend.dto.TotalCategoria;
import com.ifpr.backend.dto.TotalDia;
import com.ifpr.backend.enums.TipoTransacao;
import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.Categoria;
import com.ifpr.backend.model.Transacao;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.CarteiraRepository;
import com.ifpr.backend.repository.TransacaoRepository;
import com.ifpr.backend.security.UsuarioLogado;

@Service
public class RelatorioService {

    private static final String SEM_CATEGORIA = "Sem categoria";
    private static final String COR_SEM_CATEGORIA = "#8b95b3";
    private static final long ID_SEM_CATEGORIA = 0L;
    private static final long LIMITE_DIAS_EXTRATO = 366;
    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    private final TransacaoRepository transacaoRepository;
    private final CarteiraRepository carteiraRepository;
    private final AcessoCarteira acesso;
    private final UsuarioLogado usuarioLogado;

    public RelatorioService(
            TransacaoRepository transacaoRepository,
            CarteiraRepository carteiraRepository,
            AcessoCarteira acesso,
            UsuarioLogado usuarioLogado) {
        this.transacaoRepository = transacaoRepository;
        this.carteiraRepository = carteiraRepository;
        this.acesso = acesso;
        this.usuarioLogado = usuarioLogado;
    }

    @Transactional(readOnly = true)
    public ResumoMensalResponse resumoMensal(Integer ano, Integer mes, Long carteiraId) {
        YearMonth periodo = resolverPeriodo(ano, mes);
        YearMonth anterior = periodo.minusMonths(1);
        List<Carteira> escopo = escopo(carteiraId);

        List<Transacao> doMes = buscar(escopo, periodo.atDay(1), periodo.atEndOfMonth());
        List<Transacao> doMesAnterior = buscar(escopo, anterior.atDay(1), anterior.atEndOfMonth());

        BigDecimal receitas = somar(doMes, TipoTransacao.RECEITA);
        BigDecimal despesas = somar(doMes, TipoTransacao.DESPESA);
        BigDecimal despesasAnteriores = somar(doMesAnterior, TipoTransacao.DESPESA);

        return new ResumoMensalResponse(
                periodo.getYear(),
                periodo.getMonthValue(),
                periodo.atDay(1),
                periodo.atEndOfMonth(),
                carteiraId,
                receitas,
                despesas,
                receitas.subtract(despesas),
                doMes.size(),
                despesasAnteriores,
                variacaoPercentual(despesas, despesasAnteriores),
                agruparPorCategoria(doMes, TipoTransacao.DESPESA, despesas),
                agruparPorCategoria(doMes, TipoTransacao.RECEITA, receitas),
                evolucaoDiaria(doMes));
    }

    @Transactional(readOnly = true)
    public byte[] extratoCsv(LocalDate inicio, LocalDate fim, Long carteiraId) {
        LocalDate dataInicial = inicio;
        LocalDate dataFinal = fim;

        if (dataInicial == null && dataFinal == null) {
            YearMonth atual = YearMonth.now();
            dataInicial = atual.atDay(1);
            dataFinal = atual.atEndOfMonth();
        }

        if (dataInicial == null || dataFinal == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Informe a data inicial e a final.");
        }

        if (dataInicial.isAfter(dataFinal)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A data inicial não pode ser depois da final.");
        }

        if (dataInicial.plusDays(LIMITE_DIAS_EXTRATO).isBefore(dataFinal)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "O período do extrato pode ter no máximo 1 ano.");
        }

        return ExportadorCsv.extrato(buscar(escopo(carteiraId), dataInicial, dataFinal));
    }

    private List<Carteira> escopo(Long carteiraId) {
        Usuario usuario = usuarioLogado.obter();

        if (carteiraId != null) {
            return List.of(acesso.carregar(carteiraId, usuario, false, false));
        }

        return carteiraRepository.findAcessiveis(usuario);
    }

    private List<Transacao> buscar(List<Carteira> carteiras, LocalDate inicio, LocalDate fim) {
        if (carteiras.isEmpty()) {
            return List.of();
        }

        return transacaoRepository.buscarPorPeriodo(carteiras, inicio, fim);
    }

    private YearMonth resolverPeriodo(Integer ano, Integer mes) {
        YearMonth atual = YearMonth.now();
        int anoFinal = ano != null ? ano : atual.getYear();
        int mesFinal = mes != null ? mes : atual.getMonthValue();

        if (mesFinal < 1 || mesFinal > 12) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mês inválido.");
        }

        if (anoFinal < 2000 || anoFinal > 2100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ano inválido.");
        }

        return YearMonth.of(anoFinal, mesFinal);
    }

    private BigDecimal somar(List<Transacao> transacoes, TipoTransacao tipo) {
        return transacoes.stream()
                .filter(transacao -> transacao.getTipo() == tipo)
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal variacaoPercentual(BigDecimal atual, BigDecimal anterior) {
        if (anterior.signum() == 0) {
            return null;
        }

        return atual.subtract(anterior)
                .multiply(CEM)
                .divide(anterior, 1, RoundingMode.HALF_UP);
    }

    private List<TotalCategoria> agruparPorCategoria(List<Transacao> transacoes, TipoTransacao tipo, BigDecimal totalGeral) {
        Map<Long, TotalCategoria> acumulado = new LinkedHashMap<>();

        for (Transacao transacao : transacoes) {
            if (transacao.getTipo() != tipo) {
                continue;
            }

            Categoria categoria = transacao.getCategoria();
            long chave = categoria != null ? categoria.getId() : ID_SEM_CATEGORIA;

            TotalCategoria existente = acumulado.get(chave);
            BigDecimal novoTotal = (existente != null ? existente.total() : BigDecimal.ZERO).add(transacao.getValor());

            acumulado.put(chave, new TotalCategoria(
                    categoria != null ? categoria.getId() : null,
                    categoria != null ? categoria.getNome() : SEM_CATEGORIA,
                    categoria != null && categoria.getCor() != null ? categoria.getCor() : COR_SEM_CATEGORIA,
                    novoTotal,
                    BigDecimal.ZERO));
        }

        return acumulado.values().stream()
                .map(item -> new TotalCategoria(
                        item.categoriaId(),
                        item.nome(),
                        item.cor(),
                        item.total().setScale(2, RoundingMode.HALF_UP),
                        participacao(item.total(), totalGeral)))
                .sorted(Comparator.comparing(TotalCategoria::total).reversed())
                .toList();
    }

    private BigDecimal participacao(BigDecimal parte, BigDecimal total) {
        if (total.signum() == 0) {
            return BigDecimal.ZERO.setScale(1);
        }

        return parte.multiply(CEM).divide(total, 1, RoundingMode.HALF_UP);
    }

    private List<TotalDia> evolucaoDiaria(List<Transacao> transacoes) {
        Map<LocalDate, BigDecimal[]> porDia = new TreeMap<>();

        for (Transacao transacao : transacoes) {
            BigDecimal[] valores = porDia.computeIfAbsent(
                    transacao.getData(), dia -> new BigDecimal[] {BigDecimal.ZERO, BigDecimal.ZERO});

            int posicao = transacao.getTipo() == TipoTransacao.RECEITA ? 0 : 1;
            valores[posicao] = valores[posicao].add(transacao.getValor());
        }

        return porDia.entrySet().stream()
                .map(entrada -> new TotalDia(
                        entrada.getKey(),
                        entrada.getValue()[0].setScale(2, RoundingMode.HALF_UP),
                        entrada.getValue()[1].setScale(2, RoundingMode.HALF_UP)))
                .toList();
    }
}
