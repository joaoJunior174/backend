# Diagramas de sequência

Fluxos principais da API. Renderize com Mermaid (VS Code, GitHub ou [mermaid.live](https://mermaid.live)).

---

## 1. Login do seller (painel admin)

```mermaid
sequenceDiagram
    autonumber
    actor User as Usuário (browser)
    participant FE as Frontend
    participant API as Seller Dashboard API
    participant Auth as AuthService
    participant DB as H2 / PostgreSQL

    User->>FE: username + password
    FE->>API: POST /api/v1/auth/login
    API->>Auth: authenticate
    Auth->>DB: seller_account (username)
    DB-->>Auth: password_hash
    Auth->>Auth: BCrypt verify
    Auth->>Auth: JwtService.generateSellerToken
    Auth-->>API: LoginResponse (accessToken, sellerId)
    API-->>FE: 200 JSON
    FE->>FE: localStorage accessToken
    FE-->>User: Dashboard
```

---

## 2. Associar produtos ao catálogo

```mermaid
sequenceDiagram
    autonumber
    actor User as Usuário
    participant FE as CatalogProductsPage
    participant API as API
    participant JWT as JwtAuthenticationFilter
    participant AuthZ as PostAuthenticationAuthorizationFilter
    participant Cat as CatalogService
    participant Prd as ProductService
    participant DB as Banco

    User->>FE: Seleciona produtos + Associar
    FE->>API: GET /products?page=0&size=100 (Bearer)
    API->>JWT: valida token → SellerPrincipal
    JWT->>AuthZ: seller → OK
    API->>Prd: list
    Prd->>DB: product
    DB-->>FE: lista de produtos

    FE->>API: POST /catalogs/{catalogId}/products<br/>{ productIds: [5, 2] }
    API->>JWT: valida token
    API->>Prd: assignToCatalog
    Prd->>Cat: findOwned(catalogId)
    Cat->>DB: catalog
    loop cada productId
        Prd->>Prd: findOwned(product)
        Prd->>DB: exists catalog_product?
        alt não existe vínculo
            Prd->>DB: INSERT catalog_product
        end
    end
    API-->>FE: 204 No Content
    FE->>API: GET /catalogs/{id}/products
    API-->>FE: produtos do catálogo
```

---

## 3. Criar produto e vincular depois (Magento-style)

```mermaid
sequenceDiagram
    autonumber
    actor User as Usuário
    participant FE as Frontend
    participant API as API
    participant Prd as ProductService
    participant DB as Banco

    User->>FE: Novo produto (sem catálogo)
    FE->>API: POST /products { sku, name, price, status }
    API->>Prd: create
    Prd->>DB: INSERT product
    API-->>FE: 201 ProductResponse (catalogIds: [])

    Note over User,DB: Mais tarde, na tela do catálogo

    User->>FE: Associar ao catálogo X
    FE->>API: POST /catalogs/X/products { productIds: [id] }
    API->>Prd: assignToCatalog
    Prd->>DB: INSERT catalog_product
    API-->>FE: 204
```

---

## 4. Pergunta, respostas e resolução

```mermaid
sequenceDiagram
    autonumber
    actor Buyer as Comprador / integração
    actor Seller as Seller (painel)
    participant API as API
    participant Q as QuestionService
    participant DB as Banco

    Seller->>API: POST /orders/{orderId}/questions
    API->>Q: create
    Q->>DB: INSERT buyer_question (OPEN)
    API-->>Seller: 201 QuestionResponse

    Seller->>API: POST /questions/{id}/answers { text }
    API->>Q: answer
    Q->>DB: INSERT seller_answer
    Note over Q,DB: status permanece OPEN

    Buyer->>API: POST /questions/{id}/buyer-messages<br/>(token API client ou seller)
    API->>Q: addBuyerMessage
    Q->>DB: INSERT buyer_message

    Seller->>API: POST /orders/{orderId}/questions/resolve
    API->>Q: resolveByOrder
    Q->>DB: UPDATE buyer_question SET status=RESOLVED, resolved_at
    API-->>Seller: 200 ResolveOrderQuestionsResponse
```

---

## 5. Token de API client (integração externa)

```mermaid
sequenceDiagram
    autonumber
    actor Ext as Serviço externo
    participant API as API
    participant Auth as ClientAuthService
    participant DB as Banco

    Ext->>API: POST /auth/token<br/>{ clientKey, clientSecret }
    Note over API: Sem Bearer (rota pública)
    API->>Auth: issueToken
    Auth->>DB: api_client (client_key, active)
    Auth->>Auth: BCrypt verify secret
    Auth->>Auth: JwtService.generateApiClientToken(scopes)
    API-->>Ext: 200 { accessToken, scopes, expiresIn }

    Ext->>API: POST /questions/1/buyer-messages<br/>Authorization: Bearer (API_CLIENT)
    API->>API: JwtFilter → ApiClientPrincipal
    API->>API: PostAuthenticationAuthorizationFilter<br/>escopo BUYER_MESSAGING → OK
    API->>DB: INSERT buyer_message
    API-->>Ext: 201

    Ext->>API: GET /catalogs (mesmo token)
    API->>API: PostAuthenticationAuthorizationFilter
    Note over API: API client → 403<br/>rota não permitida
    API-->>Ext: 403 ACCESS_DENIED
```

---

## 6. Importação CSV em massa

```mermaid
sequenceDiagram
    autonumber
    actor User as Usuário
    participant FE as Frontend
    participant API as ImportController
    participant Bulk as BulkImportService
    participant DB as Banco

    User->>FE: Seleciona arquivo .csv
    FE->>API: POST /products/import<br/>multipart file (Bearer seller)
    API->>Bulk: importProducts(sellerId, file)
    loop cada linha CSV
        Bulk->>DB: findBySellerIdAndSku / save product
        opt catalog_ids preenchido
            Bulk->>DB: INSERT catalog_product se ausente
        end
    end
    API-->>FE: 200 { created, updated, skipped, errors[] }
```

---

## Segurança (visão simplificada)

```mermaid
sequenceDiagram
    participant Req as HTTP Request
    participant JWT as JwtAuthenticationFilter
    participant AuthZ as PostAuthenticationAuthorizationFilter
    participant Ctrl as Controller

    Req->>JWT: Authorization: Bearer ?
    alt rota pública (/auth/*, swagger, actuator)
        JWT->>Ctrl: segue chain
    else sem Bearer
        JWT->>Ctrl: segue (entry point 401 depois)
    else Bearer inválido
        JWT-->>Req: 401 JSON
    else Bearer válido
        JWT->>JWT: parsePrincipal → Seller ou ApiClient
        JWT->>AuthZ: SecurityContext preenchido
        alt principal = ApiClient e rota não permitida
            AuthZ-->>Req: 403 JSON
        else rota /security/* e não é seller
            AuthZ-->>Req: 403 JSON
        else OK
            AuthZ->>Ctrl: invoke
        end
    end
```
