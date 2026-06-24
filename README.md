# Mega Sena Simplificada

Aplicacao full stack para uma loteria customizada: o usuario seleciona 15 numeros entre 1 e 60, o backend sorteia 6 numeros unicos e confere os acertos.

## Estrutura

- `backend/`: API REST em Spring Boot 3 e Java 17.
- `frontend/`: SPA Angular 17 com standalone components.

## Backend

Requisitos locais: Java 17+ e Maven 3.9+.

```powershell
cd backend
mvn spring-boot:run
```

Endpoints principais:

- `POST /api/sorteios`: gera e armazena um novo sorteio com 6 numeros.
- `GET /api/sorteios/atual`: retorna o sorteio atual.
- `POST /api/apostas/conferir`: recebe uma aposta com 15 numeros e confere contra os 6 numeros do sorteio atual. Se ainda nao existir sorteio, um novo e gerado.

Exemplo de aposta:

```json
{
  "numeros": [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15]
}
```

## Frontend

```powershell
cd frontend
pnpm install
pnpm start
```

Por padrao, o frontend usa `http://localhost:8080/api` para acessar a API.
