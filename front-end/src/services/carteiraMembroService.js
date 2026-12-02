import BaseService from "./BaseService";
import { api } from "./api";

class CarteiraMembroService extends BaseService {
  constructor() {
    super('/carteira-membros');
  }

  listarPorCarteira(carteiraId) {
    return api.get(this.endpoint, { params: { carteiraId } }).then(res => res.data);
  }
}

export default new CarteiraMembroService();
