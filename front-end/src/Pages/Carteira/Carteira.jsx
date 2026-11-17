import { useCallback, useEffect, useState } from "react";
import { FaPlus, FaTrash, FaWallet } from "react-icons/fa6";

import LayoutApp from "../Componentes/LayoutApp";
import Carregando from "../Componentes/Carregando";
import Modal from "../Componentes/Modal";
import { formatarMoeda } from "../Componentes/formatadores";
import carteiraService from "../../services/carteiraService";

function Carteira() {
    const [carteiras, setCarteiras] = useState([]);
    const [busca, setBusca] = useState("");
    const [modalAberto, setModalAberto] = useState(false);
    const [nome, setNome] = useState("");
    const [saldo, setSaldo] = useState("");
    const [carregando, setCarregando] = useState(true);
    const [erroModal, setErroModal] = useState("");

    const carregarCarteiras = useCallback(async () => {
        try {
            setCarregando(true);
            const dados = await carteiraService.listarTodos();
            setCarteiras(dados || []);
        } catch (erro) {
            console.error("Erro ao carregar carteiras:", erro);
        } finally {
            setCarregando(false);
        }
    }, []);

    useEffect(() => {
        carregarCarteiras();
    }, [carregarCarteiras]);

    function abrirModal() {
        setErroModal("");
        setModalAberto(true);
    }

    function fecharModal() {
        setModalAberto(false);
    }

    async function handleSalvar(e) {
        e.preventDefault();
        setErroModal("");

        if (!nome.trim() || saldo === "") {
            setErroModal("Preencha o nome e o saldo inicial.");
            return;
        }

        try {
            await carteiraService.cadastrar({
                nome: nome.trim(),
                saldo: parseFloat(saldo)
            });

            setNome("");
            setSaldo("");
            setModalAberto(false);
            await carregarCarteiras();
        } catch (erro) {
            console.error("Erro ao salvar carteira:", erro);
            setErroModal(erro.message || "Erro ao salvar carteira.");
        }
    }

    async function handleExcluir(id) {
        if (!window.confirm("Deseja realmente excluir esta carteira?")) return;

        try {
            await carteiraService.excluir(id);
            await carregarCarteiras();
        } catch (erro) {
            console.error("Erro ao excluir carteira:", erro);
            alert(erro.message || "Não foi possível excluir a carteira.");
        }
    }

    const carteirasFiltradas = carteiras.filter((c) =>
        c.nome.toLowerCase().includes(busca.toLowerCase())
    );

    return (
        <LayoutApp titulo="Carteira" descricao="Gerencie suas contas e saldos disponíveis.">
            <div className="painel barra-acoes">
                <div className="barra-filtros">
                    <input
                        type="search"
                        className="campo campo-busca"
                        placeholder="Buscar carteira..."
                        aria-label="Buscar carteira"
                        value={busca}
                        onChange={(e) => setBusca(e.target.value)}
                    />
                </div>

                <button type="button" className="btn btn-primario" onClick={abrirModal}>
                    <FaPlus /> Nova carteira
                </button>
            </div>

            {carregando ? (
                <Carregando texto="Carregando carteiras..." />
            ) : carteirasFiltradas.length === 0 ? (
                <div className="painel">
                    <p className="estado-vazio">Nenhuma carteira encontrada.</p>
                </div>
            ) : (
                <section className="grade-cartoes">
                    {carteirasFiltradas.map((c) => {
                        const saldoNegativo = Number(c.saldo || 0) < 0;

                        return (
                            <article key={c.id} className="cartao">
                                <div className="cartao-topo">
                                    <div className="cartao-icone">
                                        <FaWallet />
                                    </div>
                                    <button
                                        type="button"
                                        className="btn-icone btn-icone-perigo"
                                        onClick={() => handleExcluir(c.id)}
                                        title="Excluir carteira"
                                        aria-label={`Excluir carteira ${c.nome}`}
                                    >
                                        <FaTrash />
                                    </button>
                                </div>

                                <div className="cartao-info">
                                    <h3 title={c.nome}>{c.nome}</h3>
                                    <span className={`badge ${saldoNegativo ? "badge-despesa" : "badge-receita"}`}>
                                        {formatarMoeda(c.saldo)}
                                    </span>
                                </div>
                            </article>
                        );
                    })}
                </section>
            )}

            {modalAberto && (
                <Modal titulo="Nova carteira" onFechar={fecharModal}>
                    <form onSubmit={handleSalvar} className="modal-form">
                        <div className="form-grupo">
                            <label htmlFor="carteira-nome">Nome da carteira</label>
                            <input
                                id="carteira-nome"
                                type="text"
                                className="campo"
                                placeholder="Ex: Conta corrente, Dinheiro"
                                value={nome}
                                onChange={(e) => setNome(e.target.value)}
                                required
                            />
                        </div>

                        <div className="form-grupo">
                            <label htmlFor="carteira-saldo">Saldo inicial (R$)</label>
                            <input
                                id="carteira-saldo"
                                type="number"
                                step="0.01"
                                className="campo"
                                placeholder="0,00"
                                value={saldo}
                                onChange={(e) => setSaldo(e.target.value)}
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

export default Carteira;
