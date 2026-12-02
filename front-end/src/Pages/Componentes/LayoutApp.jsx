import Sidebar from "./SideBar";
import { useStatusTempoReal } from "../../contexts/TempoRealContext";
import "./Tema.css";

function LayoutApp({ titulo, descricao, usuario, onLogout, children }) {
    const aoVivo = useStatusTempoReal();

    return (
        <div className="app-layout">
            <Sidebar usuario={usuario} onLogout={onLogout} />

            <main className="app-conteudo">
                <header className="app-cabecalho">
                    <div>
                        <h1>{titulo}</h1>
                        {descricao && <p>{descricao}</p>}
                    </div>

                    <span
                        className={`ao-vivo ${aoVivo ? "ao-vivo-ligado" : ""}`}
                        title={aoVivo ? "Atualizações em tempo real ativas" : "Tentando reconectar"}
                    >
                        <span className="ao-vivo-ponto" />
                        {aoVivo ? "Ao vivo" : "Reconectando"}
                    </span>
                </header>

                {children}
            </main>
        </div>
    );
}

export default LayoutApp;
