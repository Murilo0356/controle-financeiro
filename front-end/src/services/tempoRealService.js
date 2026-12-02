import { fetchEventSource } from "@microsoft/fetch-event-source";
import { api, encerrarSessao } from "./api";

const INTERVALO_BASE_MS = 2000;
const INTERVALO_MAXIMO_MS = 30000;

class ErroSessaoExpirada extends Error {}

export function conectarTempoReal({ aoReceber, aoMudarStatus }) {
  const controlador = new AbortController();
  let tentativas = 0;

  fetchEventSource(`${api.defaults.baseURL}/stream`, {
    signal: controlador.signal,
    headers: { Authorization: `Bearer ${localStorage.getItem("token")}` },
    openWhenHidden: true,

    async onopen(resposta) {
      const tipo = resposta.headers.get("content-type") || "";

      if (resposta.ok && tipo.includes("text/event-stream")) {
        tentativas = 0;
        aoMudarStatus(true);
        return;
      }

      if (resposta.status === 401) {
        throw new ErroSessaoExpirada();
      }

      throw new Error(`Falha ao conectar (${resposta.status})`);
    },

    onmessage(mensagem) {
      if (mensagem.event !== "carteira" || !mensagem.data) return;

      try {
        aoReceber(JSON.parse(mensagem.data));
      } catch (erro) {
        console.error("Evento inválido recebido:", erro);
      }
    },

    onclose() {
      throw new Error("Conexão encerrada pelo servidor");
    },

    onerror(erro) {
      aoMudarStatus(false);

      if (erro instanceof ErroSessaoExpirada) {
        encerrarSessao();
        throw erro;
      }

      tentativas += 1;
      return Math.min(INTERVALO_MAXIMO_MS, INTERVALO_BASE_MS * 2 ** (tentativas - 1));
    }
  }).catch(() => {});

  return () => {
    controlador.abort();
    aoMudarStatus(false);
  };
}
