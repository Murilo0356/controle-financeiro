import { useCallback, useEffect, useState } from "react";
import { FaTrash, FaUserPlus } from "react-icons/fa6";

import Modal from "../Componentes/Modal";
import Carregando from "../Componentes/Carregando";
import { useAtualizarAoVivo } from "../../contexts/TempoRealContext";
import carteiraMembroService from "../../services/carteiraMembroService";
import { extrairMensagem } from "../../utils/erros";

function iniciais(nome) {
    return (nome || "?").trim().split(/\s+/).slice(0, 2).map((p) => p[0]).join("").toUpperCase();
}

function ModalMembros({ carteira, onFechar, aoAlterar }) {
    const [membros, setMembros] = useState([]);
    const [carregando, setCarregando] = useState(true);
    const [email, setEmail] = useState("");
    const [papel, setPapel] = useState("EDITOR");
    const [enviando, setEnviando] = useState(false);
    const [erro, setErro] = useState("");

    const carregar = useCallback(async () => {
        try {
            setMembros(await carteiraMembroService.listarPorCarteira(carteira.id));
        } catch (err) {
            setErro(extrairMensagem(err, "Não foi possível carregar os membros."));
        } finally {
            setCarregando(false);
        }
    }, [carteira.id]);

    useEffect(() => {
        carregar();
    }, [carregar]);

    useAtualizarAoVivo((evento) => {
        if (evento.carteiraId === carteira.id) carregar();
    });

    async function convidar(e) {
        e.preventDefault();
        setErro("");

        if (!email.trim()) {
            setErro("Informe o e-mail de quem você quer convidar.");
            return;
        }

        setEnviando(true);

        try {
            await carteiraMembroService.cadastrar({
                carteiraId: carteira.id,
                email: email.trim(),
                papel
            });

            setEmail("");
            await carregar();
            aoAlterar();
        } catch (err) {
            setErro(extrairMensagem(err, "Não foi possível adicionar o membro."));
        } finally {
            setEnviando(false);
        }
    }

    async function alterarPapel(membro, novoPapel) {
        setErro("");

        try {
            await carteiraMembroService.atualizar(membro.id, { papel: novoPapel });
            await carregar();
        } catch (err) {
            setErro(extrairMensagem(err, "Não foi possível alterar a permissão."));
        }
    }

    async function remover(membro) {
        if (!window.confirm(`Remover ${membro.usuario.nome} desta carteira?`)) return;

        setErro("");

        try {
            await carteiraMembroService.excluir(membro.id);
            await carregar();
            aoAlterar();
        } catch (err) {
            setErro(extrairMensagem(err, "Não foi possível remover o membro."));
        }
    }

    return (
        <Modal titulo={`Compartilhar "${carteira.nome}"`} onFechar={onFechar}>
            {carregando ? (
                <Carregando texto="Carregando membros..." />
            ) : membros.length === 0 ? (
                <p className="estado-vazio">Esta carteira ainda não foi compartilhada com ninguém.</p>
            ) : (
                <ul className="membros-lista">
                    {membros.map((membro) => (
                        <li key={membro.id} className="membro-item">
                            <span className="membro-avatar">{iniciais(membro.usuario.nome)}</span>
                            <span className="membro-nome">{membro.usuario.nome}</span>
                            <select
                                className="campo"
                                aria-label={`Permissão de ${membro.usuario.nome}`}
                                value={membro.papel}
                                onChange={(e) => alterarPapel(membro, e.target.value)}
                            >
                                <option value="EDITOR">Editor</option>
                                <option value="VISUALIZADOR">Visualizador</option>
                            </select>
                            <button
                                type="button"
                                className="btn-icone btn-icone-perigo"
                                onClick={() => remover(membro)}
                                title="Remover da carteira"
                                aria-label={`Remover ${membro.usuario.nome}`}
                            >
                                <FaTrash />
                            </button>
                        </li>
                    ))}
                </ul>
            )}

            <form className="modal-form" onSubmit={convidar} noValidate>
                <div className="form-grupo">
                    <label htmlFor="convite-email">Convidar pelo e-mail</label>
                    <div className="convite-linha">
                        <input
                            id="convite-email"
                            type="email"
                            className="campo"
                            placeholder="email@exemplo.com"
                            value={email}
                            disabled={enviando}
                            onChange={(e) => setEmail(e.target.value)}
                        />
                        <select
                            className="campo"
                            aria-label="Permissão do convidado"
                            value={papel}
                            onChange={(e) => setPapel(e.target.value)}
                        >
                            <option value="EDITOR">Editor</option>
                            <option value="VISUALIZADOR">Visualizador</option>
                        </select>
                    </div>
                </div>

                {erro && <p className="form-erro" role="alert">{erro}</p>}

                <div className="modal-acoes">
                    <button type="button" className="btn btn-secundario" onClick={onFechar}>
                        Fechar
                    </button>
                    <button type="submit" className="btn btn-primario" disabled={enviando}>
                        <FaUserPlus /> {enviando ? "Adicionando..." : "Adicionar"}
                    </button>
                </div>
            </form>
        </Modal>
    );
}

export default ModalMembros;
