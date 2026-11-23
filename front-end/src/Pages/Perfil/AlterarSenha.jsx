import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import LayoutApp from "../Componentes/LayoutApp";
import Carregando from "../Componentes/Carregando";
import CampoSenha from "../Componentes/CampoSenha";
import { forcaSenha, corForcaSenha } from "../../utils/ValidarSenha";
import { buscarUsuarioLogado } from "../../services/dashboardService";
import { alterarSenha } from "../../services/authService";

import "./AlterarSenha.css";

function AlterarSenha() {
    const navigate = useNavigate();

    const [usuario, setUsuario] = useState(null);

    const [senhaAtual, setSenhaAtual] = useState("");
    const [novaSenha, setNovaSenha] = useState("");
    const [confirmarSenha, setConfirmarSenha] = useState("");

    const [erro, setErro] = useState("");
    const [erroSenhaAtual, setErroSenhaAtual] = useState("");
    const [sucesso, setSucesso] = useState("");
    const [carregando, setCarregando] = useState(false);

    useEffect(() => {
        const usuarioLogado = buscarUsuarioLogado();

        if (!usuarioLogado) {
            navigate("/login", { replace: true });
            return;
        }

        setUsuario(usuarioLogado);
    }, [navigate]);

    function handleSubmit(e) {
        e.preventDefault();

        setErro("");
        setErroSenhaAtual("");
        setSucesso("");

        if (!senhaAtual || !novaSenha || !confirmarSenha) {
            setErro("Preencha todos os campos.");
            return;
        }

        if (novaSenha.length < 6) {
            setErro("A nova senha deve possuir pelo menos 6 caracteres.");
            return;
        }

        if (novaSenha !== confirmarSenha) {
            setErro("A confirmação não coincide com a nova senha.");
            return;
        }

        setCarregando(true);

        alterarSenha(usuario?.id, senhaAtual, novaSenha)
            .then(() => {
                setSucesso("Senha alterada com sucesso!");
                setSenhaAtual("");
                setNovaSenha("");
                setConfirmarSenha("");
            })
            .catch((err) => {
                if (err.message?.toLowerCase().includes("atual")) {
                    setErroSenhaAtual(err.message);
                } else {
                    setErro(err.message || "Erro ao alterar a senha.");
                }
            })
            .finally(() => {
                setCarregando(false);
            });
    }

    return (
        <LayoutApp
            titulo="Alterar senha"
            descricao="Atualize a senha de acesso da sua conta."
            usuario={usuario}
        >
            {!usuario ? (
                <Carregando texto="Verificando sessão..." />
            ) : (
                <div className="painel painel-estreito alt-card">
                    <form className="alt-form" onSubmit={handleSubmit} noValidate>
                        <div className="form-grupo">
                            <label htmlFor="senhaAtual">Senha atual</label>
                            <CampoSenha
                                id="senhaAtual"
                                placeholder="Digite sua senha atual"
                                autoComplete="current-password"
                                valor={senhaAtual}
                                desabilitado={carregando}
                                onChange={setSenhaAtual}
                            />
                            {erroSenhaAtual && <p className="alt-erro-campo">{erroSenhaAtual}</p>}
                        </div>

                        <div className="form-grupo">
                            <label htmlFor="novaSenha">Nova senha</label>
                            <CampoSenha
                                id="novaSenha"
                                placeholder="Digite a nova senha"
                                autoComplete="new-password"
                                valor={novaSenha}
                                desabilitado={carregando}
                                onChange={setNovaSenha}
                            />
                            <p className="forca-senha" style={{ color: corForcaSenha(novaSenha) }}>
                                Força da senha: {novaSenha ? forcaSenha(novaSenha) : "---"}
                            </p>
                        </div>

                        <div className="form-grupo">
                            <label htmlFor="confirmarSenha">Confirmar nova senha</label>
                            <CampoSenha
                                id="confirmarSenha"
                                placeholder="Confirme a nova senha"
                                autoComplete="new-password"
                                valor={confirmarSenha}
                                desabilitado={carregando}
                                onChange={setConfirmarSenha}
                            />
                        </div>

                        {erro && <p className="form-erro" role="alert">{erro}</p>}
                        {sucesso && <p className="alt-sucesso" role="status">{sucesso}</p>}

                        <button type="submit" className="btn btn-primario alt-botao" disabled={carregando}>
                            {carregando ? "Salvando..." : "Alterar senha"}
                        </button>
                    </form>
                </div>
            )}
        </LayoutApp>
    );
}

export default AlterarSenha;
