import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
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
import { FaWallet, FaArrowTrendUp, FaArrowTrendDown } from "react-icons/fa6";

import LayoutApp from "../Componentes/LayoutApp";
import Carregando from "../Componentes/Carregando";
import ItemLancamento from "../Componentes/ItemLancamento";
import InstalarAplicativo from "../Componentes/InstalarAplicativo";
import { formatarMoeda } from "../../utils/formatadores";
import { useAtualizarAoVivo } from "../../contexts/TempoRealContext";
import { buscarDadosDashboard, buscarUsuarioLogado } from "../../services/dashboardService";
import "./Dashboard.css";

const formatadorCompacto = new Intl.NumberFormat("pt-BR", {
    notation: "compact",
    maximumFractionDigits: 1
});

function Dashboard() {
    const navigate = useNavigate();

    const [dados, setDados] = useState(null);
    const [carregando, setCarregando] = useState(true);

    useEffect(() => {
        const usuarioLogado = buscarUsuarioLogado();

        if (!usuarioLogado) {
            navigate("/login", { replace: true });
            return;
        }

        buscarDadosDashboard()
            .then((resultado) => {
                setDados(resultado);
            })
            .catch((erro) => {
                console.error("Erro ao carregar dados do dashboard:", erro);
                navigate("/login", { replace: true });
            })
            .finally(() => {
                setCarregando(false);
            });
    }, [navigate]);

    const atualizarSilenciosamente = useCallback(() => {
        buscarDadosDashboard()
            .then(setDados)
            .catch((erro) => console.error("Erro ao atualizar dashboard:", erro));
    }, []);

    useAtualizarAoVivo(atualizarSilenciosamente);

    if (carregando || !dados) {
        return (
            <LayoutApp titulo="Dashboard" descricao="Seu painel financeiro.">
                <Carregando texto="Carregando seu painel financeiro..." />
            </LayoutApp>
        );
    }

    const { usuario, resumo, grafico, lancamentos } = dados;

    const mesAtual = new Date().toLocaleDateString("pt-BR", {
        month: "long",
        year: "numeric"
    });

    const mostrarOrigem =
        new Set(lancamentos.map((l) => l.carteiraId)).size > 1 ||
        lancamentos.some((l) => l.criadoPor && l.criadoPor.id !== usuario?.id);

    const primeiroNome = usuario?.nome ? usuario.nome.trim().split(/\s+/)[0] : "Usuário";

    return (
        <LayoutApp
            titulo={`Olá, ${primeiroNome}`}
            descricao={`Aqui está o resumo financeiro referente a ${mesAtual}.`}
            usuario={usuario}
        >
            <section className="dash-resumo" aria-label="Resumo financeiro">
                <article className="dash-card dash-card-saldo">
                    <div className="dash-card-topo">
                        <span className="dash-card-icone dash-icone-saldo">
                            <FaWallet />
                        </span>
                        <span className="dash-card-rotulo">Saldo atual</span>
                    </div>
                    <strong className={`dash-card-valor ${resumo.saldoAtual < 0 ? "dash-valor-negativo" : ""}`}>
                        {formatarMoeda(resumo.saldoAtual)}
                    </strong>
                </article>

                <article className="dash-card dash-card-receita">
                    <div className="dash-card-topo">
                        <span className="dash-card-icone dash-icone-receita">
                            <FaArrowTrendUp />
                        </span>
                        <span className="dash-card-rotulo">Receitas do mês</span>
                    </div>
                    <strong className="dash-card-valor">{formatarMoeda(resumo.totalReceitas)}</strong>
                </article>

                <article className="dash-card dash-card-despesa">
                    <div className="dash-card-topo">
                        <span className="dash-card-icone dash-icone-despesa">
                            <FaArrowTrendDown />
                        </span>
                        <span className="dash-card-rotulo">Despesas do mês</span>
                    </div>
                    <strong className="dash-card-valor">{formatarMoeda(resumo.totalDespesas)}</strong>
                </article>
            </section>

            <InstalarAplicativo />

            <section className="dash-inferior">
                <div className="painel">
                    <h2 className="painel-titulo">Evolução financeira</h2>

                    {grafico.length === 0 ? (
                        <p className="estado-vazio">
                            Nenhuma movimentação registrada para exibir no gráfico.
                        </p>
                    ) : (
                        <ResponsiveContainer width="100%" height={330}>
                            <BarChart
                                data={grafico}
                                barCategoryGap="28%"
                                barGap={6}
                                margin={{ top: 10, right: 12, left: 0, bottom: 18 }}>
                                <CartesianGrid strokeDasharray="3 3" stroke="#edf1f7" vertical={false} />
                                <XAxis dataKey="mes" stroke="#8b95b3" tickLine={false} axisLine={false} />
                                <YAxis
                                    stroke="#8b95b3"
                                    tickLine={false}
                                    axisLine={false}
                                    width={82}
                                    tickFormatter={(valor) => `R$ ${formatadorCompacto.format(valor)}`}
                                />
                                <Tooltip
                                    formatter={(valor) => formatarMoeda(valor)}
                                    cursor={{ fill: "rgba(37, 99, 235, 0.06)" }}
                                    contentStyle={{
                                        borderRadius: 10,
                                        border: "1px solid #dbe2f4",
                                        boxShadow: "0 6px 18px rgba(16, 26, 52, 0.12)"
                                    }}
                                />
                                <Legend iconType="circle" align="center" verticalAlign="bottom" wrapperStyle={{ paddingTop: 8 }} />
                                <Bar dataKey="receitas" name="Receitas" fill="#22c55e" maxBarSize={34} radius={[8, 8, 0, 0]} />
                                <Bar dataKey="despesas" name="Despesas" fill="#ef4444" maxBarSize={34} radius={[8, 8, 0, 0]} />
                            </BarChart>
                        </ResponsiveContainer>
                    )}
                </div>

                <div className="painel">
                    <h2 className="painel-titulo">Últimos lançamentos</h2>

                    {lancamentos.length === 0 ? (
                        <p className="estado-vazio">Nenhum lançamento encontrado.</p>
                    ) : (
                        <ul className="lancamento-lista">
                            {lancamentos.map((lancamento) => (
                                <ItemLancamento
                                    key={lancamento.id}
                                    lancamento={lancamento}
                                    mostrarOrigem={mostrarOrigem}
                                    usuarioId={usuario?.id}
                                />
                            ))}
                        </ul>
                    )}
                </div>
            </section>
        </LayoutApp>
    );
}

export default Dashboard;
