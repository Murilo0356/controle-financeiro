import axios from 'axios';

export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

export const api = axios.create({
  baseURL: API_URL
});

export function encerrarSessao() {
  localStorage.removeItem('token');
  localStorage.removeItem('usuarioLogado');

  if (window.location.pathname !== '/login') {
    window.location.assign('/login');
  }
}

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

    if (!error.response && !axios.isCancel(error)) {
      window.dispatchEvent(new Event('finsdesk:api-offline'));
    }

    if (error.response?.status === 401 && !ehRotaPublica) {
      encerrarSessao();
    }

    return Promise.reject(error);
  }
);
