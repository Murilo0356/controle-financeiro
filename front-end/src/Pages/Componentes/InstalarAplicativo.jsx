import { useEffect, useState } from "react";
import { FaDownload, FaShareNodes } from "react-icons/fa6";

import "./InstalarAplicativo.css";

function estaInstalado() {
    const emStandalone = window.matchMedia?.("(display-mode: standalone)")?.matches;
    const instaladoNoIos = window.navigator.standalone === true;
    const abertoComoAtalhoAndroid = document.referrer.startsWith("android-app://");

    return emStandalone || instaladoNoIos || abertoComoAtalhoAndroid;
}

function ehIos() {
    return /iphone|ipad|ipod/i.test(window.navigator.userAgent)
        || (window.navigator.platform === "MacIntel" && window.navigator.maxTouchPoints > 1);
}

function InstalarAplicativo() {
    const [eventoInstalacao, setEventoInstalacao] = useState(null);
    const [instalado, setInstalado] = useState(estaInstalado);

    useEffect(() => {
        const aoSolicitarInstalacao = (evento) => {
            evento.preventDefault();
            setEventoInstalacao(evento);
        };

        const aoInstalar = () => {
            setInstalado(true);
            setEventoInstalacao(null);
        };

        window.addEventListener("beforeinstallprompt", aoSolicitarInstalacao);
        window.addEventListener("appinstalled", aoInstalar);

        return () => {
            window.removeEventListener("beforeinstallprompt", aoSolicitarInstalacao);
            window.removeEventListener("appinstalled", aoInstalar);
        };
    }, []);

    const instalar = async () => {
        if (!eventoInstalacao) {
            return;
        }

        eventoInstalacao.prompt();
        const resultado = await eventoInstalacao.userChoice;

        if (resultado.outcome === "accepted") {
            setEventoInstalacao(null);
        } else {
            setEventoInstalacao(null);
        }
    };

    if (instalado || (!eventoInstalacao && !ehIos())) {
        return null;
    }

    return (
        <aside className="instalar-app" aria-label="Instalar aplicativo">
            <div className="instalar-app-icone" aria-hidden="true">
                {ehIos() ? <FaShareNodes /> : <FaDownload />}
            </div>

            <div className="instalar-app-conteudo">
                <strong>Instalar aplicativo</strong>
                {ehIos() ? (
                    <p>
                        Acesse o FinDesk pelo menu Compartilhar do Safari e selecione
                        &quot;Adicionar à Tela de Início&quot;.
                    </p>
                ) : (
                    <p>Acesse o FinDesk diretamente pelo computador ou celular.</p>
                )}
            </div>

            {eventoInstalacao && (
                <button className="btn btn-primario instalar-app-botao" type="button" onClick={instalar}>
                    <FaDownload aria-hidden="true" />
                    Instalar
                </button>
            )}
        </aside>
    );
}

export default InstalarAplicativo;
