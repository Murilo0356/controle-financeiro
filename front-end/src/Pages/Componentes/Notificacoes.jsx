import { FaBell, FaXmark } from "react-icons/fa6";

function Notificacoes({ avisos, aoFechar }) {
    return (
        <div className="avisos" role="status" aria-live="polite">
            {avisos.map((aviso) => (
                <div key={aviso.id} className="aviso">
                    <FaBell className="aviso-icone" />
                    <span className="aviso-texto">{aviso.mensagem}</span>
                    <button
                        type="button"
                        className="btn-icone"
                        onClick={() => aoFechar(aviso.id)}
                        aria-label="Fechar aviso"
                    >
                        <FaXmark />
                    </button>
                </div>
            ))}
        </div>
    );
}

export default Notificacoes;
