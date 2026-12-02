import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from "react";
import { conectarTempoReal } from "../services/tempoRealService";
import { buscarUsuarioLogado } from "../services/dashboardService";
import { descreverEvento } from "../utils/mensagensTempoReal";
import Notificacoes from "../Pages/Componentes/Notificacoes";

const DURACAO_AVISO_MS = 6000;
const MAXIMO_AVISOS = 4;

const TempoRealContext = createContext({
    conectado: false,
    assinar: () => () => {}
});

export function TempoRealProvider({ children }) {
    const [conectado, setConectado] = useState(false);
    const [avisos, setAvisos] = useState([]);
    const ouvintes = useRef(new Set());
    const proximoId = useRef(0);

    const removerAviso = useCallback((id) => {
        setAvisos((atuais) => atuais.filter((aviso) => aviso.id !== id));
    }, []);

    useEffect(() => {
        const meuId = buscarUsuarioLogado()?.id;

        return conectarTempoReal({
            aoMudarStatus: setConectado,
            aoReceber: (evento) => {
                ouvintes.current.forEach((ouvinte) => ouvinte(evento));

                const mensagem = descreverEvento(evento, meuId);
                if (!mensagem) return;

                proximoId.current += 1;
                const id = proximoId.current;

                setAvisos((atuais) => [...atuais.slice(-(MAXIMO_AVISOS - 1)), { id, mensagem }]);
                setTimeout(() => removerAviso(id), DURACAO_AVISO_MS);
            }
        });
    }, [removerAviso]);

    const assinar = useCallback((ouvinte) => {
        ouvintes.current.add(ouvinte);
        return () => ouvintes.current.delete(ouvinte);
    }, []);

    const valor = useMemo(() => ({ conectado, assinar }), [conectado, assinar]);

    return (
        <TempoRealContext.Provider value={valor}>
            {children}
            <Notificacoes avisos={avisos} aoFechar={removerAviso} />
        </TempoRealContext.Provider>
    );
}

export function useStatusTempoReal() {
    return useContext(TempoRealContext).conectado;
}

export function useAtualizarAoVivo(aoAtualizar, atrasoMs = 300) {
    const { assinar } = useContext(TempoRealContext);
    const referencia = useRef(aoAtualizar);

    useEffect(() => {
        referencia.current = aoAtualizar;
    });

    useEffect(() => {
        let temporizador;

        const cancelar = assinar((evento) => {
            clearTimeout(temporizador);
            temporizador = setTimeout(() => referencia.current(evento), atrasoMs);
        });

        return () => {
            clearTimeout(temporizador);
            cancelar();
        };
    }, [assinar, atrasoMs]);
}
