import { FaChartColumn } from "react-icons/fa6";
import "./Tema.css";
import "./Auth.css";

function AuthLayout({ titulo, subtitulo, largo = false, children }) {
    return (
        <div className="auth-pagina">
            <div className={`auth-card ${largo ? "auth-card-largo" : ""}`}>
                <div className="auth-marca">
                    <FaChartColumn />
                    <span>FinDesk</span>
                </div>

                <h1>{titulo}</h1>
                {subtitulo && <h2>{subtitulo}</h2>}

                {children}
            </div>
        </div>
    );
}

export default AuthLayout;
