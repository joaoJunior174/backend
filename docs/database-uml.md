# Modelo de dados (UML / ER)

Diagrama entidade-relacionamento do schema Flyway (V1 + V3 + V4). Visualize no GitHub, VS Code (extensão Mermaid) ou [mermaid.live](https://mermaid.live).

```mermaid
erDiagram
    seller_account {
        bigint id PK
        bigint seller_id UK
        varchar username UK
        varchar password_hash
        boolean active
        timestamp created_at
    }

    catalog {
        bigint id PK
        bigint seller_id
        varchar name
        varchar status
        timestamp created_at
        timestamp updated_at
    }

    product {
        bigint id PK
        bigint seller_id
        varchar sku
        varchar name
        text description
        numeric price
        varchar status
        timestamp created_at
        timestamp updated_at
    }

    catalog_product {
        bigint catalog_id PK,FK
        bigint product_id PK,FK
    }

    api_client {
        bigint id PK
        bigint seller_id
        varchar name
        varchar client_key UK
        varchar client_secret_hash
        varchar scopes
        boolean active
        timestamp created_at
    }

    sales_order {
        bigint entity_id PK
        varchar increment_id UK
        bigint seller_id
        varchar customer_email
        varchar customer_firstname
        varchar customer_lastname
        varchar state
        varchar status
        numeric grand_total
        timestamp created_at
        timestamp updated_at
    }

    sales_order_item {
        bigint item_id PK
        bigint order_id FK
        bigint product_id
        varchar sku
        varchar name
        numeric qty_ordered
        numeric price
        numeric row_total
    }

    buyer_question {
        bigint id PK
        bigint order_id FK
        bigint product_id
        varchar buyer_id
        text text
        varchar problem_type
        varchar status
        timestamp created_at
        timestamp answered_at
        timestamp resolved_at
    }

    seller_answer {
        bigint id PK
        bigint question_id FK
        bigint seller_id
        text text
        timestamp created_at
    }

    buyer_message {
        bigint id PK
        bigint question_id FK
        varchar buyer_id
        text text
        timestamp created_at
    }

    seller_account ||--o{ catalog : "seller_id (lógico)"
    seller_account ||--o{ product : "seller_id (lógico)"
    seller_account ||--o{ api_client : "seller_id (lógico)"
    seller_account ||--o{ sales_order : "seller_id (lógico)"

    catalog ||--o{ catalog_product : "catalog_id"
    product ||--o{ catalog_product : "product_id"

    sales_order ||--|{ sales_order_item : "order_id"
    sales_order ||--o{ buyer_question : "order_id"
    buyer_question ||--o{ seller_answer : "question_id"
    buyer_question ||--o{ buyer_message : "question_id"
```

## Notas de modelagem

### Catálogo ↔ Produto (N:N)

- Tabela de junção: `catalog_product` (PK composta).
- Produto pode existir sem catálogo; catálogo pode existir sem produtos.
- `ON DELETE CASCADE` na junção quando catálogo ou produto é removido.

### Multi-tenant por seller

- `seller_id` em `catalog`, `product`, `sales_order`, `api_client` filtra dados por lojista.
- `seller_account.seller_id` é o identificador de negócio; `id` é surrogate da conta de login.

### Perguntas e conversa

- `buyer_question.status`: `OPEN` | `RESOLVED`.
- `seller_answer`: várias respostas por pergunta (sem UNIQUE em `question_id`).
- `buyer_message`: mensagens adicionais do comprador na thread.
- `resolved_at`: preenchido ao resolver; `POST /orders/{id}/questions/resolve`.

### API client

- `scopes`: CSV de escopos (ex.: `BUYER_MESSAGING`).
- `client_secret_hash`: BCrypt; segredo exibido apenas na criação.

### Pedidos (Magento-like)

- `sales_order.entity_id`: PK interna; `increment_id` é o número visível (#100000001).
- `sales_order_item.product_id`: referência lógica (sem FK obrigatória a `product`).

## Status e enums (aplicação)

| Tabela / campo | Valores |
|----------------|---------|
| `catalog.status` | ENABLED, DISABLED |
| `product.status` | ENABLED, DISABLED |
| `buyer_question.status` | OPEN, RESOLVED |
| `buyer_question.problem_type` | PAYMENT_ISSUE, WRONG_ITEM, … |
| `sales_order.state` | new, pending_payment, processing, complete, … |
| `api_client.scopes` | BUYER_MESSAGING (extensível) |
