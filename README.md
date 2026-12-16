# Controle financeiro

Projeto em andamento: aplicação web para registrar receitas e despesas e ver o resumo do mês. Backend em Spring Boot com PostgreSQL.

## Como rodar (por enquanto)

Precisa de Java 21 ou mais novo, Maven e Docker.

1. Copie o `.env.example` para `.env` e troque a senha.
2. Suba o banco: `docker compose up -d db`
3. Defina as variáveis do `.env` no terminal (ou na IDE) e rode o backend:

```
cd backend
mvn spring-boot:run
```
