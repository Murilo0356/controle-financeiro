import axios from 'axios';
import { API_URL } from '../services/api';

const api = axios.create({
    baseURL: API_URL,
    headers: {
        'Content-Type': 'application/json',
    },
});

api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('app-token');
        const usuario = JSON.parse(localStorage.getItem('usuario') || 'null');
        const tokenUsuario = usuario?.token;

        if (token || tokenUsuario) {
            config.headers.Authorization = `Bearer ${token || tokenUsuario}`;
        }

        return config;
    },
    (error) => Promise.reject(error)
);

export default api;
