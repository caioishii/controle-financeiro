# Controle financeiro

[![CI](https://github.com/caioishii/controle-financeiro/actions/workflows/ci.yml/badge.svg)](https://github.com/caioishii/controle-financeiro/actions/workflows/ci.yml)

Aplicação web para registrar receitas e despesas e ver o resumo do mês. Cada usuário cria a própria conta, organiza os lançamentos em categorias e vê quanto entrou, quanto saiu e para onde foi o dinheiro.

Fiz este projeto para praticar um sistema completo em um repositório só: API em Java com login, banco de dados, front-end, testes, Docker e CI.

![Tela de lançamentos](imagens/lancamentos.png)

![Tela de resumo do mês](imagens/resumo.png)

## Tecnologias

- Backend: Java 21, Spring Boot 3.4, Spring Security com JWT, Spring Data JPA, Maven
- Banco: PostgreSQL 17
- Front-end: React com Vite, em JavaScript, usando só `fetch` e `react-router-dom`
- Testes: JUnit 5 e Mockito no backend, Playwright nos testes de ponta a ponta
- Docker, Docker Compose e GitHub Actions

## Como rodar com Docker

Precisa só do Docker.

1. Copie o `.env.example` para `.env` e troque a senha do banco e o `JWT_SECRET` (texto aleatório com pelo menos 32 caracteres).
2. Suba tudo:

```
docker compose up --build
```

3. Abra http://localhost:3000, crie uma conta, cadastre algumas categorias e comece a lançar.

O banco fica salvo no volume `dados-postgres`, então os dados continuam lá depois de parar os containers.

## Como rodar em modo de desenvolvimento

Precisa de Java 21 ou mais novo, Maven, Node 22 ou mais novo e Docker (só para o banco).

1. Copie o `.env.example` para `.env` e troque os valores.
2. Suba só o banco: `docker compose up -d db`
3. Defina as variáveis do `.env` no terminal (ou na IDE) e rode o backend na porta 8080:

```
cd backend
mvn spring-boot:run
```

4. Em outro terminal, rode o front-end. O Vite repassa as chamadas `/api` para o backend.

```
cd frontend
npm install
npm run dev
```

5. Abra http://localhost:5173.

## Proteção contra senhas no Git

O repositório tem um script em `.githooks/pre-commit` que roda antes de cada commit. Ele cancela o commit se encontrar um arquivo `.env` ou algum texto com cara de senha ou chave de API. Para ativar depois de clonar:

```
git config core.hooksPath .githooks
```

## Testes

Testes do backend (precisam do banco no ar e das variáveis do `.env`):

```
cd backend
mvn test
```

São 17 testes: os services de resumo, lançamentos e categorias com Mockito, as regras de validação do lançamento e um teste de integração que faz o fluxo inteiro pela API (cadastro, login, categorias, lançamentos e resumo). O teste de integração desfaz tudo no fim, então não deixa dados no banco.

Testes de ponta a ponta (precisam do sistema rodando):

```
cd e2e
npm install
npx playwright install chromium
npx playwright test
```

Por padrão eles usam o front do Vite (porta 5173). Para testar a versão do Docker, rode com `E2E_URL=http://localhost:3000`. São dois testes: login e criação de um lançamento que aparece na lista, e o resumo mostrando o saldo correto.

O GitHub Actions roda os testes do backend e o build do front-end a cada push.

## Endpoints

Todos, menos os de `/api/auth`, precisam do cabeçalho `Authorization: Bearer <token>`.

| Método | Caminho | O que faz |
| --- | --- | --- |
| POST | `/api/auth/registrar` | Cria a conta (nome, e-mail e senha) |
| POST | `/api/auth/login` | Devolve o token JWT |
| GET | `/api/categorias` | Lista as categorias do usuário |
| POST | `/api/categorias` | Cria uma categoria |
| PUT | `/api/categorias/{id}` | Renomeia uma categoria |
| DELETE | `/api/categorias/{id}` | Remove uma categoria sem lançamentos |
| GET | `/api/lancamentos?mes=2026-12` | Lista os lançamentos do mês (sem `mes`, usa o mês atual) |
| POST | `/api/lancamentos` | Cria um lançamento |
| PUT | `/api/lancamentos/{id}` | Altera um lançamento |
| DELETE | `/api/lancamentos/{id}` | Remove um lançamento |
| GET | `/api/resumo?mes=2026-12` | Receitas, despesas, saldo e despesas por categoria do mês |

Os erros voltam como `{"erro": "mensagem"}`, com o status certo: 400 para dados inválidos, 401 sem login, 404 quando não acha e 409 para conflitos (e-mail já cadastrado, categoria repetida ou categoria com lançamentos).

## Decisões

- Os valores usam `BigDecimal` com 2 casas, e não `double`, para não perder centavos nas contas.
- Cada busca no banco filtra pelo usuário logado. Se alguém tenta abrir a categoria ou o lançamento de outra pessoa, recebe 404, como se não existisse.
- Uma categoria com lançamentos não pode ser removida, para o resumo não ficar com lançamentos sem categoria.
- O resumo é calculado em Java a partir dos lançamentos do mês. Para o volume de um usuário é rápido e fica fácil de testar com Mockito.
- Login sem estado: o backend não guarda sessão, só confere a assinatura do token JWT. O token vale 24 horas e fica no `localStorage` do navegador.
- O front-end chama `/api` no mesmo endereço (proxy do Vite em desenvolvimento e nginx no Docker), então não precisei configurar CORS.
- Senhas e a chave do JWT vêm de variáveis de ambiente. O `.env` fica fora do Git.

## O que dá para melhorar

- Gráfico de evolução do saldo ao longo dos meses.
- Lançamentos recorrentes (aluguel, salário) e importação de extrato em CSV.
- Usar Flyway para as mudanças no banco em vez do `ddl-auto=update`.
- Rodar os testes do Playwright também no GitHub Actions.
- Guardar o token em cookie `HttpOnly` em vez do `localStorage`.
