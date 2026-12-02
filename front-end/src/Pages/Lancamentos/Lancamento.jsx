import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { FaPlus } from "react-icons/fa6";

import LayoutApp from "../Componentes/LayoutApp";
import Carregando from "../Componentes/Carregando";
import Modal from "../Componentes/Modal";
import ItemLancamento from "../Componentes/ItemLancamento";
import { dataLocalISO, extrairLista } from "../../utils/formatadores";
import { podeEditar } from "../../utils/papeis";
import { extrairMensagem } from "../../utils/erros";
import { useAtualizarAoVivo } from "../../contexts/TempoRealContext";

import { buscarUsuarioLogado } from "../../services/dashboardService";
import lancamentoService from "../../services/transacaoService";
import categoriaService from "../../services/categoriaService";
import carteiraService from "../../services/carteiraService";

function Lancamentos() {
    const navigate = useNavigate();
    const usuarioId = buscarUsuarioLogado()?.id;

    const [lancamentos, setLancamentos] = useState([]);
    const [categorias, setCategorias] = useState([]);
    const [carteiras, setCarteiras] = useState([]);
    const [carregando, setCarregando] = useState(true);
    const [modalAberto, setModalAberto] = useState(false);

    const [filtroTipo, setFiltroTipo] = useState("TODOS");
    const [filtroCarteira, setFiltroCarteira] = useState("TODAS");
    const [busca, setBusca] = useState("");

    const [descricao, setDescricao] = useState("");
    const [valor, setValor] = useState("");
    const [tipo, setTipo] = useState("DESPESA");
    const [carteiraId, setCarteiraId] = useState("");
    const [categoriaId, setCategoriaId] = useState("");
    const [data, setData] = useState(dataLocalISO());
    const [erroModal, setErroModal] = useState("");

    const carregarDados = useCallback(async (silencioso = false) => {
        if (!silencioso) setCarregando(true);

        try {
            const [listaLancamentos, listaCategorias, listaCarteiras] = await Promise.all([
                lancamentoService.listarTodos(),
                categoriaService.listarTodos().catch(() => []),
                carteiraService.listarTodos().catch(() => [])
            ]);

            setLancamentos(extrairLista(listaLancamentos));
            setCategorias(extrairLista(listaCategorias));
            setCarteiras(extrairLista(listaCarteiras));
        } catch (erro) {
            console.error("Erro ao carregar lançamentos:", erro);
            if (!silencioso) setLancamentos([]);
        } finally {
            if (!silencioso) setCarregando(false);
        }
    }, []);

    useEffect(() => {
        if (!buscarUsuarioLogado()) {
            navigate("/login", { replace: true });
            return;
        }

        carregarDados();
    }, [navigate, carregarDados]);

    useAtualizarAoVivo(() => carregarDados(true));

    const carteirasEditaveis = carteiras.filter((c) => podeEditar(c.papel));
    const existeCompartilhada = carteiras.some((c) => c.papel !== "DONO" || c.totalMembros > 0);
    const mostrarOrigem = carteiras.length > 1 || existeCompartilhada;

    function abrirModal() {
        setErroModal("");
        setData(dataLocalISO());
        setCarteiraId(carteirasEditaveis[0] ? String(carteirasEditaveis[0].id) : "");
        setModalAberto(true);
    }

    function fecharModal() {
        setModalAberto(false);
    }

    function alterarTipo(novoTipo) {
        setTipo(novoTipo);
        setCategoriaId("");
    }

    async function handleSalvarLancamento(e) {
        e.preventDefault();
        setErroModal("");

        if (!carteiraId) {
            setErroModal("Cadastre uma carteira antes de lançar transações.");
            return;
        }

        if (!descricao.trim() || !valor || !data) {
            setErroModal("Preencha os campos obrigatórios.");
            return;
        }

        try {
            await lancamentoService.criar({
                descricao: descricao.trim(),
                valor: parseFloat(valor),
                tipo,
                data,
                carteiraId: Number(carteiraId),
                categoryId: categoriaId ? Number(categoriaId) : null
            });

            setDescricao("");
            setValor("");
            setTipo("DESPESA");
            setCategoriaId("");
            setModalAberto(false);

            await carregarDados(true);
        } catch (err) {
            setErroModal(extrairMensagem(err, "Erro ao salvar lançamento."));
        }
    }

    async function handleExcluir(id) {
        if (!window.confirm("Deseja realmente excluir este lançamento?")) return;

        try {
            await lancamentoService.excluir(id);
            await carregarDados(true);
        } catch (err) {
            alert(extrairMensagem(err, "Erro ao excluir lançamento."));
        }
    }

    function podeExcluir(item) {
        const carteira = carteiras.find((c) => c.id === item.carteiraId);
        return carteira ? podeEditar(carteira.papel) : false;
    }

    const lancamentosFiltrados = lancamentos.filter((item) => {
        if (!item) return false;

        const tipoItem = String(item.tipo || item.type || "").toUpperCase();
        const atendeTipo = filtroTipo === "TODOS" || tipoItem === filtroTipo;
        const atendeCarteira = filtroCarteira === "TODAS" || String(item.carteiraId) === filtroCarteira;

        const textoDescricao = String(item.descricao || item.description || "");
        const atendeBusca = textoDescricao.toLowerCase().includes(busca.toLowerCase());

        return atendeTipo && atendeCarteira && atendeBusca;
    });

    const categoriasDoTipo = categorias.filter(
        (cat) => String(cat.tipo || cat.type || "").toUpperCase() === tipo
    );

    return (
        <LayoutApp
            titulo="Lançamentos"
            descricao="Gerencie todas as suas entradas e saídas de forma simples."
        >
            <div className="painel barra-acoes">
                <div className="barra-filtros">
                    <input
                        type="search"
                        className="campo campo-busca"
                        placeholder="Buscar por descrição..."
                        aria-label="Buscar por descrição"
                        value={busca}
                        onChange={(e) => setBusca(e.target.value)}
                    />

                    <select
                        className="campo"
                        aria-label="Filtrar por tipo"
                        value={filtroTipo}
                        onChange={(e) => setFiltroTipo(e.target.value)}
                    >
                        <option value="TODOS">Todos os tipos</option>
                        <option value="RECEITA">Receitas</option>
                        <option value="DESPESA">Despesas</option>
                    </select>

                    {carteiras.length > 1 && (
                        <select
                            className="campo"
                            aria-label="Filtrar por carteira"
                            value={filtroCarteira}
                            onChange={(e) => setFiltroCarteira(e.target.value)}
                        >
                            <option value="TODAS">Todas as carteiras</option>
                            {carteiras.map((c) => (
                                <option key={c.id} value={c.id}>{c.nome}</option>
                            ))}
                        </select>
                    )}
                </div>

                <button type="button" className="btn btn-primario" onClick={abrirModal}>
                    <FaPlus /> Novo lançamento
                </button>
            </div>

            <section className="painel">
                <h2 className="painel-titulo">Histórico de transações</h2>

                {carregando ? (
                    <Carregando texto="Carregando lançamentos..." />
                ) : lancamentosFiltrados.length === 0 ? (
                    <p className="estado-vazio">Nenhum lançamento encontrado.</p>
                ) : (
                    <ul className="lancamento-lista">
                        {lancamentosFiltrados.map((item) => (
                            <ItemLancamento
                                key={item.id}
                                lancamento={item}
                                comAno
                                mostrarOrigem={mostrarOrigem}
                                usuarioId={usuarioId}
                                onExcluir={podeExcluir(item) ? handleExcluir : undefined}
                            />
                        ))}
                    </ul>
                )}
            </section>

            {modalAberto && (
                <Modal titulo="Novo lançamento" onFechar={fecharModal}>
                    <form onSubmit={handleSalvarLancamento} className="modal-form">
                        <div className="form-grupo">
                            <label htmlFor="lancamento-carteira">Carteira</label>
                            <select
                                id="lancamento-carteira"
                                className="campo"
                                value={carteiraId}
                                onChange={(e) => setCarteiraId(e.target.value)}
                            >
                                {carteirasEditaveis.length === 0 && (
                                    <option value="">Nenhuma carteira disponível</option>
                                )}
                                {carteirasEditaveis.map((c) => (
                                    <option key={c.id} value={c.id}>
                                        {c.nome}{c.papel !== "DONO" ? ` (de ${c.dono?.nome})` : ""}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <div className="form-grupo">
                            <label htmlFor="lancamento-descricao">Descrição</label>
                            <input
                                id="lancamento-descricao"
                                type="text"
                                className="campo"
                                placeholder="Ex: Aluguel, Salário, Mercado..."
                                value={descricao}
                                onChange={(e) => setDescricao(e.target.value)}
                                required
                            />
                        </div>

                        <div className="form-grupo">
                            <label htmlFor="lancamento-valor">Valor (R$)</label>
                            <input
                                id="lancamento-valor"
                                type="number"
                                step="0.01"
                                min="0.01"
                                className="campo"
                                placeholder="0,00"
                                value={valor}
                                onChange={(e) => setValor(e.target.value)}
                                required
                            />
                        </div>

                        <div className="form-grupo">
                            <label htmlFor="lancamento-tipo">Tipo</label>
                            <select
                                id="lancamento-tipo"
                                className="campo"
                                value={tipo}
                                onChange={(e) => alterarTipo(e.target.value)}
                            >
                                <option value="DESPESA">Despesa</option>
                                <option value="RECEITA">Receita</option>
                            </select>
                        </div>

                        <div className="form-grupo">
                            <label htmlFor="lancamento-categoria">Categoria</label>
                            <select
                                id="lancamento-categoria"
                                className="campo"
                                value={categoriaId}
                                onChange={(e) => setCategoriaId(e.target.value)}
                            >
                                <option value="">Sem categoria</option>
                                {categoriasDoTipo.map((cat) => (
                                    <option key={cat.id} value={cat.id}>
                                        {cat.nome || cat.name}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <div className="form-grupo">
                            <label htmlFor="lancamento-data">Data</label>
                            <input
                                id="lancamento-data"
                                type="date"
                                className="campo"
                                value={data}
                                onChange={(e) => setData(e.target.value)}
                                required
                            />
                        </div>

                        {erroModal && <p className="form-erro" role="alert">{erroModal}</p>}

                        <div className="modal-acoes">
                            <button type="button" className="btn btn-secundario" onClick={fecharModal}>
                                Cancelar
                            </button>
                            <button type="submit" className="btn btn-primario" disabled={!carteiraId}>
                                Salvar
                            </button>
                        </div>
                    </form>
                </Modal>
            )}
        </LayoutApp>
    );
}

export default Lancamentos;
