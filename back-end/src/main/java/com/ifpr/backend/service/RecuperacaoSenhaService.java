package com.ifpr.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Token;
import com.ifpr.backend.repository.TokenRepository;
import com.ifpr.backend.repository.UsuarioRepository;
import com.ifpr.backend.security.LimitadorDeTaxa;

@Service
public class RecuperacaoSenhaService {

    private static final Logger log = LoggerFactory.getLogger(RecuperacaoSenhaService.class);
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final TokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final LimitadorDeTaxa solicitacoesPorEmail = new LimitadorDeTaxa(3, Duration.ofMinutes(15));
    private final LimitadorDeTaxa solicitacoesPorOrigem = new LimitadorDeTaxa(10, Duration.ofMinutes(15));
    private final LimitadorDeTaxa redefinicoesPorOrigem = new LimitadorDeTaxa(10, Duration.ofMinutes(15));

    @Value("${app.reset-token-minutos:30}")
    private long minutosExpiracao;

    public RecuperacaoSenhaService(
            UsuarioRepository usuarioRepository,
            TokenRepository tokenRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void solicitar(String email, String origem) {
        String emailNormalizado = email.trim();
        String origemNormalizada = origem == null || origem.isBlank() ? "desconhecida" : origem;

        if (!solicitacoesPorEmail.tentar(emailNormalizado.toLowerCase())
                || !solicitacoesPorOrigem.tentar(origemNormalizada)) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Muitas solicitações de recuperação. Tente novamente mais tarde.");
        }

        usuarioRepository.findByEmail(emailNormalizado).ifPresent(usuario -> {
            tokenRepository.findByUsuarioAndUtilizadoFalse(usuario).forEach(antigo -> antigo.setUtilizado(true));

            String tokenPuro = gerarTokenAleatorio();

            Token token = new Token();
            token.setUsuario(usuario);
            token.setToken(gerarHash(tokenPuro));
            token.setExpiraEm(LocalDateTime.now().plusMinutes(minutosExpiracao));
            token.setUtilizado(false);
            tokenRepository.save(token);

            try {
                emailService.enviarEmailRecuperacao(usuario.getEmail(), tokenPuro);
            } catch (Exception e) {
                log.error("Falha ao enviar e-mail de recuperação de senha", e);
            }
        });
    }

    @Transactional
    public void redefinir(String tokenPuro, String novaSenha, String origem) {
        String origemNormalizada = origem == null || origem.isBlank() ? "desconhecida" : origem;
        if (!redefinicoesPorOrigem.tentar(origemNormalizada)) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Muitas tentativas de redefinição. Tente novamente mais tarde.");
        }

        Token token = tokenRepository.findByToken(gerarHash(tokenPuro.trim()))
                .orElseThrow(this::tokenInvalido);

        if (Boolean.TRUE.equals(token.getUtilizado()) || token.getExpiraEm().isBefore(LocalDateTime.now())) {
            throw tokenInvalido();
        }

        token.getUsuario().setSenhaCriptografada(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(token.getUsuario());

        token.setUtilizado(true);
        tokenRepository.save(token);
    }

    private ApiException tokenInvalido() {
        return new ApiException(HttpStatus.BAD_REQUEST, "Token inválido ou expirado.");
    }

    private String gerarTokenAleatorio() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String gerarHash(String valor) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
