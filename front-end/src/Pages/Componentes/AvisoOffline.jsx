import { useEffect, useState } from "react";

function AvisoOffline() {
  const [semConexao, setSemConexao] = useState(() => !navigator.onLine);
  const [servidorIndisponivel, setServidorIndisponivel] = useState(false);

  useEffect(() => {
    const aoFicarOffline = () => setSemConexao(true);
    const aoVoltarOnline = () => {
      setSemConexao(false);
      setServidorIndisponivel(false);
    };
    const aoFalharApi = () => setServidorIndisponivel(true);

    window.addEventListener("offline", aoFicarOffline);
    window.addEventListener("online", aoVoltarOnline);
    window.addEventListener("finsdesk:api-offline", aoFalharApi);

    return () => {
      window.removeEventListener("offline", aoFicarOffline);
      window.removeEventListener("online", aoVoltarOnline);
      window.removeEventListener("finsdesk:api-offline", aoFalharApi);
    };
  }, []);

  if (!semConexao && !servidorIndisponivel) return null;

  const mensagem = semConexao
    ? "Você está sem conexão. Recursos que dependem do servidor ficam indisponíveis."
    : "Não foi possível acessar o servidor. Tente novamente em instantes.";

  return <div className="aviso-offline" role="status">{mensagem}</div>;
}

export default AvisoOffline;
