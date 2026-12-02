package com.ifpr.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifpr.backend.dto.CarteiraRequest;
import com.ifpr.backend.dto.CarteiraResponse;
import com.ifpr.backend.enums.PapelCarteira;
import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.CarteiraRepository;
import com.ifpr.backend.security.UsuarioLogado;

@Service
public class CarteiraService {

    private final CarteiraRepository carteiraRepository;
    private final AcessoCarteira acesso;
    private final UsuarioLogado usuarioLogado;

    public CarteiraService(
            CarteiraRepository carteiraRepository,
            AcessoCarteira acesso,
            UsuarioLogado usuarioLogado) {
        this.carteiraRepository = carteiraRepository;
        this.acesso = acesso;
        this.usuarioLogado = usuarioLogado;
    }

    @Transactional(readOnly = true)
    public List<CarteiraResponse> listar() {
        Usuario usuario = usuarioLogado.obter();

        return carteiraRepository.findAcessiveis(usuario).stream()
                .map(carteira -> CarteiraResponse.de(carteira, acesso.papel(carteira, usuario)))
                .toList();
    }

    @Transactional(readOnly = true)
    public CarteiraResponse buscar(Long id) {
        Usuario usuario = usuarioLogado.obter();
        Carteira carteira = acesso.carregar(id, usuario, false, false);

        return CarteiraResponse.de(carteira, acesso.papel(carteira, usuario));
    }

    @Transactional
    public CarteiraResponse cadastrar(CarteiraRequest request) {
        Carteira carteira = new Carteira();
        carteira.setDono(usuarioLogado.carregar());
        carteira.setNome(request.nome().trim());
        carteira.setDescricao(request.descricao());
        carteira.setSaldo(normalizar(request.saldo()));

        return CarteiraResponse.de(carteiraRepository.save(carteira), PapelCarteira.DONO);
    }

    @Transactional
    public CarteiraResponse atualizar(Long id, CarteiraRequest request) {
        Usuario usuario = usuarioLogado.obter();
        Carteira carteira = acesso.carregar(id, usuario, true, true);
        acesso.exigirDono(carteira, usuario);

        carteira.setNome(request.nome().trim());
        carteira.setDescricao(request.descricao());

        if (request.saldo() != null) {
            carteira.setSaldo(normalizar(request.saldo()));
        }

        return CarteiraResponse.de(carteiraRepository.save(carteira), PapelCarteira.DONO);
    }

    @Transactional
    public void excluir(Long id) {
        Carteira carteira = acesso.carregarComoDono(id, usuarioLogado.obter());
        carteiraRepository.delete(carteira);
    }

    private BigDecimal normalizar(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor.setScale(2, RoundingMode.HALF_UP);
    }
}
