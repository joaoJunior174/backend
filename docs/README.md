# Seller Dashboard — Documentação

API REST **OpenAPI-first** para o painel do seller: pedidos (modelo Magento 2.x), catálogos/produtos N:N, perguntas com conversa, tokens de integração e importação CSV.

## Documentação nesta pasta

| Arquivo | Conteúdo |
|---------|----------|
| [README.md](README.md) | Este guia (setup, endpoints, testes) |
| [database-uml.md](database-uml.md) | Diagrama ER do banco (Mermaid) |
| [sequence-diagrams.md](sequence-diagrams.md) | Diagramas de sequência dos fluxos principais (Mermaid) |
| [postman/](postman/) | Coleção e environment Postman |

## Stack

| Tecnologia | Uso |
|------------|-----|
| Java 21 | Runtime |
| Spring Boot 3.4 | Framework |
| Gradle | Build |
| H2 (perfil `local`) / PostgreSQL | Persistência |
| Flyway | Migrations `V1`–`V4` |
| Spring Data JPA + Specification | Queries dinâmicas |
| MapStruct + Lombok | Mapeamento DTO ↔ entidade |
| JWT | Token seller + token API client (escopos) |
| OpenAPI Generator | Contrato e interfaces `*Api` |
| React + Vite | Frontend (`../frontend`) |
| Cypress | E2E API (`quality_tests/cypress`) |

## Modelo de domínio (resumo)

- **Catálogo** e **produto** são independentes; a associação é N:N em `catalog_product` (estilo Magento 2.x).
- **Produto** não exige catálogo na criação; vínculo pode ser feito depois via API ou CSV.
- **Perguntas** permitem várias respostas do seller e mensagens do comprador; `POST .../resolve` encerra as OPEN do pedido.
- **API client**: credenciais com escopo (`BUYER_MESSAGING`) para integrações externas (mensagens do comprador).

Diagrama completo: [database-uml.md](database-uml.md).

## Subir o backend (H2 — recomendado)

Sem Docker; banco em memória recriado a cada start:

```bash
cd backend
./gradlew bootRun --args="--spring.profiles.active=local"
```

Windows:

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=local"
```

| Recurso | URL |
|---------|-----|
| API | http://localhost:8080/api/v1 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| H2 Console | http://localhost:8080/h2-console |
| Health | http://localhost:8080/actuator/health |

**H2 Console:** JDBC `jdbc:h2:mem:seller_dashboard`, usuário `sa`, senha vazia.

### PostgreSQL (opcional)

```bash
docker compose up -d
./gradlew bootRun
```

Credenciais padrão: `seller` / `seller`, database `seller_dashboard`.

## Subir o frontend

```bash
cd frontend
npm install
npm run dev
```

UI: http://localhost:5173 — proxy `/api` → `http://localhost:8080`.

## Autenticação

### Login seller (admin)

| Usuário | Senha | sellerId |
|---------|-------|----------|
| seller1 | changeme | 1001 |
| seller2 | changeme | 1002 |

```http
POST /api/v1/auth/login
Content-Type: application/json

{"username":"seller1","password":"changeme"}
```

Resposta: `accessToken`, `sellerId`, `expiresIn`. Use `Authorization: Bearer <token>` nas demais rotas.

### Token de API client (integração)

```http
POST /api/v1/auth/token
Content-Type: application/json

{"clientKey":"sk_demo_buyer_msg","clientSecret":"client-secret-demo"}
```

Escopo atual `BUYER_MESSAGING`: permite `POST /questions/{id}/buyer-messages` e `GET /orders/{id}/questions`.

Fluxos detalhados: [sequence-diagrams.md](sequence-diagrams.md).

## Endpoints principais

### Auth e segurança

| Método | Path | Descrição |
|--------|------|-----------|
| POST | `/auth/login` | Login seller |
| POST | `/auth/token` | Token de API client |
| GET | `/security/clients` | Listar clients (só token seller) |
| POST | `/security/clients` | Criar client |
| DELETE | `/security/clients/{clientId}` | Remover client |

### Catálogos e produtos

| Método | Path | Descrição |
|--------|------|-----------|
| GET/POST | `/catalogs` | Listar / criar catálogo |
| GET/PUT/DELETE | `/catalogs/{id}` | Detalhe / atualizar / excluir |
| POST | `/catalogs/import` | Import CSV (`name`, `status`) |
| GET | `/catalogs/{id}/products` | Produtos do catálogo (`size` ≤ 100) |
| POST | `/catalogs/{id}/products` | Associar `{ "productIds": [1,2] }` |
| DELETE | `/catalogs/{id}/products/{productId}` | Desassociar |
| GET/POST | `/products` | Listar / criar produto (sem catálogo obrigatório) |
| GET/PUT/DELETE | `/products/{id}` | Detalhe / atualizar / excluir |
| POST | `/products/import` | Import CSV (`sku`, `name`, `price`, …) |

### Pedidos e perguntas

| Método | Path | Descrição |
|--------|------|-----------|
| GET | `/orders` | Listar (`sort=createdAt,desc`) |
| GET | `/orders/{id}` | Detalhe do pedido |
| GET/POST | `/orders/{id}/questions` | Listar / criar pergunta |
| POST | `/orders/{id}/questions/resolve` | Resolver perguntas OPEN do pedido |
| GET | `/questions/open` | Perguntas abertas por prioridade |
| POST | `/questions/{id}/answers` | Resposta do seller (permanece OPEN) |
| POST | `/questions/{id}/buyer-messages` | Mensagem do comprador |

## Prioridade de perguntas (OPEN)

| problemType | Prioridade |
|-------------|------------|
| PAYMENT_ISSUE | 1 |
| WRONG_ITEM | 2 |
| OVERCHARGE | 3 |
| PRODUCT_NOT_FOUND | 4 |
| OUT_OF_STOCK | 5 |
| OTHER | 6 |

## Migrations (Flyway)

| Versão | Arquivo | Conteúdo |
|--------|---------|----------|
| V1 | `V1__schema.sql` | Schema completo (incl. `catalog_product`, `api_client`) |
| V2 | `V2__seed.sql` | Dados demo (sellers, catálogos, produtos, pedidos) |
| V3 | `V3__question_conversation_history.sql` | Múltiplas respostas, `resolved_at` |
| V4 | `V4__buyer_conversation_messages.sql` | Tabela `buyer_message` |

## Testes

```bash
./gradlew test
```

Cypress (API rodando em `localhost:8080`):

```bash
cd quality_tests/cypress
npm install
npm run cy:run
```

## Postman

Importe em **backend/docs/postman/**:

- `Seller-Dashboard.postman_collection.json`
- `Seller-Dashboard.postman_environment.json`

Execute **Login (seller)** antes das demais requisições.

## Estrutura do código

```
src/main/java/com/hackerrank/challenge/
  controller/     # Implementam *Api geradas + ImportController
  service/
  repository/
  specification/
  mapper/
  model/          # Entidades JPA + DTOs OpenAPI
  model/enums/
  security/       # JWT, principals, filtros
  handler/        # Erros padronizados (ErrorResponse)
src/main/resources/
  openapi/seller-dashboard-api.yaml
  db/migration/
  application.yml
  application-local.yml
```

Serviço **isolado** (sem dependência de libs Experian externas).
