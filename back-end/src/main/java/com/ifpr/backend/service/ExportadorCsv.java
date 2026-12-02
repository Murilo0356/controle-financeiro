package com.ifpr.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.ifpr.backend.enums.TipoTransacao;
import com.ifpr.backend.model.Transacao;

public final class ExportadorCsv {

    private static final String SEPARADOR = ";";
    private static final String QUEBRA_DE_LINHA = "\r\n";
    private static final String MARCA_UTF8 = "\uFEFF";
    private static final String INICIOS_PERIGOSOS = "=+-@\t\r";
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ExportadorCsv() {
    }

    public static byte[] extrato(List<Transacao> transacoes) {
        StringBuilder csv = new StringBuilder(MARCA_UTF8);

        linha(csv, "Data", "Carteira", "Descrição", "Categoria", "Tipo", "Valor", "Registrado por");

        for (Transacao transacao : transacoes) {
            linha(csv,
                    transacao.getData().format(FORMATO_DATA),
                    texto(transacao.getCarteira().getNome()),
                    texto(transacao.getDescricao()),
                    texto(transacao.getCategoria() != null ? transacao.getCategoria().getNome() : "Sem categoria"),
                    transacao.getTipo() == TipoTransacao.RECEITA ? "Receita" : "Despesa",
                    valor(transacao.getValor()),
                    texto(transacao.getCriadoPor().getNome()));
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    static String texto(String conteudo) {
        if (conteudo == null || conteudo.isEmpty()) {
            return "";
        }

        String neutralizado = INICIOS_PERIGOSOS.indexOf(conteudo.charAt(0)) >= 0 ? "'" + conteudo : conteudo;

        boolean precisaAspas = neutralizado.contains(SEPARADOR)
                || neutralizado.contains("\"")
                || neutralizado.contains("\n")
                || neutralizado.contains("\r");

        return precisaAspas ? "\"" + neutralizado.replace("\"", "\"\"") + "\"" : neutralizado;
    }

    static String valor(BigDecimal numero) {
        return numero.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }

    private static void linha(StringBuilder csv, String... colunas) {
        csv.append(String.join(SEPARADOR, colunas)).append(QUEBRA_DE_LINHA);
    }
}
