import { formatarMoeda } from "./formatadores";

export function descreverEvento(evento, meuId) {
    const autor = evento.autor?.nome || "Alguém";
    const carteira = `"${evento.carteiraNome}"`;
    const doMeuUsuario = evento.autor?.id === meuId;
    const afetadoSouEu = evento.afetado?.id === meuId;

    switch (evento.tipo) {
        case "TRANSACAO_CRIADA": {
            if (doMeuUsuario) return null;
            const tipo = evento.transacao?.tipo === "RECEITA" ? "uma receita" : "uma despesa";
            return `${autor} lançou ${tipo} de ${formatarMoeda(evento.transacao?.valor)} em ${carteira}.`;
        }
        case "TRANSACAO_ATUALIZADA":
            return doMeuUsuario ? null : `${autor} editou um lançamento em ${carteira}.`;
        case "TRANSACAO_EXCLUIDA":
            return doMeuUsuario ? null : `${autor} excluiu um lançamento de ${carteira}.`;
        case "CARTEIRA_ATUALIZADA":
            return doMeuUsuario ? null : `${autor} atualizou a carteira ${carteira}.`;
        case "CARTEIRA_REMOVIDA":
            return doMeuUsuario ? null : `${autor} excluiu a carteira ${carteira}.`;
        case "MEMBRO_ADICIONADO":
            if (afetadoSouEu) return `${autor} adicionou você à carteira ${carteira}.`;
            return doMeuUsuario ? null : `${evento.afetado?.nome} entrou na carteira ${carteira}.`;
        case "MEMBRO_ALTERADO":
            return afetadoSouEu && !doMeuUsuario ? `Sua permissão na carteira ${carteira} foi alterada.` : null;
        case "MEMBRO_REMOVIDO":
            return afetadoSouEu && !doMeuUsuario ? `Você foi removido da carteira ${carteira}.` : null;
        default:
            return null;
    }
}
