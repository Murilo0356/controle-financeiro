# Frontend FinDesk

O frontend do FinDesk é uma Single Page Application desenvolvida com React e Vite. A documentação completa do sistema, incluindo arquitetura, backend, segurança, API, variáveis de ambiente, testes e deploy, está no [README principal](../README.md).

## Tecnologias e estrutura

- React e React DOM `18.3.1`.
- Vite `5.4.x`.
- Axios para comunicação com a API.
- React Router para as rotas da aplicação.
- Recharts para gráficos do dashboard e dos relatórios.
- `vite-plugin-pwa` para manifest, service worker e instalação.

```text
src/
├── Pages/                 # Telas e componentes visuais
├── services/              # API, autenticação, CRUD e SSE
├── contexts/              # Estado da comunicação em tempo real
├── utils/                 # Validações e funções auxiliares
├── App.jsx                # Rotas da aplicação
└── main.jsx               # Entrada do React
```

## Configuração local

Copie o exemplo de ambiente e ajuste a URL do backend:

```powershell
Copy-Item .env.example .env
```

```dotenv
VITE_API_URL=http://localhost:8080
```

Instale as dependências e execute:

```powershell
npm install
npm run dev
```

Para validar o PWA em uma versão compilada:

```powershell
npm run build
npm run preview
```

O endereço padrão do Vite é `http://localhost:5173` no desenvolvimento e `http://localhost:4173` no preview. As operações que dependem da API exigem conexão com o backend; o service worker mantém apenas os recursos estáticos disponíveis após o primeiro acesso online.

## Scripts

| Comando | Finalidade |
|---|---|
| `npm run dev` | Inicia o servidor de desenvolvimento |
| `npm run build` | Gera a versão de produção em `dist/` |
| `npm run preview` | Serve a versão compilada localmente |
| `npm run lint` | Executa o ESLint |

Consulte o [README principal](../README.md) para o passo a passo completo, configuração do MySQL, execução do backend, Swagger, segurança, testes e deploy.
