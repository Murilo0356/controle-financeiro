import { useState } from "react";
import { Link } from "react-router-dom";
import { validarEmail } from "../../utils/ValidarEmail";
import { solicitarRecuperacaoSenha } from "../../services/authService";
import AuthLayout from "../Componentes/AuthLayout";

function RecuperarSenha() {
    const [email, setEmail] = useState("");

    const [erro, setErro] = useState("");
    const [enviado, setEnviado] = useState(false);
    const [carregando, setCarregando] = useState(false);

    function handleSubmit(e) {
        e.preventDefault();

        setErro("");

        if (!email) {
            setErro("Preencha o e-mail.");
            return;
        }

        if (!validarEmail(email)) {
            setErro("E-mail inválido.");
            return;
        }

        setCarregando(true);

        solicitarRecuperacaoSenha(email)
            .then(() => {
                setEnviado(true);
            })
            .catch(() => {
                setErro("Não foi possível enviar o link agora. Tente novamente em instantes.");
            })
            .finally(() => {
                setCarregando(false);
            });
    }

    return (
        <AuthLayout
            titulo="Recuperar senha"
            subtitulo="Informe seu e-mail para receber o link de redefinição"
        >
            {enviado ? (
                <>
                    <p className="auth-alerta auth-alerta-info" role="status">
                        Se este e-mail estiver cadastrado em nosso sistema, você receberá em
                        instantes um link com instruções para redefinir sua senha.
                    </p>

                    <p className="auth-rodape">
                        <Link to="/login" className="auth-link">Voltar para o login</Link>
                    </p>
                </>
            ) : (
                <form className="auth-form" onSubmit={handleSubmit} noValidate>
                    <div className="auth-grupo">
                        <label htmlFor="recuperar-email">E-mail</label>
                        <input
                            id="recuperar-email"
                            className="campo"
                            type="email"
                            placeholder="Digite seu e-mail cadastrado"
                            autoComplete="email"
                            value={email}
                            disabled={carregando}
                            onChange={(e) => setEmail(e.target.value)}
                        />
                    </div>

                    {erro && <p className="auth-alerta auth-alerta-erro" role="alert">{erro}</p>}

                    <button type="submit" className="btn btn-primario auth-botao" disabled={carregando}>
                        {carregando ? "Enviando..." : "Enviar link de recuperação"}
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

export default RecuperarSenha;
