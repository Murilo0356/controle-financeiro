
package com.ifpr.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifpr.backend.dto.IdRef;
import com.ifpr.backend.dto.TransacaoRequest;
import com.ifpr.backend.dto.TransacaoResponse;
import com.ifpr.backend.enums.TipoEventoTempoReal;
import com.ifpr.backend.enums.TipoTransacao;
import com.ifpr.backend.exception.ApiException;
import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.Categoria;
import com.ifpr.backend.model.Transacao;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.CarteiraRepository;
import com.ifpr.backend.repository.CategoriaRepository;
import com.ifpr.backend.repository.TransacaoRepository;
import com.ifpr.backend.security.UsuarioLogado;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final CarteiraRepository carteiraRepository;
    private final CategoriaRepository categoriaRepository;
    private final AcessoCarteira acesso;
    private final UsuarioLogado usuarioLogado;
    private final PublicadorEventos publicadorEventos;

    public TransacaoService(
            TransacaoRepository transacaoRepository,
            CarteiraRepository carteiraRepository,
            CategoriaRepository categoriaRepository,
            AcessoCarteira acesso,
            UsuarioLogado usuarioLogado,
            PublicadorEventos publicadorEventos) {

        this.transacaoRepository = transacaoRepository;
        this.carteiraRepository = carteiraRepository;
        this.categoriaRepository = categoriaRepository;
        this.acesso = acesso;
        this.usuarioLogado = usuarioLogado;
        this.publicadorEventos = publicadorEventos;
    }

    @Transactional(readOnly = true)
    public List<TransacaoResponse> listar() {
        List<Carteira> carteiras =
                carteiraRepository.findAcessiveis(usuarioLogado.obter());

        if (carteiras.isEmpty()) {
            return List.of();
        }

        return transacaoRepository
                .findByCarteiraInOrderByDataDescIdDesc(carteiras)
                .stream()
                .map(TransacaoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public TransacaoResponse buscar(Long id) {
        Transacao transacao = obter(id);

        acesso.carregar(
                transacao.getCarteira().getId(),
                usuarioLogado.obter(),
                false,
                false
        );

        return TransacaoResponse.de(transacao);
    }

    @Transactional
    public TransacaoResponse cadastrar(TransacaoRequest request) {
        Usuario usuario = usuarioLogado.obter();

        if (request.tipo() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Tipo obrigatório"
            );
        }

        if (request.valor() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Valor obrigatório"
            );
        }

        if (request.data() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Data obrigatória"
            );
        }

        Carteira carteira = resolverCarteiraDeCadastro(request, usuario);
        Categoria categoria = resolverCategoria(request, usuario);

        validarCategoria(categoria, request.tipo());

        Transacao transacao = new Transacao();

        transacao.setCarteira(carteira);
        transacao.setCategoria(categoria);
        transacao.setCriadoPor(usuarioLogado.carregar());
        transacao.setTipo(request.tipo());
        transacao.setValor(normalizar(request.valor()));
        transacao.setDescricao(request.descricao());
        transacao.setData(request.data());

        aplicar(
                carteira,
                transacao.getTipo(),
                transacao.getValor(),
                1
        );

        carteiraRepository.save(carteira);

        Transacao salva = transacaoRepository.save(transacao);

        publicadorEventos.transacao(
                TipoEventoTempoReal.TRANSACAO_CRIADA,
                carteira,
                salva
        );

        return TransacaoResponse.de(salva);
    }

    @Transactional
    public TransacaoResponse atualizar(
            Long id,
            TransacaoRequest request) {

        Usuario usuario = usuarioLogado.obter();

        Long origemId = carteiraIdDaTransacao(id);

        Long novaCarteiraId = IdRef.resolver(
                request.carteiraId(),
                request.carteira()
        );

        Long destinoId = novaCarteiraId != null
                ? novaCarteiraId
                : origemId;

        Carteira origem;
        Carteira destino;

        if (destinoId.equals(origemId)) {

            origem = acesso.carregar(
                    origemId,
                    usuario,
                    true,
                    true
            );

            destino = origem;

        } else if (origemId < destinoId) {

            origem = acesso.carregar(
                    origemId,
                    usuario,
                    true,
                    true
            );

            destino = acesso.carregar(
                    destinoId,
                    usuario,
                    true,
                    true
            );

        } else {

            destino = acesso.carregar(
                    destinoId,
                    usuario,
                    true,
                    true
            );

            origem = acesso.carregar(
                    origemId,
                    usuario,
                    true,
                    true
            );
        }

        Transacao transacao = obter(id);

        exigirCarteira(transacao, origemId);

        Categoria categoria = transacao.getCategoria();

        Long novaCategoriaId = IdRef.resolver(
                request.categoriaId(),
                request.categoria()
        );

        if (novaCategoriaId != null) {
            categoria = resolverCategoria(request, usuario);
        }

        TipoTransacao tipoFinal = request.tipo() != null
                ? request.tipo()
                : transacao.getTipo();

        validarCategoria(categoria, tipoFinal);

        aplicar(
                origem,
                transacao.getTipo(),
                transacao.getValor(),
                -1
        );

        if (request.descricao() != null) {
            transacao.setDescricao(request.descricao());
        }

        if (request.valor() != null) {
            transacao.setValor(normalizar(request.valor()));
        }

        if (request.data() != null) {
            transacao.setData(request.data());
        }

        transacao.setTipo(tipoFinal);
        transacao.setCategoria(categoria);
        transacao.setCarteira(destino);

        aplicar(
                destino,
                transacao.getTipo(),
                transacao.getValor(),
                1
        );

        carteiraRepository.save(origem);

        if (destino != origem) {
            carteiraRepository.save(destino);
        }

        Transacao salva = transacaoRepository.save(transacao);

        publicadorEventos.transacao(
                TipoEventoTempoReal.TRANSACAO_ATUALIZADA,
                origem,
                salva
        );

        if (destino != origem) {
            publicadorEventos.transacao(
                    TipoEventoTempoReal.TRANSACAO_ATUALIZADA,
                    destino,
                    salva
            );
        }

        return TransacaoResponse.de(salva);
    }

    @Transactional
    public void excluir(Long id) {
        Long carteiraId = carteiraIdDaTransacao(id);

        Carteira carteira = acesso.carregar(
                carteiraId,
                usuarioLogado.obter(),
                true,
                true
        );

        Transacao transacao = obter(id);

        exigirCarteira(transacao, carteiraId);

        aplicar(
                carteira,
                transacao.getTipo(),
                transacao.getValor(),
                -1
        );

        carteiraRepository.save(carteira);

        publicadorEventos.transacao(
                TipoEventoTempoReal.TRANSACAO_EXCLUIDA,
                carteira,
                transacao
        );

        transacaoRepository.delete(transacao);
    }

    private Long carteiraIdDaTransacao(Long id) {
        return transacaoRepository.findCarteiraIdById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Transação não encontrada."
                ));
    }

    private void exigirCarteira(
            Transacao transacao,
            Long carteiraId) {

        if (!transacao.getCarteira().getId().equals(carteiraId)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "A transação foi alterada por outro usuário. Tente novamente."
            );
        }
    }

    private Transacao obter(Long id) {
        return transacaoRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Transação não encontrada."
                ));
    }

    private Carteira resolverCarteiraDeCadastro(
            TransacaoRequest request,
            Usuario usuario) {

        Long carteiraId = IdRef.resolver(
                request.carteiraId(),
                request.carteira()
        );

        if (carteiraId != null) {
            return acesso.carregar(
                    carteiraId,
                    usuario,
                    true,
                    true
            );
        }

        Carteira padrao = carteiraRepository
                .findFirstByDonoOrderByIdAsc(usuario)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Cadastre uma carteira antes de lançar transações."
                ));

        return acesso.carregar(
                padrao.getId(),
                usuario,
                true,
                true
        );
    }

    private Categoria resolverCategoria(
            TransacaoRequest request,
            Usuario usuario) {

        Long categoriaId = IdRef.resolver(
                request.categoriaId(),
                request.categoria()
        );

        if (categoriaId == null) {
            return null;
        }

        return categoriaRepository.findById(categoriaId)
                .filter(categoria ->
                        categoria.getUsuario().getId().equals(usuario.getId())
                )
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Categoria inválida."
                ));
    }

    private void validarCategoria(
            Categoria categoria,
            TipoTransacao tipo) {

        if (categoria != null
                && categoria.getTipo() != null
                && categoria.getTipo() != tipo) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "A categoria selecionada não é do tipo da transação."
            );
        }
    }

    private void aplicar(
            Carteira carteira,
            TipoTransacao tipo,
            BigDecimal valor,
            int sinal) {

        BigDecimal saldo = carteira.getSaldo() != null
                ? carteira.getSaldo()
                : BigDecimal.ZERO;

        BigDecimal efeito = tipo == TipoTransacao.RECEITA
                ? valor
                : valor.negate();

        if (sinal < 0) {
            efeito = efeito.negate();
        }

        carteira.setSaldo(
                saldo.add(efeito).setScale(2, RoundingMode.HALF_UP)
        );
    }

    private BigDecimal normalizar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
