import usuarioService from "./UsuarioService";
import transacaoService from "./transacaoService";
import carteiraService from "./carteiraService";
import authService from "./authService";
import { converterParaData } from "../utils/formatadores";

const MESES_NO_GRAFICO = 6;

export function buscarUsuarioLogado() {
    const usuario = localStorage.getItem("usuarioLogado");
    return usuario ? JSON.parse(usuario) : null;
}

export function fazerLogout() {
    authService.fazerLogout();
}

function ehReceita(transacao) {
    return String(transacao.tipo).toUpperCase() === "RECEITA";
}

function somar(transacoes) {
    return transacoes.reduce((total, t) => total + Number(t.valor), 0);
}

function rotuloDoMes(data) {
    const mes = data.toLocaleDateString("pt-BR", { month: "short" }).replace(".", "");
    const ano = String(data.getFullYear()).slice(-2);
    return `${mes}/${ano}`;
}

export async function buscarDadosDashboard() {
    const usuarioLocal = buscarUsuarioLogado();

    if (!usuarioLocal || !usuarioLocal.id) {
        throw new Error("Usuário não autenticado.");
    }

    const [usuarioData, todasTransacoes, carteiras] = await Promise.all([
        usuarioService.buscarPorId(usuarioLocal.id),
        transacaoService.listarTodos(),
        carteiraService.listarTodos().catch(() => null)
    ]);

    const transacoes = (todasTransacoes || []).map((t) => ({
        ...t,
        dataLocal: converterParaData(t.data)
    }));

    const hoje = new Date();
    const doMesAtual = transacoes.filter(
        (t) =>
            t.dataLocal.getFullYear() === hoje.getFullYear() &&
            t.dataLocal.getMonth() === hoje.getMonth()
    );

    const totalReceitas = somar(doMesAtual.filter(ehReceita));
    const totalDespesas = somar(doMesAtual.filter((t) => !ehReceita(t)));

    const saldoAtual = carteiras
        ? carteiras.reduce((total, c) => total + Number(c.saldo || 0), 0)
        : somar(transacoes.filter(ehReceita)) - somar(transacoes.filter((t) => !ehReceita(t)));

    const lancamentosRecentes = [...transacoes]
        .sort((a, b) => b.dataLocal - a.dataLocal || b.id - a.id)
        .slice(0, 5);

    const graficoMap = new Map();

    transacoes.forEach((t) => {
        const chave = t.dataLocal.getFullYear() * 12 + t.dataLocal.getMonth();

        if (!graficoMap.has(chave)) {
            graficoMap.set(chave, {
                chave,
                mes: rotuloDoMes(t.dataLocal),
                receitas: 0,
                despesas: 0
            });
        }

        const mes = graficoMap.get(chave);

        if (ehReceita(t)) {
            mes.receitas += Number(t.valor);
        } else {
            mes.despesas += Number(t.valor);
        }
    });

    const grafico = [...graficoMap.values()]
        .sort((a, b) => a.chave - b.chave)
        .slice(-MESES_NO_GRAFICO);

    return {
        usuario: usuarioData || usuarioLocal,
        resumo: {
            saldoAtual,
            totalReceitas,
            totalDespesas
        },
        grafico,
        lancamentos: lancamentosRecentes
    };
}
