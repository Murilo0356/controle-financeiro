import { FaArrowTrendUp, FaArrowTrendDown, FaTrash } from "react-icons/fa6";
import { formatarMoeda, formatarData } from "../../utils/formatadores";

function ItemLancamento({ lancamento, comAno = false, onExcluir }) {
    const tipo = String(lancamento.tipo || lancamento.type || "").toUpperCase();
    const ehReceita = tipo === "RECEITA";
    const descricao = lancamento.descricao || lancamento.description || "Sem descrição";
    const valor = lancamento.valor ?? lancamento.amount ?? 0;
    const data = lancamento.data || lancamento.date;

    return (
        <li className="lancamento-item">
            <div className={`lancamento-icone ${ehReceita ? "lancamento-icone-receita" : "lancamento-icone-despesa"}`}>
                {ehReceita ? <FaArrowTrendUp /> : <FaArrowTrendDown />}
            </div>

            <div className="lancamento-info">
                <span className="lancamento-descricao">{descricao}</span>
                <span className="lancamento-data">{formatarData(data, { comAno })}</span>
            </div>

            <span className={`lancamento-valor ${ehReceita ? "lancamento-valor-receita" : "lancamento-valor-despesa"}`}>
                {ehReceita ? "+" : "-"} {formatarMoeda(valor)}
            </span>

            {onExcluir && (
                <button
                    type="button"
                    className="btn-icone btn-icone-perigo"
                    onClick={() => onExcluir(lancamento.id)}
                    title="Excluir lançamento"
                    aria-label="Excluir lançamento"
                >
                    <FaTrash />
                </button>
            )}
        </li>
    );
}

export default ItemLancamento;
