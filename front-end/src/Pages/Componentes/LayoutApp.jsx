import Sidebar from "./SideBar";
import "./Tema.css";

function LayoutApp({ titulo, descricao, usuario, onLogout, children }) {
    return (
        <div className="app-layout">
            <Sidebar usuario={usuario} onLogout={onLogout} />

            <main className="app-conteudo">
                <header className="app-cabecalho">
                    <h1>{titulo}</h1>
                    {descricao && <p>{descricao}</p>}
                </header>

                {children}
            </main>
        </div>
    );
}

export default LayoutApp;
