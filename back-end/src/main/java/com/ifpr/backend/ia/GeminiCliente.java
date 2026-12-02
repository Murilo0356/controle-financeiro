package com.ifpr.backend.ia;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ifpr.backend.exception.ApiException;

@Component
public class GeminiCliente implements GeradorDeTexto {

    private static final Logger log = LoggerFactory.getLogger(GeminiCliente.class);
    private static final Pattern MODELO_VALIDO = Pattern.compile("^[A-Za-z0-9._-]+$");
    private static final int TAMANHO_MAXIMO_LOG = 300;

    private final ObjectMapper mapper;
    private final HttpClient http;
    private final String chaveApi;
    private final String modelo;
    private final String urlBase;
    private final Duration tempoLimite;

    public GeminiCliente(
            ObjectMapper mapper,
            @Value("${gemini.api-key:}") String chaveApi,
            @Value("${gemini.model:gemini-3.5-flash-lite}") String modelo,
            @Value("${gemini.base-url:https://generativelanguage.googleapis.com/v1beta}") String urlBase,
            @Value("${gemini.timeout-segundos:30}") long tempoLimiteSegundos) {
        if (!MODELO_VALIDO.matcher(modelo).matches()) {
            throw new IllegalStateException("Valor inválido em gemini.model");
        }

        this.mapper = mapper;
        this.chaveApi = chaveApi;
        this.modelo = modelo;
        this.urlBase = urlBase;
        this.tempoLimite = Duration.ofSeconds(tempoLimiteSegundos);
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    @Override
    public String modelo() {
        return modelo;
    }

    @Override
    public String gerarJson(String instrucaoDeSistema, String pedido, Map<String, Object> esquema) {
        if (chaveApi == null || chaveApi.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "A análise por IA não está configurada neste ambiente.");
        }

        try {
            HttpResponse<String> resposta = enviar(corpo(instrucaoDeSistema, pedido, esquema, true));

            if (resposta.statusCode() == 400 && !chaveInvalida(resposta)) {
                log.warn("Gemini rejeitou a saída estruturada; tentando novamente com JSON pedido no texto");
                resposta = enviar(corpo(instrucaoDeSistema, pedido + instrucaoDeFormato(esquema), esquema, false));
            }

            return extrairTexto(resposta);
        } catch (JsonProcessingException e) {
            log.error("Resposta do Gemini em formato inesperado", e);
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Não foi possível obter a análise da IA. Tente novamente.");
        } catch (IOException e) {
            log.error("Falha de comunicação com o Gemini", e);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Serviço de IA indisponível no momento. Tente novamente.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Serviço de IA indisponível no momento. Tente novamente.");
        }
    }

    private boolean chaveInvalida(HttpResponse<String> resposta) {
        return resposta.statusCode() == 400
                && resposta.body() != null
                && resposta.body().contains("API_KEY_INVALID");
    }

    private HttpResponse<String> enviar(String json) throws IOException, InterruptedException {
        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(urlBase + "/models/" + modelo + ":generateContent"))
                .timeout(tempoLimite)
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", chaveApi)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return http.send(requisicao, HttpResponse.BodyHandlers.ofString());
    }

    private String corpo(String instrucao, String pedido, Map<String, Object> esquema, boolean estruturado)
            throws JsonProcessingException {
        Map<String, Object> configuracao = new LinkedHashMap<>();
        configuracao.put("temperature", 0.4);
        configuracao.put("maxOutputTokens", 2048);

        if (estruturado) {
            configuracao.put("responseFormat", Map.of("text", Map.of(
                    "mimeType", "APPLICATION_JSON",
                    "schema", esquema)));
        }

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("systemInstruction", Map.of("parts", List.of(Map.of("text", instrucao))));
        corpo.put("contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", pedido)))));
        corpo.put("generationConfig", configuracao);

        return mapper.writeValueAsString(corpo);
    }

    private String instrucaoDeFormato(Map<String, Object> esquema) throws JsonProcessingException {
        return "\n\nResponda somente com um objeto JSON válido, sem markdown, seguindo este esquema:\n"
                + mapper.writeValueAsString(esquema);
    }

    private String extrairTexto(HttpResponse<String> resposta) throws JsonProcessingException {
        int status = resposta.statusCode();

        if (status == 429) {
            log.warn("Cota do Gemini atingida");
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "O limite de uso da IA foi atingido. Tente novamente em alguns minutos.");
        }

        if (status == 401 || status == 403 || chaveInvalida(resposta)) {
            log.error("Gemini recusou a chave de API (status {})", status);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "A análise por IA não está configurada corretamente.");
        }

        if (status != 200) {
            String corpo = resposta.body() == null ? "" : resposta.body();
            log.error("Gemini respondeu com status {}: {}", status,
                    corpo.substring(0, Math.min(corpo.length(), TAMANHO_MAXIMO_LOG)));
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Não foi possível obter a análise da IA. Tente novamente.");
        }

        JsonNode partes = mapper.readTree(resposta.body()).path("candidates").path(0).path("content").path("parts");
        StringBuilder texto = new StringBuilder();

        for (JsonNode parte : partes) {
            texto.append(parte.path("text").asText(""));
        }

        if (texto.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "A IA não retornou uma resposta. Tente novamente.");
        }

        return texto.toString();
    }
}
