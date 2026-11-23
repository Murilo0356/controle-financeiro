import axios from 'axios';

export const api = axios.create({
  baseURL: 'http://localhost:8080'
});

const rotasPublicas = ['/usuarios/login', '/usuarios/esqueci-senha', '/usuarios/redefinir-senha'];

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');

    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  },
  (error) => Promise.reject(error)
);

api.interceptors.response.use(
  (resposta) => resposta,
  (error) => {
    const url = error.config?.url || '';
    const ehRotaPublica = rotasPublicas.some((rota) => url.includes(rota));

    if (error.response?.status === 401 && !ehRotaPublica) {
      localStorage.removeItem('token');
      localStorage.removeItem('usuarioLogado');

      if (window.location.pathname !== '/login') {
        window.location.assign('/login');
      }
    }

    return Promise.reject(error);
  }
);
