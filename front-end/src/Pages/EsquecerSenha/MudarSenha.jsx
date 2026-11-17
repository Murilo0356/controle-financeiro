import { useEffect, useRef, useState } from "react";
import { useSearchParams, useNavigate, Link } from "react-router-dom";
import { redefinirSenha } from "../../services/authService";
import AuthLayout from "../Componentes/AuthLayout";
import CampoSenha from "../Componentes/CampoSenha";

function MudarSenha() {
    const [searchParams] = useSearchParams();
    const token = searchParams.get("token");
    const navigate = useNavigate();
    const temporizador = useRef(null);

    const [novaSenha, setNovaSenha] = useState("");
    const [confirmarSenha, setConfirmarSenha] = useState("");

    const [erro, setErro] = useState("");
    const [sucesso, setSucesso] = useState(false);
    const [carregando, setCarregando] = useState(false);

    useEffect(() => () => clearTimeout(temporizador.current), []);

    function handleSubmit(e) {
        e.preventDefault();
        setErro("");

        if (!token) {
            setErro("Token de redefinição ausente ou inválido.");
            return;
        }

        if (!novaSenha) {
            setErro("Preencha a nova senha.");
            return;
        }

        if (novaSenha.length < 6) {
            setErro("A senha deve ter pelo menos 6 caracteres.");
            return;
        }

        if (novaSenha !== confirmarSenha) {
            setErro("As senhas não coincidem.");
            return;
        }

        setCarregando(true);

        redefinirSenha(token, novaSenha)
            .then(() => {
                setSucesso(true);
                temporizador.current = setTimeout(() => {
                    navigate("/login");
                }, 3000);
            })
            .catch((err) => {
                setErro(
                    err.response?.data?.mensagem ||
                    "Falha ao redefinir a senha. O token pode ter expirado."
                );
            })
            .finally(() => {
                setCarregando(false);
            });
    }

    return (
        <AuthLayout titulo="Redefinir senha" subtitulo="Digite e confirme a sua nova senha">
            {sucesso ? (
                <>
                    <p className="auth-alerta auth-alerta-info" role="status">
                        Senha alterada com sucesso! Você será redirecionado para a tela de login...
                    </p>

                    <p className="auth-rodape">
                        <Link to="/login" className="auth-link">Ir para o login agora</Link>
                    </p>
                </>
            ) : (
                <form className="auth-form" onSubmit={handleSubmit} noValidate>
                    <div className="auth-grupo">
                        <label htmlFor="mudar-nova">Nova senha</label>
                        <CampoSenha
                            id="mudar-nova"
                            placeholder="Digite sua nova senha"
                            autoComplete="new-password"
                            valor={novaSenha}
                            desabilitado={carregando}
                            onChange={setNovaSenha}
                        />
                    </div>

                    <div className="auth-grupo">
                        <label htmlFor="mudar-confirmar">Confirmar nova senha</label>
                        <CampoSenha
                            id="mudar-confirmar"
                            placeholder="Confirme a nova senha"
                            autoComplete="new-password"
                            valor={confirmarSenha}
                            desabilitado={carregando}
                            onChange={setConfirmarSenha}
                        />
                    </div>

                    {erro && <p className="auth-alerta auth-alerta-erro" role="alert">{erro}</p>}

                    <button type="submit" className="btn btn-primario auth-botao" disabled={carregando}>
                        {carregando ? "Salvando..." : "Redefinir senha"}
                    </button>

                    <p className="auth-rodape">
                        Lembrou sua senha?{" "}
                        <Link to="/login" className="auth-link">Fazer login</Link>
                    </p>
                </form>
            )}
        </AuthLayout>
    );
}

export default MudarSenha;
