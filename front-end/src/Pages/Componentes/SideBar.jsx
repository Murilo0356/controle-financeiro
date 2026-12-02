import { useEffect, useState } from "react";
import { NavLink, useLocation, useNavigate } from "react-router-dom";
import {
    FaChartColumn,
    FaHouse,
    FaMoneyBillTransfer,
    FaTags,
    FaWallet,
    FaChartPie,
    FaUser,
    FaRightFromBracket,
    FaBars,
    FaXmark
} from "react-icons/fa6";

import { buscarUsuarioLogado, fazerLogout } from "../../services/dashboardService";
import "./SideBar.css";

const itensMenu = [
    { caminho: "/dashboard", rotulo: "Dashboard", Icone: FaHouse },
    { caminho: "/lancamento", rotulo: "Transações", Icone: FaMoneyBillTransfer },
    { caminho: "/categoria", rotulo: "Categorias", Icone: FaTags },
    { caminho: "/carteira", rotulo: "Carteira", Icone: FaWallet },
    { caminho: "/relatorios", rotulo: "Relatórios", Icone: FaChartPie },
    { caminho: "/perfil", rotulo: "Meu Perfil", Icone: FaUser }
];

function iniciaisDoNome(nome) {
    if (!nome) return "U";

    return nome
        .trim()
        .split(/\s+/)
        .slice(0, 2)
        .map((parte) => parte[0])
        .join("")
        .toUpperCase();
}

function Sidebar({ menuAberto, setMenuAberto, usuario, onLogout }) {
    const navigate = useNavigate();
    const { pathname } = useLocation();

    const [abertoInterno, setAbertoInterno] = useState(false);
    const [usuarioSalvo] = useState(() => (usuario ? null : buscarUsuarioLogado()));

    const aberto = menuAberto ?? abertoInterno;
    const definirAberto = setMenuAberto ?? setAbertoInterno;
    const usuarioAtual = usuario || usuarioSalvo;

    useEffect(() => {
        definirAberto(false);
    }, [pathname]);

    useEffect(() => {
        if (!aberto) return undefined;

        function aoPressionarTecla(evento) {
            if (evento.key === "Escape") definirAberto(false);
        }

        const overflowAnterior = document.body.style.overflow;
        document.body.style.overflow = "hidden";
        document.addEventListener("keydown", aoPressionarTecla);

        return () => {
            document.body.style.overflow = overflowAnterior;
            document.removeEventListener("keydown", aoPressionarTecla);
        };
    }, [aberto]);

    function sair() {
        if (onLogout) {
            onLogout();
            return;
        }

        fazerLogout();
        navigate("/login", { replace: true });
    }

    return (
        <>
            <div className="sb-topbar-mobile">
                <div className="sb-logo-mobile">
                    <FaChartColumn />
                    <span>FinDesk</span>
                </div>
                <button
                    type="button"
                    className="sb-hamburguer"
                    onClick={() => definirAberto(!aberto)}
                    aria-label={aberto ? "Fechar menu" : "Abrir menu"}
                    aria-expanded={aberto}
                >
                    {aberto ? <FaXmark /> : <FaBars />}
                </button>
            </div>

            <aside className={`sb-sidebar ${aberto ? "sb-aberto" : ""}`}>
                <div className="sb-logo">
                    <FaChartColumn />
                    <span>FinDesk</span>
                </div>

                <nav className="sb-nav" aria-label="Navegação principal">
                    {itensMenu.map(({ caminho, rotulo, Icone }) => (
                        <NavLink
                            key={caminho}
                            to={caminho}
                            className={({ isActive }) =>
                                `sb-nav-item ${isActive ? "sb-nav-item-ativo" : ""}`
                            }
                        >
                            <Icone />
                            <span>{rotulo}</span>
                        </NavLink>
                    ))}
                </nav>

                <div className="sb-rodape">
                    {usuarioAtual && (
                        <div className="sb-usuario">
                            <div className="sb-avatar">{iniciaisDoNome(usuarioAtual.nome)}</div>
                            <div className="sb-usuario-info">
                                <span className="sb-usuario-nome">{usuarioAtual.nome}</span>
                                <span className="sb-usuario-email">{usuarioAtual.email}</span>
                            </div>
                        </div>
                    )}

                    <button type="button" className="sb-botao-sair" onClick={sair}>
                        <FaRightFromBracket />
                        <span>Sair</span>
                    </button>
                </div>
            </aside>

            {aberto && <div className="sb-overlay" onClick={() => definirAberto(false)} />}
        </>
    );
}

export default Sidebar;
