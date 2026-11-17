import { useEffect, useId } from "react";
import { FaXmark } from "react-icons/fa6";

function Modal({ titulo, onFechar, children }) {
    const idTitulo = useId();

    useEffect(() => {
        function aoPressionarTecla(evento) {
            if (evento.key === "Escape") onFechar();
        }

        document.addEventListener("keydown", aoPressionarTecla);
        return () => document.removeEventListener("keydown", aoPressionarTecla);
    }, [onFechar]);

    function aoClicarNoFundo(evento) {
        if (evento.target === evento.currentTarget) onFechar();
    }

    return (
        <div className="modal-fundo" onMouseDown={aoClicarNoFundo}>
            <div className="modal" role="dialog" aria-modal="true" aria-labelledby={idTitulo}>
                <div className="modal-topo">
                    <h2 id={idTitulo}>{titulo}</h2>
                    <button
                        type="button"
                        className="btn-icone"
                        onClick={onFechar}
                        aria-label="Fechar"
                    >
                        <FaXmark />
                    </button>
                </div>
                {children}
            </div>
        </div>
    );
}

export default Modal;
