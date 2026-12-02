import { api } from "./api";

class RelatorioService {
  resumoMensal({ ano, mes, carteiraId }) {
    return api
      .get('/relatorios/resumo-mensal', { params: { ano, mes, carteiraId } })
      .then(res => res.data);
  }

  gerarInsights({ ano, mes, carteiraId }) {
    return api
      .post('/relatorios/insights', { ano, mes, carteiraId: carteiraId || null })
      .then(res => res.data);
  }

  async baixarExtratoCsv({ inicio, fim, carteiraId }) {
    try {
      const res = await api.get('/relatorios/extrato.csv', {
        params: { inicio, fim, carteiraId },
        responseType: 'blob'
      });

      const url = URL.createObjectURL(res.data);
      const link = document.createElement('a');

      link.href = url;
      link.download = `extrato-${inicio}-a-${fim}.csv`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      URL.revokeObjectURL(url);
    } catch (erro) {
      if (erro.response?.data instanceof Blob) {
        try {
          erro.response.data = JSON.parse(await erro.response.data.text());
        } catch {
          erro.response.data = null;
        }
      }

      throw erro;
    }
  }
}

export default new RelatorioService();
