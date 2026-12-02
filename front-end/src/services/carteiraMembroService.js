
import BaseService from "./BaseService";
import { api } from "./api";

class CarteiraMembroService extends BaseService {
  constructor() {
    super("/carteira-membros");
  }

  listarPorCarteira(carteiraId) {
    return api
      .get(this.endpoint, { params: { carteiraId } })
      .then((res) => res.data);
  }

  cadastrar(dados) {
    return api
      .post(this.endpoint, dados, {
        headers: {
          "Content-Type": "application/json",
          "Accept": "application/json"
        }
      })
      .then((res) => res.data);
  }
}

export default new CarteiraMembroService();
