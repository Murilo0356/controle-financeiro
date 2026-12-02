package com.ifpr.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifpr.backend.dto.CarteiraMembroRequest;
import com.ifpr.backend.dto.CarteiraMembroResponse;
import com.ifpr.backend.dto.IdRef;
import com.ifpr.backend.enums.PapelCarteira;
import com.ifpr.backend.enums.TipoEventoTempoReal;
import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.CarteiraMembro;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.CarteiraMembroRepository;
import com.ifpr.backend.repository.CarteiraRepository;
import com.ifpr.backend.repository.UsuarioRepository;
import com.ifpr.backend.security.UsuarioLogado;

@Service
public class CarteiraMembroService {

    private final CarteiraMembroRepository carteiraMembroRepository;
    private final CarteiraRepository carteiraRepository;
    private final UsuarioRepository usuarioRepository;
    private final AcessoCarteira acesso;
    private final UsuarioLogado usuarioLogado;
    private final PublicadorEventos publicadorEventos;

    public CarteiraMembroService(
            CarteiraMembroRepository carteiraMembroRepository,
            CarteiraRepository carteiraRepository,
            UsuarioRepository usuarioRepository,
            AcessoCarteira acesso,
            UsuarioLogado usuarioLogado,
            PublicadorEventos publicadorEventos) {

        this.carteiraMembroRepository = carteiraMembroRepository;
        this.carteiraRepository = carteiraRepository;
        this.usuarioRepository = usuarioRepository;
        this.acesso = acesso;
        this.usuarioLogado = usuarioLogado;
        this.publicadorEventos = publicadorEventos;
    }

    @Transactional(readOnly = true)
    public List<CarteiraMembroResponse> listar(Long carteiraId) {
        Usuario usuario = usuarioLogado.obter();

        List<CarteiraMembro> membros;

        if (carteiraId != null) {
            Carteira carteira = acesso.carregar(
                    carteiraId,
                    usuario,
                    false,
                    false
            );

            membros = carteiraMembroRepository.findByCarteira(carteira);
        } else {
            List<Carteira> carteiras =
                    carteiraRepository.findAcessiveis(usuario);

            membros = carteiras.isEmpty()
                    ? List.of()
                    : carteiraMembroRepository.findByCarteiraIn(carteiras);
        }

        return membros.stream()
                .map(CarteiraMembroResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public CarteiraMembroResponse buscar(Long id) {
        CarteiraMembro membro = obter(id);

        acesso.carregar(
                membro.getCarteira().getId(),
                usuarioLogado.obter(),
                false,
                false
        );

        return CarteiraMembroResponse.de(membro);
    }

    @Transactional
    public CarteiraMembroResponse cadastrar(
            CarteiraMembroRequest request) {

        Usuario usuario = usuarioLogado.obter();

        Long carteiraId = IdRef.resolver(
                request.carteiraId(),
                request.carteira()
        );

        Long usuarioId = IdRef.resolver(
                request.usuarioId(),
                request.usuario()
        );

        String email = request.email() == null
                ? null
                : request.email().trim();

        if (carteiraId == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Informe a carteira."
            );
        }

        if (usuarioId == null && (email == null || email.isBlank())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Informe o usuário ou o e-mail."
            );
        }

        Carteira carteira = acesso.carregarComoDono(
                carteiraId,
                usuario
        );

        PapelCarteira papel = validarPapel(request.papel());

        Usuario convidado;

        if (usuarioId != null) {
            convidado = usuarioRepository.findById(usuarioId)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "Usuário não encontrado."
                    ));
        } else {
            convidado = usuarioRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "Não existe um usuário cadastrado com este e-mail."
                    ));
        }

        if (convidado.getId().equals(carteira.getDono().getId())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "O dono já possui acesso total à carteira."
            );
        }

        if (carteiraMembroRepository.existsByCarteiraAndUsuario(
                carteira,
                convidado
        )) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Este usuário já participa da carteira."
            );
        }

        CarteiraMembro membro = new CarteiraMembro();

        membro.setCarteira(carteira);
        membro.setUsuario(convidado);
        membro.setPapel(papel);

        CarteiraMembro salvo =
                carteiraMembroRepository.save(membro);

        publicadorEventos.membro(
                TipoEventoTempoReal.MEMBRO_ADICIONADO,
                carteira,
                convidado
        );

        return CarteiraMembroResponse.de(salvo);
    }

    @Transactional
    public CarteiraMembroResponse atualizar(
            Long id,
            CarteiraMembroRequest request) {

        CarteiraMembro membro = obter(id);

        acesso.carregarComoDono(
                membro.getCarteira().getId(),
                usuarioLogado.obter()
        );

        membro.setPapel(validarPapel(request.papel()));

        CarteiraMembro salvo =
                carteiraMembroRepository.save(membro);

        publicadorEventos.membro(
                TipoEventoTempoReal.MEMBRO_ALTERADO,
                membro.getCarteira(),
                membro.getUsuario()
        );

        return CarteiraMembroResponse.de(salvo);
    }

    @Transactional
    public void excluir(Long id) {
        Usuario usuario = usuarioLogado.obter();

        CarteiraMembro membro = obter(id);

        boolean saindoDaCarteira =
                membro.getUsuario().getId().equals(usuario.getId());

        if (!saindoDaCarteira) {
            acesso.carregarComoDono(
                    membro.getCarteira().getId(),
                    usuario
            );
        }

        publicadorEventos.membro(
                TipoEventoTempoReal.MEMBRO_REMOVIDO,
                membro.getCarteira(),
                membro.getUsuario()
        );

        carteiraMembroRepository.delete(membro);
    }

    private CarteiraMembro obter(Long id) {
        return carteiraMembroRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Membro não encontrado."
                ));
    }

    private PapelCarteira validarPapel(PapelCarteira papel) {
        if (papel == null) {
            return PapelCarteira.VISUALIZADOR;
        }

        if (papel == PapelCarteira.DONO) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Não é possível atribuir o papel de dono a um membro."
            );
        }

        return papel;
    }
}
