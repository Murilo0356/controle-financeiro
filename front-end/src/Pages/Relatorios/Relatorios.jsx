
import { useCallback, useEffect, useMemo, useState } from "react";
import {
    ResponsiveContainer,
    BarChart,
    Bar,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip,
    Legend
} from "recharts";
import { FaFileCsv, FaPrint, FaWandMagicSparkles } from "react-icons/fa6";

import LayoutApp from "../Componentes/LayoutApp";
import Carregando from "../Componentes/Carregando";
import {
    formatarMoeda,
    formatarPercentual,
    dataLocalISO
} from "../../utils/formatadores";
import { extrairMensagem } from "../../utils/erros";
import { useAtualizarAoVivo } from "../../contexts/TempoRealContext";
import relatorioService from "../../services/relatorioService";
import carteiraService from "../../services/carteiraService";
import "./Relatorios.css";

const MESES = [
    "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
];

const ANOS_DISPONIVEIS = 5;
const ANO_ATUAL = new Date().getFullYear();

const formatadorCompacto = new Intl.NumberFormat("pt-BR", {
    notation: "compact",
    maximumFractionDigits: 1
});

function ListaCategorias({ itens, vazio }) {
    if (itens.length === 0) {
        return <p className="estado-vazio">{vazio}</p>;
    }

    return (
        <ul className="rel-categorias">
            {itens.map((item) => (
                <li
                    key={item.categoriaId ?? "sem-categoria"}
                    className="rel-categoria"
                >
                    <div className="rel-categoria-topo">
                        <span className="rel-categoria-nome">
                            <span
                                className="rel-categoria-cor"
                                style={{ backgroundColor: item.cor }}
                            />
                            {item.nome}
                        </span>

                        <span className="rel-categoria-valor">
                            {formatarMoeda(item.total)} ·{" "}
                            {formatarPercentual(item.percentual)}
                        </span>
                    </div>

                    <div className="rel-barra" role="presentation">
                        <div
                            className="rel-barra-preenchimento"
                            style={{
                                width: `${item.percentual}%`,
                                backgroundColor: item.cor
                            }}
                        />
                    </div>
                </li>
            ))}
        </ul>
    );
}

function AnaliseIA({ insights, carregando, aoGerar, desabilitado }) {
    return (
        <section className="painel ia-painel">
            <div className="ia-topo">
                <h2 className="painel-titulo">
                    <FaWandMagicSparkles className="ia-icone" />
                    Análise com IA
                </h2>

                <button
                    type="button"
                    className="btn btn-secundario nao-imprimir"
                    onClick={aoGerar}
                    disabled={carregando || desabilitado}
                >
                    {carregando
                        ? "Analisando..."
                        : insights
                            ? "Gerar novamente"
                            : "Gerar análise"}
                </button>
            </div>

            {carregando ? (
                <Carregando texto="Analisando seus números..." />
            ) : insights ? (
                <div className="ia-conteudo">
                    <p className="ia-resumo">{insights.resumo}</p>

                    {insights.destaques.length > 0 && (
                        <>
                            <h3 className="ia-subtitulo">Destaques</h3>

                            <ul className="ia-lista">
                                {insights.destaques.map((item) => (
                                    <li key={item}>{item}</li>
                                ))}
                            </ul>
                        </>
                    )}

                    {insights.sugestoes.length > 0 && (
                        <>
                            <h3 className="ia-subtitulo">
                                Sugestões para o próximo mês
                            </h3>

                            <ul className="ia-lista">
                                {insights.sugestoes.map((item) => (
                                    <li key={item}>{item}</li>
                                ))}
                            </ul>
                        </>
                    )}

                    <p className="ia-aviso">
                        Gerado por IA ({insights.modelo}) a partir dos
                        totais do período. Pode conter imprecisões e não
                        substitui orientação financeira profissional.
                    </p>
                </div>
            ) : (
                <p className="estado-vazio nao-imprimir">
                    Peça à IA um resumo em linguagem natural do mês,
                    com destaques e sugestões. Apenas totais e nomes de
                    categorias são enviados, nunca as descrições dos
                    seus lançamentos.
                </p>
            )}
        </section>
    );
}

function Relatorios() {
    const hoje = new Date();

    const [ano, setAno] = useState(hoje.getFullYear());
    const [mes, setMes] = useState(hoje.getMonth() + 1);
    const [carteiraId, setCarteiraId] = useState("");
    const [carteiras, setCarteiras] = useState([]);
    const [resumo, setResumo] = useState(null);
    const [carregando, setCarregando] = useState(true);
    const [exportando, setExportando] = useState(false);
    const [erro, setErro] = useState("");
    const [insights, setInsights] = useState(null);
    const [gerandoInsights, setGerandoInsights] = useState(false);
    const [erroInsights, setErroInsights] = useState("");

    const anos = useMemo(
        () =>
            Array.from(
                { length: ANOS_DISPONIVEIS },
                (_, i) => ANO_ATUAL - i
            ),
        []
    );

    const carregar = useCallback(async (silencioso = false) => {
        if (!silencioso) setCarregando(true);

        setErro("");

        try {
            const dados = await relatorioService.resumoMensal({
                ano,
                mes,
                carteiraId: carteiraId || undefined
            });

            setResumo(dados);
        } catch (e) {
            setErro(
                extrairMensagem(
                    e,
                    "Não foi possível gerar o relatório."
                )
            );
        } finally {
            if (!silencioso) setCarregando(false);
        }
    }, [ano, mes, carteiraId]);

    useEffect(() => {
        carteiraService.listarTodos()
            .then(setCarteiras)
            .catch(() => setCarteiras([]));
    }, []);

    useEffect(() => {
        carregar();
    }, [carregar]);

    useAtualizarAoVivo(() => carregar(true));

    useEffect(() => {
        setInsights(null);
        setErroInsights("");
    }, [ano, mes, carteiraId]);

    async function gerarInsights() {
        setGerandoInsights(true);
        setErroInsights("");

        try {
            setInsights(
                await relatorioService.gerarInsights({
                    ano,
                    mes,
                    carteiraId
                })
            );
        } catch (e) {
            setErroInsights(
                extrairMensagem(
                    e,
                    "Não foi possível gerar a análise agora."
                )
            );
        } finally {
            setGerandoInsights(false);
        }
    }

    async function exportarCsv() {
        if (!resumo) return;

        setExportando(true);
        setErro("");

        try {
            await relatorioService.baixarExtratoCsv({
                inicio: resumo.inicio,
                fim: resumo.fim,
                carteiraId: carteiraId || undefined
            });
        } catch (e) {
            setErro(
                extrairMensagem(
                    e,
                    "Não foi possível exportar o extrato."
                )
            );
        } finally {
            setExportando(false);
        }
    }

    const evolucao = useMemo(() => {
        if (!resumo) return [];

        const diasNoMes = new Date(
            resumo.ano,
            resumo.mes,
            0
        ).getDate();

        const porDia = new Map(
            resumo.evolucaoDiaria.map((d) => [
                Number(d.data.slice(8, 10)),
                d
            ])
        );

        return Array.from({ length: diasNoMes }, (_, i) => {
            const dia = i + 1;
            const registro = porDia.get(dia);

            return {
                dia: String(dia),
                receitas: registro ? Number(registro.receitas) : 0,
                despesas: registro ? Number(registro.despesas) : 0
            };
        });
    }, [resumo]);

    const nomeCarteira = carteiraId
        ? carteiras.find((c) => String(c.id) === carteiraId)?.nome
        : "Todas as carteiras";

    const rotuloPeriodo = `${MESES[mes - 1]} de ${ano}`;
    const maiorDespesa = resumo?.despesasPorCategoria[0];
    const variacao = resumo?.variacaoDespesasPercentual;

    return (
        <LayoutApp
            titulo="Relatórios"
            descricao="Acompanhe para onde seu dinheiro foi em cada mês."
        >
            {/* Filtros e ações */}
            <div className="painel barra-acoes nao-imprimir">
                <div className="barra-filtros">
                    <select
                        className="campo"
                        aria-label="Mês"
                        value={mes}
                        onChange={(e) => setMes(Number(e.target.value))}
                    >
                        {MESES.map((nome, indice) => (
                            <option key={nome} value={indice + 1}>
                                {nome}
                            </option>
                        ))}
                    </select>

                    <select
                        className="campo"
                        aria-label="Ano"
                        value={ano}
                        onChange={(e) => setAno(Number(e.target.value))}
                    >
                        {anos.map((valor) => (
                            <option key={valor} value={valor}>
                                {valor}
                            </option>
                        ))}
                    </select>

                    {carteiras.length > 1 && (
                        <select
                            className="campo"
                            aria-label="Carteira"
                            value={carteiraId}
                            onChange={(e) => setCarteiraId(e.target.value)}
                        >
                            <option value="">Todas as carteiras</option>

                            {carteiras.map((c) => (
                                <option key={c.id} value={c.id}>
                                    {c.nome}
                                </option>
                            ))}
                        </select>
                    )}
                </div>

                <div className="rel-acoes">
                    <button
                        type="button"
                        className="btn btn-secundario"
                        onClick={exportarCsv}
                        disabled={!resumo || exportando}
                    >
                        <FaFileCsv />
                        {exportando ? "Exportando..." : "Exportar CSV"}
                    </button>

                    <button
                        type="button"
                        className="btn btn-primario"
                        onClick={() => window.print()}
                        disabled={!resumo}
                    >
                        <FaPrint />
                        Imprimir / PDF
                    </button>
                </div>
            </div>

            {erro && (
                <p className="form-erro" role="alert">
                    {erro}
                </p>
            )}

            {carregando && !resumo ? (
                <Carregando texto="Gerando relatório..." />
            ) : resumo && (
                <>
                    {/* Cabeçalho para impressão */}
                    <div className="rel-cabecalho-impressao">
                        <h2>Relatório mensal · {rotuloPeriodo}</h2>

                        <p>
                            {nomeCarteira} · gerado em{" "}
                            {dataLocalISO().split("-").reverse().join("/")}
                        </p>
                    </div>

                    {/* Resumo financeiro */}
                    <section
                        className="rel-resumo"
                        aria-label="Resumo do período"
                    >
                        <article className="rel-card rel-card-receita">
                            <span className="rel-card-rotulo">
                                Receitas
                            </span>

                            <strong className="rel-card-valor">
                                {formatarMoeda(resumo.totalReceitas)}
                            </strong>
                        </article>

                        <article className="rel-card rel-card-despesa">
                            <span className="rel-card-rotulo">
                                Despesas
                            </span>

                            <strong className="rel-card-valor">
                                {formatarMoeda(resumo.totalDespesas)}
                            </strong>
                        </article>

                        <article className="rel-card rel-card-saldo">
                            <span className="rel-card-rotulo">
                                Saldo do período
                            </span>

                            <strong
                                className={`rel-card-valor ${
                                    Number(resumo.saldoPeriodo) < 0
                                        ? "rel-negativo"
                                        : ""
                                }`}
                            >
                                {formatarMoeda(resumo.saldoPeriodo)}
                            </strong>
                        </article>

                        <article className="rel-card">
                            <span className="rel-card-rotulo">
                                Despesas vs. mês anterior
                            </span>

                            {variacao == null ? (
                                <strong className="rel-card-valor rel-card-neutro">
                                    Sem comparação
                                </strong>
                            ) : (
                                <strong
                                    className={`rel-card-valor ${
                                        Number(variacao) > 0
                                            ? "rel-negativo"
                                            : "rel-positivo"
                                    }`}
                                >
                                    {Number(variacao) > 0 ? "+" : ""}
                                    {formatarPercentual(variacao)}
                                </strong>
                            )}

                            <span className="rel-card-detalhe">
                                Mês anterior:{" "}
                                {formatarMoeda(resumo.despesasMesAnterior)}
                            </span>
                        </article>
                    </section>

                    {resumo.quantidadeTransacoes === 0 ? (
                        <div className="painel">
                            <p className="estado-vazio">
                                Nenhuma transação registrada em {rotuloPeriodo}.
                            </p>
                        </div>
                    ) : (
                        <>
                            {/* Maior despesa */}
                            {maiorDespesa && (
                                <p className="rel-insight">
                                    Sua maior despesa em{" "}
                                    {MESES[mes - 1].toLowerCase()} foi{" "}
                                    <strong>{maiorDespesa.nome}</strong>,
                                    com {formatarMoeda(maiorDespesa.total)}{" "}
                                    ({formatarPercentual(maiorDespesa.percentual)}
                                    {" "}do total gasto).
                                </p>
                            )}

                            {/* Categorias */}
                            <section className="rel-colunas">
                                <div className="painel">
                                    <h2 className="painel-titulo">
                                        Despesas por categoria
                                    </h2>

                                    <ListaCategorias
                                        itens={resumo.despesasPorCategoria}
                                        vazio="Nenhuma despesa no período."
                                    />
                                </div>

                                <div className="painel">
                                    <h2 className="painel-titulo">
                                        Receitas por categoria
                                    </h2>

                                    <ListaCategorias
                                        itens={resumo.receitasPorCategoria}
                                        vazio="Nenhuma receita no período."
                                    />
                                </div>
                            </section>

                            {/* Análise com IA */}
                            <AnaliseIA
                                insights={insights}
                                carregando={gerandoInsights}
                                aoGerar={gerarInsights}
                                desabilitado={!resumo}
                            />

                            {erroInsights && (
                                <p
                                    className="form-erro nao-imprimir"
                                    role="alert"
                                >
                                    {erroInsights}
                                </p>
                            )}

                            {/* Gráfico de movimentação diária */}
                            <section className="painel rel-grafico">
                                <h2 className="painel-titulo">
                                    Movimentação diária
                                </h2>

                                <div className="rel-grafico-container">
                                    <ResponsiveContainer
                                        width="100%"
                                        height="100%"
                                    >
                                        <BarChart
                                            data={evolucao}
                                            margin={{
                                                top: 24,
                                                right: 20,
                                                left: 12,
                                                bottom: 12
                                            }}
                                            barCategoryGap="25%"
                                        >
                                            <CartesianGrid
                                                strokeDasharray="3 3"
                                                stroke="#edf1f7"
                                                vertical={false}
                                            />

                                            <XAxis
                                                dataKey="dia"
                                                stroke="#8b95b3"
                                                tickLine={false}
                                                axisLine={false}
                                                tick={{ fontSize: 12 }}
                                                tickMargin={10}
                                                minTickGap={8}
                                            />

                                            <YAxis
                                                stroke="#8b95b3"
                                                tickLine={false}
                                                axisLine={false}
                                                width={76}
                                                tickMargin={8}
                                                tick={{ fontSize: 12 }}
                                                allowDecimals={false}
                                                domain={[0, "auto"]}
                                                tickFormatter={(v) =>
                                                    `R$ ${formatadorCompacto.format(v)}`
                                                }
                                            />

                                            <Tooltip
                                                formatter={(v) => formatarMoeda(v)}
                                                labelFormatter={(dia) =>
                                                    `Dia ${dia}`
                                                }
                                                cursor={{
                                                    fill: "rgba(37, 99, 235, 0.06)"
                                                }}
                                                contentStyle={{
                                                    borderRadius: 10,
                                                    border: "1px solid #dbe2f4",
                                                    boxShadow:
                                                        "0 6px 18px rgba(16, 26, 52, 0.12)"
                                                }}
                                            />

                                            <Legend
                                                iconType="circle"
                                                verticalAlign="bottom"
                                                height={30}
                                            />

                                            <Bar
                                                dataKey="receitas"
                                                name="Receitas"
                                                fill="#22c55e"
                                                radius={[5, 5, 0, 0]}
                                                maxBarSize={22}
                                                isAnimationActive={false}
                                            />

                                            <Bar
                                                dataKey="despesas"
                                                name="Despesas"
                                                fill="#ef4444"
                                                radius={[5, 5, 0, 0]}
                                                maxBarSize={22}
                                                isAnimationActive={false}
                                            />
                                        </BarChart>
                                    </ResponsiveContainer>
                                </div>
                            </section>
                        </>
                    )}
                </>
            )}
        </LayoutApp>
    );
}

export default Relatorios;
