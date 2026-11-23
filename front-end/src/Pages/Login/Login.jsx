import { useEffect, useRef, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import authService from "../../services/authService";
import { validarEmail } from "../../utils/ValidarEmail";
import AuthLayout from "../Componentes/AuthLayout";
import CampoSenha from "../Componentes/CampoSenha";

function Login() {
    const navigate = useNavigate();
    const temporizador = useRef(null);

    const [email, setEmail] = useState("");
    const [senha, setSenha] = useState("");

    const [erro, setErro] = useState("");
    const [sucesso, setSucesso] = useState("");
    const [carregando, setCarregando] = useState(false);

    useEffect(() => () => clearTimeout(temporizador.current), []);

    async function handleSubmit(e) {
        e.preventDefault();

        setErro("");
        setSucesso("");

        if (!email || !senha) {
            setErro("Preencha todos os campos.");
            return;
        }

        if (!validarEmail(email)) {
            setErro("E-mail inválido.");
            return;
        }

        setCarregando(true);

        try {
            const usuario = await authService.login(email, senha);

            if (usuario) {
                setSucesso("Login realizado com sucesso!");

                temporizador.current = setTimeout(() => {
                    navigate("/dashboard");
                }, 1000);
            } else {
                setErro("E-mail ou senha inválidos.");
            }
        } catch (err) {
            setErro(err.message || "E-mail ou senha inválidos.");
        } finally {
            setCarregando(false);
        }
    }

    return (
        <AuthLayout titulo="Login" subtitulo="Acesse sua conta para continuar">
            <form className="auth-form" onSubmit={handleSubmit} noValidate>
                <div className="auth-grupo">
                    <label htmlFor="login-email">E-mail</label>
                    <input
                        id="login-email"
                        className="campo"
                        type="email"
                        placeholder="Digite seu e-mail"
                        autoComplete="email"
                        value={email}
                        disabled={carregando}
                        onChange={(e) => setEmail(e.target.value)}
                    />
                </div>

                <div className="auth-grupo">
                    <label htmlFor="login-senha">Senha</label>
                    <CampoSenha
                        id="login-senha"
                        placeholder="Digite sua senha"
                        autoComplete="current-password"
                        valor={senha}
                        desabilitado={carregando}
                        onChange={setSenha}
                    />
                </div>

                <Link to="/recuperar-senha" className="auth-link auth-link-direita">
                    Esqueci minha senha
                </Link>

                {erro && <p className="auth-alerta auth-alerta-erro" role="alert">{erro}</p>}
                {sucesso && <p className="auth-alerta auth-alerta-sucesso" role="status">{sucesso}</p>}

                <button type="submit" className="btn btn-primario auth-botao" disabled={carregando}>
                    {carregando ? "Entrando..." : "Entrar"}
                </button>
            </form>

            <p className="auth-rodape">
                Não possui uma conta?{" "}
                <Link to="/cadastro" className="auth-link">Cadastre-se</Link>
            </p>
        </AuthLayout>
    );
}

export default Login;
