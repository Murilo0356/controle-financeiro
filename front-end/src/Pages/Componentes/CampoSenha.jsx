import { useState } from "react";
import { FaEye, FaEyeSlash } from "react-icons/fa6";

function CampoSenha({ id, valor, onChange, placeholder, desabilitado, autoComplete }) {
    const [visivel, setVisivel] = useState(false);

    return (
        <div className="campo-senha">
            <input
                id={id}
                className="campo"
                type={visivel ? "text" : "password"}
                placeholder={placeholder}
                value={valor}
                disabled={desabilitado}
                autoComplete={autoComplete}
                onChange={(e) => onChange(e.target.value)}
            />
            <button
                type="button"
                className="campo-senha-botao"
                onClick={() => setVisivel((atual) => !atual)}
                aria-label={visivel ? "Ocultar senha" : "Mostrar senha"}
                aria-pressed={visivel}
            >
                {visivel ? <FaEyeSlash /> : <FaEye />}
            </button>
        </div>
    );
}

export default CampoSenha;
