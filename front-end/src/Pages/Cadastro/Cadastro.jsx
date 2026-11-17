import { useEffect, useRef, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import usuarioService from "../../services/usuarioService";
import { forcaSenha, corForcaSenha } from "../../utils/validarSenha";
import { validarEmail } from "../../utils/validarEmail";
import AuthLayout from "../Componentes/AuthLayout";
import CampoSenha from "../Componentes/CampoSenha";

function Cadastro() {
    const navigate = useNavigate();
    const temporizador = useRef(null);

    const [nome, setNome] = useState("");
    const [email, setEmail] = useState("");
    const [senha, setSenha] = useState("");
    const [confirmarSenha, setConfirmarSenha] = useState("");

    const [erro, setErro] = useState("");
    const [sucesso, setSucesso] = useState("");
    const [carregando, setCarregando] = useState(false);

    useEffect(() => () => clearTimeout(temporizador.current), []);

    async function handleSubmit(e) {
        e.preventDefault();

        setErro("");
        setSucesso("");

        if (!nome.trim() || !email || !senha || !confirmarSenha) {
            setErro("Preencha todos os campos.");
            return;
        }

        if (!validarEmail(email)) {
            setErro("E-mail inválido.");
            return;
        }

        if (senha.length < 6) {
            setErro("A senha deve possuir pelo menos 6 caracteres.");
            return;
        }

        if (senha !== confirmarSenha) {
            setErro("As senhas não coincidem.");
            return;
        }

        setCarregando(true);

        try {
            await usuarioService.cadastrar({
                nome: nome.trim(),
                email,
                senhaCriptografada: senha
            });

            setSucesso("Cadastro realizado com sucesso!");

            setNome("");
            setEmail("");
            setSenha("");
            setConfirmarSenha("");

            temporizador.current = setTimeout(() => {
                navigate("/login");
            }, 1500);
        } catch {
            setErro("Erro ao cadastrar. E-mail já cadastrado ou dados inválidos.");
        } finally {
            setCarregando(false);
        }
    }

    return (
        <AuthLayout titulo="Novo cadastro" subtitulo="Crie sua conta para organizar suas finanças" largo>
            <form className="auth-form" onSubmit={handleSubmit} noValidate>
                <div className="auth-grupo">
                    <label htmlFor="cadastro-nome">Nome</label>
                    <input
                        id="cadastro-nome"
                        className="campo"
                        type="text"
                        placeholder="Digite seu nome"
                        autoComplete="name"
                        value={nome}
                        disabled={carregando}
                        onChange={(e) => setNome(e.target.value)}
                    />
                </div>

                <div className="auth-grupo">
                    <label htmlFor="cadastro-email">E-mail</label>
                    <input
                        id="cadastro-email"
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
                    <label htmlFor="cadastro-senha">Senha</label>
                    <CampoSenha
                        id="cadastro-senha"
                        placeholder="Digite sua senha"
                        autoComplete="new-password"
                        valor={senha}
                        desabilitado={carregando}
                        onChange={setSenha}
                    />
                    <p className="forca-senha" style={{ color: corForcaSenha(senha) }}>
                        Força da senha: {senha ? forcaSenha(senha) : "---"}
                    </p>
                </div>

                <div className="auth-grupo">
                    <label htmlFor="cadastro-confirmar">Confirmar senha</label>
                    <CampoSenha
                        id="cadastro-confirmar"
                        placeholder="Confirme sua senha"
                        autoComplete="new-password"
                        valor={confirmarSenha}
                        desabilitado={carregando}
                        onChange={setConfirmarSenha}
                    />
                </div>

                {erro && <p className="auth-alerta auth-alerta-erro" role="alert">{erro}</p>}
                {sucesso && <p className="auth-alerta auth-alerta-sucesso" role="status">{sucesso}</p>}

                <button type="submit" className="btn btn-primario auth-botao" disabled={carregando}>
                    {carregando ? "Cadastrando..." : "Cadastrar"}
                </button>
            </form>

            <p className="auth-rodape">
                Já possui uma conta?{" "}
                <Link to="/login" className="auth-link">Fazer login</Link>
            </p>
        </AuthLayout>
    );
}

export default Cadastro;
