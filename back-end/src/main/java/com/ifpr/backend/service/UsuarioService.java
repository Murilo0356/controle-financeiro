package com.ifpr.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifpr.backend.dto.UsuarioAtualizarRequest;
import com.ifpr.backend.dto.UsuarioCadastroRequest;
import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.UsuarioRepository;
import com.ifpr.backend.security.UsuarioLogado;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioLogado usuarioLogado;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            UsuarioLogado usuarioLogado) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioLogado = usuarioLogado;
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        exigirProprioUsuario(id);
        return carregar(id);
    }

    @Transactional
    public Usuario cadastrar(UsuarioCadastroRequest request) {
        String email = request.email().trim();

        if (usuarioRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(request.nome().trim());
        usuario.setEmail(email);
        usuario.setSenhaCriptografada(passwordEncoder.encode(request.senhaCriptografada()));

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(Long id, UsuarioAtualizarRequest request) {
        exigirProprioUsuario(id);
        Usuario usuario = carregar(id);

        if (request.nome() != null && !request.nome().isBlank()) {
            usuario.setNome(request.nome().trim());
        }

        if (request.email() != null && !request.email().isBlank()) {
            String novoEmail = request.email().trim();

            boolean emailEmUso = usuarioRepository.findByEmail(novoEmail)
                    .filter(outro -> !outro.getId().equals(id))
                    .isPresent();

            if (emailEmUso) {
                throw new ApiException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
            }

            usuario.setEmail(novoEmail);
        }

        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario login(String email, String senha) {
        Usuario usuario = usuarioRepository.findByEmail(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("E-mail ou senha inválidos."));

        if (!passwordEncoder.matches(senha, usuario.getSenhaCriptografada())) {
            throw new IllegalArgumentException("E-mail ou senha inválidos.");
        }

        return usuario;
    }

    @Transactional
    public void alterarSenha(Long id, String senhaAtual, String novaSenha) {
        exigirProprioUsuario(id);
        Usuario usuario = carregar(id);

        if (!passwordEncoder.matches(senhaAtual, usuario.getSenhaCriptografada())) {
            throw new BadCredentialsException("A senha atual está incorreta.");
        }

        usuario.setSenhaCriptografada(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void excluir(Long id) {
        exigirProprioUsuario(id);
        usuarioRepository.delete(carregar(id));
    }

    private Usuario carregar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    private void exigirProprioUsuario(Long id) {
        if (!usuarioLogado.obter().getId().equals(id)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Você só pode acessar os seus próprios dados.");
        }
    }
}
