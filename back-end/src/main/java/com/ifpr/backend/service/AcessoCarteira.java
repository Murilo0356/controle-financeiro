package com.ifpr.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.ifpr.backend.enums.PapelCarteira;
import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.CarteiraMembro;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.CarteiraMembroRepository;
import com.ifpr.backend.repository.CarteiraRepository;

@Component
public class AcessoCarteira {

    private final CarteiraRepository carteiraRepository;
    private final CarteiraMembroRepository carteiraMembroRepository;

    public AcessoCarteira(CarteiraRepository carteiraRepository, CarteiraMembroRepository carteiraMembroRepository) {
        this.carteiraRepository = carteiraRepository;
        this.carteiraMembroRepository = carteiraMembroRepository;
    }

    public PapelCarteira papel(Carteira carteira, Usuario usuario) {
        if (carteira.getDono().getId().equals(usuario.getId())) {
            return PapelCarteira.DONO;
        }

        return carteiraMembroRepository.findByCarteiraAndUsuario(carteira, usuario)
                .map(CarteiraMembro::getPapel)
                .map(papel -> papel != null ? papel : PapelCarteira.VISUALIZADOR)
                .orElse(null);
    }

    public Carteira carregar(Long id, Usuario usuario, boolean escrita, boolean bloquear) {
        Carteira carteira = (bloquear ? carteiraRepository.findByIdParaAtualizar(id) : carteiraRepository.findById(id))
                .orElseThrow(this::naoEncontrada);

        PapelCarteira papel = papel(carteira, usuario);

        if (papel == null) {
            throw naoEncontrada();
        }

        if (escrita && papel == PapelCarteira.VISUALIZADOR) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Você não tem permissão para alterar esta carteira.");
        }

        return carteira;
    }

    public Carteira carregarComoDono(Long id, Usuario usuario) {
        Carteira carteira = carregar(id, usuario, false, false);

        exigirDono(carteira, usuario);

        return carteira;
    }

    public void exigirDono(Carteira carteira, Usuario usuario) {
        if (!carteira.getDono().getId().equals(usuario.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Apenas o dono da carteira pode realizar esta ação.");
        }
    }

    private ApiException naoEncontrada() {
        return new ApiException(HttpStatus.NOT_FOUND, "Carteira não encontrada.");
    }
}
