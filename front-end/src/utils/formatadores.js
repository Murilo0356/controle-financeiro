const moeda = new Intl.NumberFormat("pt-BR", {
    style: "currency",
    currency: "BRL"
});

const padraoDataISO = /^(\d{4})-(\d{2})-(\d{2})/;

export function formatarMoeda(valor) {
    return moeda.format(Number(valor) || 0);
}

export function converterParaData(valor) {
    if (valor instanceof Date) return valor;

    if (typeof valor === "string") {
        const partes = valor.match(padraoDataISO);
        if (partes) {
            return new Date(Number(partes[1]), Number(partes[2]) - 1, Number(partes[3]));
        }
    }

    return new Date(valor);
}

export function formatarData(valor, { comAno = false } = {}) {
    const data = converterParaData(valor);

    if (Number.isNaN(data.getTime())) return "--/--";

    return data.toLocaleDateString("pt-BR", {
        day: "2-digit",
        month: "2-digit",
        ...(comAno ? { year: "numeric" } : {})
    });
}

export function dataLocalISO(data = new Date()) {
    const ano = data.getFullYear();
    const mes = String(data.getMonth() + 1).padStart(2, "0");
    const dia = String(data.getDate()).padStart(2, "0");
    return `${ano}-${mes}-${dia}`;
}

export function extrairLista(resposta) {
    if (Array.isArray(resposta)) return resposta;
    if (resposta && Array.isArray(resposta.data)) return resposta.data;
    return [];
}

export function formatarPercentual(valor) {
    return `${Number(valor || 0).toLocaleString("pt-BR", {
        minimumFractionDigits: 1,
        maximumFractionDigits: 1
    })}%`;
}
