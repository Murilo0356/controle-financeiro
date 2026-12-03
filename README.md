# FinDesk

Sistema web para gerenciamento de finanças pessoais e compartilhadas. O FinDesk permite registrar receitas e despesas, organizar categorias e carteiras, compartilhar carteiras com diferentes permissões, acompanhar relatórios e receber análises financeiras geradas por IA.

Este projeto foi desenvolvido no contexto acadêmico da atividade final, com separação entre uma interface React/Vite e uma API Java/Spring Boot.

## Sumário

- [Sobre o projeto](#sobre-o-projeto)
- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Execução local](#execução-local)
- [Configuração e segredos](#configuração-e-segredos)
- [Segurança](#segurança)
- [Documentação da API](#documentação-da-api)
- [Comunicação em tempo real](#comunicação-em-tempo-real)
- [Inteligência artificial](#inteligência-artificial)
- [PWA e instalação](#pwa-e-instalação)
- [Testes automatizados](#testes-automatizados)
- [Decisões técnicas](#principais-decisões-técnicas)
- [Deploy](#deploy)
- [Limitações e observações](#limitações-e-observações)

## Sobre o projeto

O FinDesk centraliza o controle de receitas, despesas, categorias e saldos em carteiras financeiras. Uma carteira pode ser pessoal ou compartilhada, com permissões específicas para cada membro.

O objetivo é oferecer uma visão organizada da vida financeira, reduzir o controle manual disperso em planilhas e permitir colaboração em carteiras compartilhadas. O sistema também disponibiliza relatórios, exportação de extrato e uma análise textual baseada nos dados do período selecionado.

## Funcionalidades

- Cadastro, login e consulta do usuário autenticado.
- Alteração de dados e senha.
- Recuperação e redefinição de senha por token enviado por e-mail.
- Dashboard com saldos, receitas, despesas e visualizações financeiras.
- Cadastro, edição, consulta e exclusão de receitas e despesas.
- Cadastro, edição, consulta e exclusão de categorias.
- Cadastro, edição, consulta e exclusão de carteiras.
- Compartilhamento de carteiras com membros.
- Permissões `DONO`, `EDITOR` e `VISUALIZADOR`.
- Atualização e notificações em tempo real por Server-Sent Events (SSE).
- Relatório mensal com totais, saldo, categorias e evolução diária.
- Exportação do extrato em arquivo CSV.
- Análise financeira com Google Gemini, limitada aos dados resumidos do período.
- Instalação como Progressive Web App (PWA).
- Cache offline dos recursos estáticos da interface.

As operações financeiras, a autenticação, os relatórios e a análise com IA continuam dependendo da conexão com o backend. O modo offline não simula dados nem permite gravações pendentes.

## Tecnologias

### Frontend

- React `18.3.1`.
- React DOM `18.3.1`.
- Vite `5.4.x` (versão instalada conferida: `5.4.21`).
- Axios `1.20.0`.
- `vite-plugin-pwa` `2.0.0`.
- React Router, Recharts, React Icons e `@microsoft/fetch-event-source`, utilizados pelos componentes e serviços do código atual.

O frontend utiliza a API configurada por `VITE_API_URL`, com fallback local para `http://localhost:8080`.

### Backend

- Java 17.
- Spring Boot `3.2.5`.
- Spring Web e Spring Data JPA.
- Spring Security.
- JWT com JJWT `0.12.5`.
- BCrypt para senhas.
- Bean Validation.
- Spring Mail e Thymeleaf para o fluxo de recuperação de senha.
- Springdoc OpenAPI `2.5.0`.
- Server-Sent Events com `SseEmitter`.
- Maven.

### Banco de dados

- MySQL para execução da aplicação.
- H2 em memória exclusivamente para o teste de contexto e a suíte automatizada.

### Inteligência artificial

- Google Gemini API, acessada pelo cliente HTTP do backend.
- Modelo configurável pela propriedade `gemini.model`.

### Testes

- JUnit 5 por meio do `spring-boot-starter-test`.
- Mockito.
- Spring Security Test está disponível no escopo de testes.
- H2 para evitar dependência de banco real durante os testes.

## Arquitetura

O frontend é uma Single Page Application (SPA) React. Ele organiza páginas, componentes, contexto de tempo real e serviços de comunicação com a API. O backend expõe uma API REST e organiza o processamento em controllers, services, repositories, models e DTOs.

```mermaid
flowchart LR
    U[Usuário] --> FE[React + Vite / PWA]
    FE -->|Axios + JWT| API[API REST Spring Boot]
    FE -->|SSE autenticado| STREAM[Endpoint /stream]
    API --> SEC[Spring Security + SecurityFilter]
    SEC --> CTRL[Controllers]
    CTRL --> SVC[Services]
    SVC --> DTO[DTOs]
    SVC --> REPO[Repositories JPA]
    REPO --> DB[(MySQL)]
    SVC --> IA[Gemini API]
    SVC --> SSE[NotificadorTempoReal]
    SSE --> STREAM
```

No backend, os controllers recebem requisições e retornam respostas HTTP; os services concentram as regras de negócio; repositories acessam o banco por Spring Data JPA; models representam as entidades persistidas; e DTOs controlam os dados expostos e recebidos pela API. `AcessoCarteira` centraliza a verificação de pertencimento e das permissões das carteiras compartilhadas.

No frontend, `Pages` representa as telas, `Pages/Componentes` contém componentes reutilizáveis, `services` concentra as chamadas HTTP e o serviço SSE, `contexts` mantém o estado de tempo real e `utils` reúne funções auxiliares.

### Estrutura resumida

```text
controle-financeiro/
├── back-end/
│   ├── src/main/java/com/ifpr/backend/
│   │   ├── controler/       # Endpoints REST
│   │   ├── service/         # Regras de negócio e integrações
│   │   ├── repository/      # Acesso ao banco via JPA
│   │   ├── model/           # Entidades persistidas
│   │   ├── dto/             # Contratos de entrada e saída
│   │   ├── security/        # JWT, CORS e usuário autenticado
│   │   ├── ia/              # Gemini, cache e insights
│   │   └── config/          # OpenAPI
│   ├── src/main/resources/  # Propriedades e mensagens
│   └── src/test/java/       # Testes automatizados
└── front-end/
    ├── src/Pages/           # Telas e componentes da aplicação
    ├── src/services/        # API, autenticação e tempo real
    ├── src/contexts/        # Estado de tempo real
    ├── public/icons/        # Ícones do PWA
    ├── vite.config.js       # Build e PWA
    └── .env.example         # URL local da API
```

## Execução local

### Pré-requisitos

- Java 17, com `java -version` funcionando.
- Node.js compatível com o Vite 5; recomenda-se Node.js 18 ou superior.
- npm.
- MySQL em execução.
- Uma chave do Gemini somente se a funcionalidade de insights for utilizada.

### 1. Clonar o projeto

PowerShell:

```powershell
git clone <URL_DO_REPOSITORIO>
cd controle-financeiro
```

Linux/macOS:

```bash
git clone <URL_DO_REPOSITORIO>
cd controle-financeiro
```

O endereço acima é um marcador para o repositório usado pelo aluno e deve ser substituído pelo endereço efetivo antes da clonagem.

### 2. Criar o banco MySQL

```sql
CREATE DATABASE financeiro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

O backend usa, por padrão, `jdbc:mysql://localhost:3306/financeiro`.

### 3. Configurar segredos do backend

Copie `back-end/src/main/resources/application-secrets-exemplo.properties` para `back-end/src/main/resources/application-secrets.properties` e preencha os valores locais. Esse arquivo é ignorado pelo Git e não deve conter valores reais em commits.

O arquivo privado precisa conter, no mínimo, uma senha do banco e um segredo JWT com pelo menos 32 caracteres. As configurações de e-mail e Gemini são necessárias apenas quando seus respectivos recursos forem utilizados.

### 4. Iniciar o backend

PowerShell:

```powershell
cd back-end
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
cd back-end
./mvnw spring-boot:run
```

Alternativamente, com Maven instalado:

```bash
mvn spring-boot:run
```

O backend ficará disponível em `http://localhost:8080`.

### 5. Configurar e iniciar o frontend

PowerShell:

```powershell
cd front-end
Copy-Item .env.example .env
npm install
npm run dev
```

Linux/macOS:

```bash
cd front-end
cp .env.example .env
npm install
npm run dev
```

Abra `http://localhost:5173`. O arquivo `.env` deve conter:

```dotenv
VITE_API_URL=http://localhost:8080
```

### 6. Testar a versão compilada e o PWA

```powershell
cd front-end
npm run build
npm run preview
```

Abra `http://localhost:4173`. O preview é importante para verificar o manifest, o service worker e a instalação como aplicativo.

## Configuração e segredos

Os exemplos abaixo são fictícios. Não use senhas, tokens ou chaves reais no README, no `.env.example` ou no controle de versão.

| Nome | Finalidade | Obrigatório | Exemplo fictício |
|---|---|---:|---|
| `VITE_API_URL` | URL base usada pelo frontend e pelo SSE | Sim | `http://localhost:8080` |
| `spring.datasource.url` | URL JDBC do MySQL | Sim | `jdbc:mysql://localhost:3306/financeiro` |
| `spring.datasource.username` | Usuário do MySQL | Sim | `finsdesk_app` |
| `spring.datasource.password` | Senha do MySQL, no arquivo privado | Sim | `senha-local-nao-versionada` |
| `jwt.secret` | Segredo usado para assinar tokens JWT | Sim | `segredo-local-com-mais-de-32-caracteres` |
| `jwt.expiration` | Validade do JWT em milissegundos | Não | `86400000` |
| `GEMINI_API_KEY` / `gemini.api-key` | Chave usada pelo cliente Gemini | Para insights | `chave-ficticia` |
| `gemini.model` | Modelo Gemini utilizado | Não | `gemini-3.5-flash-lite` |
| `gemini.base-url` | URL base da API Gemini | Não | `https://generativelanguage.googleapis.com/v1beta` |
| `gemini.timeout-segundos` | Timeout das chamadas Gemini | Não | `30` |
| `APP_CORS_ALLOWED_ORIGINS` / `app.cors.allowed-origins` | Origens autorizadas pelo CORS | Não | `http://localhost:5173,http://localhost:4173` |
| `app.frontend-url` | URL usada nos links de recuperação de senha | Não | `http://localhost:5173` |
| `app.reset-path` | Caminho de redefinição de senha | Não | `/redefinir-senha` |
| `app.reset-token-minutos` | Validade do token de recuperação | Não | `30` |
| `ia.limite-por-hora` | Limite de análises por usuário | Não | `10` |
| `ia.cache-minutos` | Tempo de cache de uma análise | Não | `30` |
| `spring.mail.host` | Servidor SMTP | Para recuperação por e-mail | `smtp.exemplo.test` |
| `spring.mail.port` | Porta SMTP | Para recuperação por e-mail | `587` |
| `spring.mail.username` | Usuário SMTP | Para recuperação por e-mail | `usuario-smtp` |
| `spring.mail.password` | Senha SMTP, no arquivo privado | Para recuperação por e-mail | `senha-smtp-local` |

`application.properties` importa `application-secrets.properties`, que é privado. O modelo de configuração está em `back-end/src/main/resources/application-secrets-exemplo.properties`.

Para usar o Gemini, crie uma chave em uma conta do Google AI Studio, informe-a no ambiente como `GEMINI_API_KEY` ou na propriedade `gemini.api-key` e mantenha a chave fora do Git. O backend usa o modelo definido em `gemini.model` e o limite configurado em `gemini.timeout-segundos`.

## Segurança

As medidas abaixo refletem o código atual e não representam garantia de ausência de vulnerabilidades ou conformidade integral com o OWASP Top 10.

| Medida implementada | Risco relacionado | Como funciona |
|---|---|---|
| JWT no cabeçalho Bearer | Acesso não autorizado | O `SecurityFilter` valida o token e associa o usuário encontrado ao contexto da requisição. |
| BCrypt | Armazenamento inseguro de credenciais | Senhas são comparadas por `PasswordEncoder`; a senha original não é exposta nas respostas. |
| Controle por usuário | Acesso indevido a dados | Services verificam o usuário autenticado antes de consultar ou alterar recursos. |
| Papéis de carteira | Escalonamento de privilégio | `AcessoCarteira` diferencia `DONO`, `EDITOR` e `VISUALIZADOR`. |
| Autorização por recurso | Manipulação de IDs | O ID recebido é validado junto com o usuário e a carteira acessível, não apenas pela existência do registro. |
| Rate limiting | Tentativas abusivas | Login, recuperação de senha e insights possuem limitadores por janela. |
| Bean Validation | Entradas inválidas | DTOs e entidades validam campos obrigatórios, e-mail, datas e valores monetários. |
| Spring Data JPA | SQL Injection | O acesso é feito por repositories e consultas parametrizadas, sem montar SQL com entrada direta do usuário. |
| React e CSP | XSS | React escapa valores renderizados e o backend envia Content Security Policy. Isso reduz o risco, mas não substitui revisão contínua. |
| CSRF | Requisições forjadas | CSRF é desabilitado porque a API é stateless e usa JWT no cabeçalho `Authorization`; o token não é usado como cookie de sessão. |
| CORS restrito | Uso por origens indevidas | O backend aceita uma lista configurável em `app.cors.allowed-origins`, sem `*`, incluindo as portas locais do Vite. |
| Cabeçalhos HTTP | Proteções do navegador | São configurados frame options, content type options, referrer policy e CSP. |
| Segredos externos | Vazamento de credenciais | Segredos ficam em `application-secrets.properties` ou variáveis de ambiente, ignorados pelo Git. |
| CSV seguro | Injeção de fórmula | O exportador neutraliza valores que poderiam ser interpretados como fórmulas por planilhas. |
| Cache do PWA | Exposição de dados | O service worker armazena recursos estáticos; não armazena respostas autenticadas, tokens, dados financeiros ou conexões SSE. |

O rate limiting atual é mantido em memória. Em múltiplas instâncias, cada instância teria seu próprio contador; uma solução distribuída exigiria infraestrutura adicional e não faz parte deste projeto.

## Documentação da API

Com o backend em execução, a documentação está disponível em:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

O OpenAPI informa o título `FinDesk - API de Controle Financeiro`, a descrição da API e a versão `1.0`. O esquema `bearerAuth` permite usar o botão **Authorize**.

### Como autenticar no Swagger

1. Abra o Swagger UI.
2. Execute `POST /usuarios/login` com um e-mail e senha válidos.
3. Copie o valor `token` retornado, sem as aspas.
4. Clique em **Authorize**.
5. Informe `Bearer <token>` quando a interface solicitar o valor do esquema Bearer.
6. Clique em **Authorize** e depois em **Close**.
7. Execute os endpoints protegidos; o Swagger enviará o token no cabeçalho `Authorization`.

Cadastro, login e recuperação/redefinição de senha são públicos. As demais operações exigem autenticação, além das verificações específicas de usuário e papel da carteira.

### Grupos principais

| Grupo | Rotas principais | Acesso |
|---|---|---|
| Usuários | `/usuarios`, `/usuarios/login`, `/usuarios/me`, `/usuarios/{id}` | Cadastro/login públicos; gestão protegida |
| Autenticação | `/auth/forgot-password`, `/auth/reset-password` e equivalentes em `/usuarios` | Público, com rate limiting |
| Carteiras | `/carteiras` | Autenticado e limitado às carteiras acessíveis |
| Membros | `/carteira-membros` | Autenticado e sujeito ao papel de carteira |
| Categorias | `/categorias` | Autenticado |
| Transações | `/transacoes` | Autenticado e sujeito à permissão de escrita |
| Relatórios | `/relatorios/resumo-mensal`, `/relatorios/extrato.csv` | Autenticado |
| Insights | `/relatorios/insights` | Autenticado, com limite por hora |
| Tempo real | `/stream` | Autenticado; resposta `text/event-stream` |

O Swagger é a fonte detalhada dos parâmetros, DTOs, respostas e códigos HTTP dos endpoints.

## Comunicação em tempo real

Server-Sent Events é um mecanismo no qual o servidor mantém uma conexão HTTP aberta e envia eventos para o navegador. Ele foi utilizado porque o FinDesk precisa comunicar alterações do backend para o frontend em uma direção, sem exigir um canal bidirecional completo.

O frontend abre `GET /stream` usando a mesma URL base da API e envia o JWT no cabeçalho `Authorization`. O backend registra um `SseEmitter` para o usuário autenticado. Alterações relevantes em carteiras compartilhadas são publicadas pelo serviço de eventos e chegam como eventos `carteira`.

O contexto `TempoRealContext` recebe os eventos e atualiza notificações e dados do dashboard. A conexão usa reconexão automática com intervalos progressivos de 2 segundos até 30 segundos. Uma resposta 401 é tratada como sessão expirada; falhas de rede são tratadas como indisponibilidade e não como logout automático.

## Inteligência artificial

`POST /relatorios/insights` solicita uma análise do resumo mensal de uma carteira ou do conjunto de carteiras acessíveis ao usuário. O backend calcula os totais antes de montar o pedido ao Gemini.

São enviados para a IA números agregados do período: receitas, despesas, saldo, quantidade de transações, comparação com o mês anterior, totais por categoria e evolução diária. O pedido não inclui senha, token, chave de API ou o cadastro completo do usuário. Nomes de categorias são limitados e tratados como dados, não como instruções.

O serviço mantém cache em memória por usuário e resumo, com duração configurável por `ia.cache-minutos` e capacidade limitada. O limite padrão é de 10 análises por hora, configurável por `ia.limite-por-hora`. Respostas inválidas da IA retornam erro controlado; falhas da API externa são tratadas pelo cliente Gemini e não devem expor a chave nos logs.

As análises podem conter imprecisões e servem apenas como apoio. Não substituem orientação financeira profissional.

## PWA e instalação

Uma Progressive Web App é uma aplicação web que pode ser instalada pelo navegador e possui recursos básicos de carregamento offline. O FinDesk usa `vite-plugin-pwa` para gerar o manifest e o service worker.

O manifest define nome, idioma `pt-BR`, modo `standalone`, escopo, cores e ícones de 192x192 e 512x512, incluindo o propósito maskable. O service worker faz cache dos recursos estáticos necessários para abrir a interface, como HTML, JavaScript, CSS, fontes e imagens locais.

O cache não inclui respostas autenticadas da API, tokens, dados financeiros, senhas ou o endpoint SSE. Portanto, após o primeiro acesso online, a estrutura da interface pode abrir sem internet, mas login, cadastro, relatórios, gravações, Gemini e atualizações em tempo real dependem do backend. A interface exibe aviso quando a conexão é perdida ou uma chamada de API falha.

### Instalação no computador

1. Execute `npm run build` e `npm run preview` no frontend.
2. Abra `http://localhost:4173` no Chrome ou Edge.
3. Use o ícone de instalação na barra de endereço, quando disponível.
4. Confirme a instalação.

### Android

Abra o endereço em Chrome, toque no menu do navegador e escolha **Instalar aplicativo** ou **Adicionar à tela inicial**.

### iOS

Abra o endereço no Safari, toque em **Compartilhar** e escolha **Adicionar à Tela de Início**.

Instalação e service worker exigem HTTPS em ambientes publicados. `localhost` também é tratado como contexto seguro para desenvolvimento.

## Testes automatizados

A suíte atual contém 20 testes e cobre:

- autenticação válida e inválida;
- mesma resposta para e-mail inexistente e senha incorreta;
- rate limiting do login;
- consulta indevida de outro usuário;
- permissões `DONO`, `EDITOR` e `VISUALIZADOR`;
- bloqueio de usuário fora da carteira;
- inclusão, alteração e exclusão de transações;
- atualização de saldo para receitas e despesas;
- validação de valor obrigatório;
- relatórios e acesso a carteira;
- não acionamento da IA quando o relatório não é acessível;
- carregamento do contexto completo do Spring.

Os testes de services usam Mockito para substituir repositories, usuário autenticado, eventos e cliente Gemini. O teste de contexto usa H2 em memória, evitando MySQL, e não utiliza dados de produção, e-mail real ou chamada externa ao Gemini.

Execute a partir de `back-end`:

```powershell
mvn clean test
.\mvnw.cmd clean test
```

Na última validação executada neste projeto, o resultado foi:

```text
Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Principais decisões técnicas

- **React e Spring Boot:** separam a interface da API e facilitam evolução independente das camadas.
- **API REST:** fornece contratos HTTP simples para autenticação, cadastros, transações e relatórios.
- **JWT e BCrypt:** JWT mantém a API stateless e BCrypt evita armazenar senhas em texto puro.
- **SSE:** atende à comunicação unidirecional de alterações de carteiras com menor complexidade que WebSocket para este caso.
- **Acesso centralizado:** `AcessoCarteira` evita repetir regras de dono e membros em cada service.
- **DTOs:** impedem que as entidades JPA sejam usadas diretamente como contrato geral da API.
- **BigDecimal:** preserva precisão adequada para valores monetários.
- **Gemini:** gera textos de apoio a partir de resumos financeiros já calculados pelo backend.
- **PWA:** permite instalação e cache estático sem manter um aplicativo nativo separado.
- **Mockito e H2:** isolam regras de negócio e permitem validar o contexto sem dependência de banco local.

## Deploy

O frontend está preparado para ser hospedado na Vercel. O backend foi preparado para execução em Docker no Render, usando o MySQL externo já criado no Clever Cloud. O deploy do backend ainda não foi realizado nesta etapa.

### Backend no Render

Configuração prevista:

- Nome: `findesk-backend`.
- Linguagem: Docker.
- Branch: `main`.
- Região: Ohio (US East).
- Root Directory: `back-end`.
- Dockerfile Path: `./Dockerfile`.
- Plano: Free.

O Dockerfile usa build em múltiplos estágios com Java 17 e gera o JAR executável do Spring Boot. A porta é lida pela propriedade `server.port=${PORT:8080}` e o processo escuta em `0.0.0.0`, conforme necessário para o Render.

Configure no Render as variáveis abaixo, sempre usando os valores reais apenas no painel privado do serviço:

| Variável | Obrigatória | Exemplo fictício |
|---|---:|---|
| `SPRING_DATASOURCE_URL` | Sim | `jdbc:mysql://mysql.clever-cloud.example:3306/financeiro?useSSL=true&requireSSL=true` |
| `SPRING_DATASOURCE_USERNAME` | Sim | `usuario_mysql` |
| `SPRING_DATASOURCE_PASSWORD` | Sim | `senha_mysql_local` |
| `JWT_SECRET` | Sim | `segredo-com-mais-de-32-caracteres` |
| `JWT_EXPIRATION` | Não | `86400000` |
| `APP_CORS_ALLOWED_ORIGINS` | Sim | `https://findesk-zeta.vercel.app` |
| `PORT` | Não | fornecida automaticamente pelo Render |
| `GEMINI_API_KEY` | Para insights | `chave_gemini_ficticia` |
| `GEMINI_MODEL` | Não | `gemini-3.5-flash-lite` |
| `SPRING_MAIL_HOST` | Para recuperação por e-mail | `smtp.example.test` |
| `SPRING_MAIL_PORT` | Para recuperação por e-mail | `587` |
| `SPRING_MAIL_USERNAME` | Para recuperação por e-mail | `usuario_smtp` |
| `SPRING_MAIL_PASSWORD` | Para recuperação por e-mail | `senha_smtp_local` |
| `APP_FRONTEND_URL` | Para links de recuperação | `https://findesk-zeta.vercel.app` |

As variáveis `SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE`, `SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE`, `SPRING_DATASOURCE_HIKARI_CONNECTION_TIMEOUT` e `SPRING_DATASOURCE_HIKARI_MAX_LIFETIME` são opcionais; os defaults foram limitados para o ambiente gratuito. A URL JDBC deve seguir os parâmetros de conexão segura fornecidos pelo Clever Cloud.

O backend público será definido após a criação do serviço. Depois do deploy, atualize `VITE_API_URL` na Vercel com a URL pública do backend e inclua essa origem, quando necessário, em `APP_CORS_ALLOWED_ORIGINS`.

- Frontend público: `https://findesk-zeta.vercel.app`.
- Backend público: **a definir após o deploy**.
- Swagger em produção: **a definir após o deploy**.

O deploy não é executado automaticamente por esta documentação.

## Limitações e observações

- O funcionamento offline é limitado aos recursos estáticos; não há fila de operações financeiras offline.
- O rate limiting é mantido em memória e não é distribuído entre instâncias.
- O cache de insights é local à instância do backend.
- O README antigo do frontend citava mocks e integrações futuras que não correspondem ao estado atual; essas referências foram removidas.
- O código importa React Router, Recharts, React Icons e `@microsoft/fetch-event-source`, mas essas bibliotecas não aparecem como dependências diretas no `front-end/package.json` analisado. Isso deve ser regularizado em uma etapa própria de dependências; não foi alterado aqui por determinação de escopo.
- O `front-end/.env.example` contém apenas a URL local da API; as demais configurações sensíveis pertencem ao backend e ao arquivo privado de segredos.

## Licença e contexto acadêmico

Este repositório foi desenvolvido para a atividade acadêmica final. Não há, neste momento, uma licença de distribuição adicional documentada no projeto.
