import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { FaPlus, FaTrash, FaTag } from "react-icons/fa6";

import LayoutApp from "../Componentes/LayoutApp";
import Carregando from "../Componentes/Carregando";
import Modal from "../Componentes/Modal";
import { buscarUsuarioLogado } from "../../services/dashboardService";
import categoriaService from "../../services/categoriaService";

const ICONE_PADRAO = "tag";
const COR_PADRAO = "#2563eb";

function Categorias() {
    const navigate = useNavigate();

    const [categorias, setCategorias] = useState([]);
    const [carregando, setCarregando] = useState(true);
    const [modalAberto, setModalAberto] = useState(false);

    const [filtroTipo, setFiltroTipo] = useState("TODOS");
    const [busca, setBusca] = useState("");

    const [nome, setNome] = useState("");
    const [tipo, setTipo] = useState("DESPESA");
    const [cor, setCor] = useState(COR_PADRAO);
    const [erroModal, setErroModal] = useState("");

    const carregarCategorias = useCallback(async () => {
        setCarregando(true);

        try {
            const lista = await categoriaService.listarTodos();
            setCategorias(lista || []);
        } catch (erro) {
            console.error("Erro ao carregar categorias:", erro);
        } finally {
            setCarregando(false);
        }
    }, []);

    useEffect(() => {
        if (!buscarUsuarioLogado()) {
            navigate("/login", { replace: true });
            return;
        }

        carregarCategorias();
    }, [navigate, carregarCategorias]);

    function abrirModal() {
        setErroModal("");
        setModalAberto(true);
    }

    function fecharModal() {
        setModalAberto(false);
    }

    async function handleSalvarCategoria(e) {
        e.preventDefault();
        setErroModal("");

        if (!nome.trim()) {
            setErroModal("Informe o nome da categoria.");
            return;
        }

        try {
            await categoriaService.cadastrar({
                nome: nome.trim(),
                tipo,
                cor,
                icone: ICONE_PADRAO
            });

            setNome("");
            setTipo("DESPESA");
            setCor(COR_PADRAO);
            setModalAberto(false);

            await carregarCategorias();
        } catch (err) {
            setErroModal(err.message || "Erro ao salvar categoria.");
        }
    }

    async function handleExcluir(id) {
        if (!window.confirm("Deseja realmente excluir esta categoria?")) return;

        try {
            await categoriaService.excluir(id);
            setCategorias((anterior) => anterior.filter((cat) => cat.id !== id));
        } catch (err) {
            alert(err.message || "Não foi possível excluir a categoria.");
        }
    }

    const categoriasFiltradas = categorias.filter((cat) => {
        const atendeTipo = filtroTipo === "TODOS" || cat.tipo === filtroTipo;
        const atendeBusca = cat.nome.toLowerCase().includes(busca.toLowerCase());
        return atendeTipo && atendeBusca;
    });

    return (
        <LayoutApp
            titulo="Categorias"
            descricao="Organize suas receitas e despesas por tipos customizados."
        >
            <div className="painel barra-acoes">
                <div className="barra-filtros">
                    <input
                        type="search"
                        className="campo campo-busca"
                        placeholder="Buscar categoria..."
                        aria-label="Buscar categoria"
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
                        <option value="RECEITA">Receita</option>
                        <option value="DESPESA">Despesa</option>
                    </select>
                </div>

                <button type="button" className="btn btn-primario" onClick={abrirModal}>
                    <FaPlus /> Nova categoria
                </button>
            </div>

            {carregando ? (
                <Carregando texto="Carregando categorias..." />
            ) : categoriasFiltradas.length === 0 ? (
                <div className="painel">
                    <p className="estado-vazio">Nenhuma categoria encontrada.</p>
                </div>
            ) : (
                <section className="grade-cartoes">
                    {categoriasFiltradas.map((cat) => {
                        const ehReceita = cat.tipo === "RECEITA";

                        return (
                            <article key={cat.id} className="cartao">
                                <div className="cartao-topo">
                                    <div
                                        className="cartao-icone"
                                        style={{ backgroundColor: cat.cor || COR_PADRAO }}
                                    >
                                        <FaTag />
                                    </div>
                                    <button
                                        type="button"
                                        className="btn-icone btn-icone-perigo"
                                        onClick={() => handleExcluir(cat.id)}
                                        title="Excluir categoria"
                                        aria-label={`Excluir categoria ${cat.nome}`}
                                    >
                                        <FaTrash />
                                    </button>
                                </div>

                                <div className="cartao-info">
                                    <h3 title={cat.nome}>{cat.nome}</h3>
                                    <span className={`badge ${ehReceita ? "badge-receita" : "badge-despesa"}`}>
                                        {ehReceita ? "Receita" : "Despesa"}
                                    </span>
                                </div>
                            </article>
                        );
                    })}
                </section>
            )}

            {modalAberto && (
                <Modal titulo="Nova categoria" onFechar={fecharModal}>
                    <form onSubmit={handleSalvarCategoria} className="modal-form">
                        <div className="form-grupo">
                            <label htmlFor="categoria-nome">Nome da categoria</label>
                            <input
                                id="categoria-nome"
                                type="text"
                                className="campo"
                                placeholder="Ex: Alimentação, Transporte, Lazer..."
                                value={nome}
                                onChange={(e) => setNome(e.target.value)}
                                required
                            />
                        </div>

                        <div className="form-grupo">
                            <label htmlFor="categoria-tipo">Tipo</label>
                            <select
                                id="categoria-tipo"
                                className="campo"
                                value={tipo}
                                onChange={(e) => setTipo(e.target.value)}
                            >
                                <option value="DESPESA">Despesa</option>
                                <option value="RECEITA">Receita</option>
                            </select>
                        </div>

                        <div className="form-grupo">
                            <label htmlFor="categoria-cor">Cor de identificação</label>
                            <div className="campo-cor">
                                <input
                                    id="categoria-cor"
                                    type="color"
                                    value={cor}
                                    onChange={(e) => setCor(e.target.value)}
                                />
                                <span>{cor}</span>
                            </div>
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

export default Categorias;
