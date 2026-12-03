package com.ifpr.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String urlFrontend;

    @Value("${app.reset-path:/redefinir-senha}")
    private String caminhoRedefinicao;

    @Value("${app.reset-token-minutos:30}")
    private long minutosExpiracao;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    public void enviarEmailRecuperacao(String para, String token) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            throw new IllegalStateException("Envio de e-mail não configurado.");
        }

        String urlRedefinicao = urlFrontend + caminhoRedefinicao + "?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(para);
        message.setSubject("Recuperação de Senha - FinDesk");
        message.setText("Olá,\n\nVocê solicitou a redefinição de sua senha. Clique no link abaixo para criar uma nova senha:\n\n"
                + urlRedefinicao + "\n\nEste link expira em " + minutosExpiracao
                + " minutos.\nSe você não solicitou isso, ignore este e-mail.");

        mailSender.send(message);
    }
}
