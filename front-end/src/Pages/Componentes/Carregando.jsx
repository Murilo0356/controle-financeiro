function Carregando({ texto = "Carregando..." }) {
    return (
        <div className="carregando" role="status" aria-live="polite">
            <div className="spinner" />
            <p>{texto}</p>
        </div>
    );
}

export default Carregando;
