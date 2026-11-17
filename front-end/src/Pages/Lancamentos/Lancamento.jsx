import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { FaPlus } from "react-icons/fa6";

import LayoutApp from "../Componentes/LayoutApp";
import Carregando from "../Componentes/Carregando";
import Modal from "../Componentes/Modal";
import ItemLancamento from "../Componentes/ItemLancamento";
import { dataLocalISO, extrairLista } from "../Componentes/formatadores";

import { buscarUsuarioLogado } from "../../services/dashboardService";
import lancamentoService from "../../services/transacaoService";
import categoriaService from "../../services/categoriaService";

function Lancamentos() {
    const navigate = useNavigate();

    const [lancamentos, setLancamentos] = useState([]);
    const [categorias, setCategorias] = useState([]);
    const [carregando, setCarregando] = useState(true);
    const [modalAberto, setModalAberto] = useState(false);

    const [filtroTipo, setFiltroTipo] = useState("TODOS");
    const [busca, setBusca] = useState("");

    const [descricao, setDescricao] = useState("");
    const [valor, setValor] = useState("");
    const [tipo, setTipo] = useState("DESPESA");
    const [categoriaId, setCategoriaId] = useState("");
    const [data, setData] = useState(dataLocalISO());
    const [erroModal, setErroModal] = useState("");

    const carregarDados = useCallback(async () => {
        try {
            setCarregando(true);

            const resposta = await lancamentoService.listarTodos();
            setLancamentos(extrairLista(resposta));

            try {
                const respostaCategorias = await categoriaService.listarTodos();
                setCategorias(extrairLista(respostaCategorias));
            } catch (erroCategorias) {
                console.warn("Categorias não puderam ser carregadas:", erroCategorias);
                setCategorias([]);
            }
        } catch (erro) {
            console.error("Erro ao carregar lançamentos:", erro);
            setLancamentos([]);
        } finally {
            setCarregando(false);
        }
    }, []);

    useEffect(() => {
        if (!buscarUsuarioLogado()) {
            navigate("/login", { replace: true });
            return;
        }

        carregarDados();
    }, [navigate, carregarDados]);

    function abrirModal() {
        setErroModal("");
        setData(dataLocalISO());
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
                categoryId: categoriaId ? Number(categoriaId) : null
            });

            setDescricao("");
            setValor("");
            setTipo("DESPESA");
            setCategoriaId("");
            setModalAberto(false);

            await carregarDados();
        } catch (err) {
            setErroModal(err.message || "Erro ao salvar lançamento.");
        }
    }

    async function handleExcluir(id) {
        if (!window.confirm("Deseja realmente excluir este lançamento?")) return;

        try {
            await lancamentoService.excluir(id);
            setLancamentos((anterior) => anterior.filter((item) => item.id !== id));
        } catch {
            alert("Erro ao excluir lançamento.");
        }
    }

    const lancamentosFiltrados = lancamentos.filter((item) => {
        if (!item) return false;

        const tipoItem = String(item.tipo || item.type || "").toUpperCase();
        const atendeTipo = filtroTipo === "TODOS" || tipoItem === filtroTipo;

        const textoDescricao = String(item.descricao || item.description || "");
        const atendeBusca = textoDescricao.toLowerCase().includes(busca.toLowerCase());

        return atendeTipo && atendeBusca;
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
                                onExcluir={handleExcluir}
                            />
                        ))}
                    </ul>
                )}
            </section>

            {modalAberto && (
                <Modal titulo="Novo lançamento" onFechar={fecharModal}>
                    <form onSubmit={handleSalvarLancamento} className="modal-form">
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
                                min="0"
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
                                <option value="">Selecione uma categoria...</option>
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
                            <button type="submit" className="btn btn-primario">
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
