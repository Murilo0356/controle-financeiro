package com.ifpr.backend.service;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Service
public class TokenService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration:86400000}")
    private Long expiration;

    private SecretKey chave;

    @PostConstruct
    void iniciar() {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);

        if (bytes.length < 32) {
            throw new IllegalStateException("A propriedade jwt.secret precisa ter pelo menos 32 caracteres.");
        }

        this.chave = Keys.hmacShaKeyFor(bytes);
    }

    public String gerarTokenJwt(Long idUsuario) {
        Date agora = new Date();
        Date dataExpiracao = new Date(agora.getTime() + expiration);

        return Jwts.builder()
                .subject(String.valueOf(idUsuario))
                .issuedAt(agora)
                .expiration(dataExpiracao)
                .signWith(chave)
                .compact();
    }

    public Optional<Long> extrairIdUsuario(String token) {
        try {
            String assunto = Jwts.parser()
                    .verifyWith(chave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();

            return Optional.of(Long.valueOf(assunto));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
