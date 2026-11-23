package com.ifpr.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifpr.backend.dto.CategoriaRequest;
import com.ifpr.backend.dto.CategoriaResponse;
import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Categoria;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.CategoriaRepository;
import com.ifpr.backend.repository.TransacaoRepository;
import com.ifpr.backend.security.UsuarioLogado;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final TransacaoRepository transacaoRepository;
    private final UsuarioLogado usuarioLogado;

    public CategoriaService(
            CategoriaRepository categoriaRepository,
            TransacaoRepository transacaoRepository,
            UsuarioLogado usuarioLogado) {
        this.categoriaRepository = categoriaRepository;
        this.transacaoRepository = transacaoRepository;
        this.usuarioLogado = usuarioLogado;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findByUsuarioOrderByNomeAsc(usuarioLogado.obter()).stream()
                .map(CategoriaResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscar(Long id) {
        return CategoriaResponse.de(obterDoUsuario(id));
    }

    @Transactional
    public CategoriaResponse cadastrar(CategoriaRequest request) {
        Categoria categoria = new Categoria();
        categoria.setUsuario(usuarioLogado.carregar());
        preencher(categoria, request);

        return CategoriaResponse.de(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse atualizar(Long id, CategoriaRequest request) {
        Categoria categoria = obterDoUsuario(id);
        preencher(categoria, request);

        return CategoriaResponse.de(categoriaRepository.save(categoria));
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = obterDoUsuario(id);

        transacaoRepository.desvincularCategoria(categoria);
        categoriaRepository.delete(categoria);
    }

    private void preencher(Categoria categoria, CategoriaRequest request) {
        categoria.setNome(request.nome().trim());
        categoria.setTipo(request.tipo());
        categoria.setCor(request.cor());
        categoria.setIcone(request.icone());
    }

    private Categoria obterDoUsuario(Long id) {
        Usuario usuario = usuarioLogado.obter();

        return categoriaRepository.findById(id)
                .filter(categoria -> categoria.getUsuario().getId().equals(usuario.getId()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Categoria não encontrada."));
    }
}
