-- login: seller1 / changeme  |  seller2 / changeme
INSERT INTO seller_account (seller_id, username, password_hash, active) VALUES
(1001, 'seller1', '$2b$10$8Rdg3GC.NAbPx2WwJTLg4u.PkMyNLILMekQ3xxuuln2pJq3CvXwrS', TRUE),
(1002, 'seller2', '$2b$10$8Rdg3GC.NAbPx2WwJTLg4u.PkMyNLILMekQ3xxuuln2pJq3CvXwrS', TRUE);

INSERT INTO catalog (seller_id, name, status) VALUES
(1001, 'Eletrônicos', 'ENABLED'),
(1001, 'Acessórios', 'ENABLED'),
(1002, 'Moda', 'ENABLED');

INSERT INTO product (seller_id, sku, name, description, price, status) VALUES
(1001, 'SKU-PHONE-01', 'Smartphone X', 'Smartphone 128GB', 1999.90, 'ENABLED'),
(1001, 'SKU-TAB-01', 'Tablet Pro', 'Tablet 10 polegadas', 2499.00, 'ENABLED'),
(1001, 'SKU-CASE-01', 'Capa Protetora', 'Capa silicone', 49.90, 'ENABLED'),
(1002, 'SKU-SHIRT-01', 'Camiseta Básica', 'Camiseta algodão', 79.90, 'ENABLED'),
(1001, 'SKU-STANDALONE', 'Produto Avulso', 'Sem catálogo inicial', 99.00, 'ENABLED');

INSERT INTO catalog_product (catalog_id, product_id) VALUES
(1, 1),
(1, 2),
(2, 3),
(3, 4);

INSERT INTO api_client (seller_id, name, client_key, client_secret_hash, scopes, active) VALUES
(1001, 'Buyer Messaging Integration', 'sk_demo_buyer_msg', '$2b$10$8Rdg3GC.NAbPx2WwJTLg4u.PkMyNLILMekQ3xxuuln2pJq3CvXwrS', 'BUYER_MESSAGING', TRUE);

INSERT INTO sales_order (increment_id, seller_id, customer_email, customer_firstname, customer_lastname, state, status, grand_total, created_at, updated_at) VALUES
('100000001', 1001, 'buyer1@example.com', 'Ana', 'Silva', 'processing', 'processing', 2049.80, TIMESTAMP '2025-05-19 10:00:00', TIMESTAMP '2025-05-22 10:00:00'),
('100000002', 1001, 'buyer2@example.com', 'Bruno', 'Costa', 'complete', 'complete', 49.90, TIMESTAMP '2025-05-14 10:00:00', TIMESTAMP '2025-05-16 10:00:00'),
('100000003', 1001, 'buyer3@example.com', 'Carla', 'Mendes', 'new', 'pending', 2499.00, TIMESTAMP '2025-05-23 10:00:00', CURRENT_TIMESTAMP),
('100000004', 1002, 'buyer4@example.com', 'Diego', 'Lima', 'processing', 'processing', 79.90, TIMESTAMP '2025-05-21 10:00:00', CURRENT_TIMESTAMP);

INSERT INTO sales_order_item (order_id, product_id, sku, name, qty_ordered, price, row_total) VALUES
(1, 1, 'SKU-PHONE-01', 'Smartphone X', 1, 1999.90, 1999.90),
(1, 3, 'SKU-CASE-01', 'Capa Protetora', 1, 49.90, 49.90),
(2, 3, 'SKU-CASE-01', 'Capa Protetora', 1, 49.90, 49.90),
(3, 2, 'SKU-TAB-01', 'Tablet Pro', 1, 2499.00, 2499.00),
(4, 4, 'SKU-SHIRT-01', 'Camiseta Básica', 1, 79.90, 79.90);

INSERT INTO buyer_question (order_id, product_id, buyer_id, text, problem_type, status, created_at, answered_at) VALUES
(1, 1, 'buyer-001', 'Pagamento não confirmado no cartão', 'PAYMENT_ISSUE', 'OPEN', TIMESTAMP '2025-05-22 09:00:00', NULL),
(1, 3, 'buyer-001', 'Recebi capa de modelo errado', 'WRONG_ITEM', 'OPEN', TIMESTAMP '2025-05-23 09:00:00', NULL),
(2, 3, 'buyer-002', 'Cobrança duplicada na fatura', 'OVERCHARGE', 'RESOLVED', TIMESTAMP '2025-05-15 09:00:00', TIMESTAMP '2025-05-16 09:00:00'),
(3, 2, 'buyer-003', 'Produto não aparece no rastreio', 'PRODUCT_NOT_FOUND', 'OPEN', TIMESTAMP '2025-05-23 18:00:00', NULL),
(4, 4, 'buyer-004', 'Item fora de estoque após compra', 'OUT_OF_STOCK', 'OPEN', TIMESTAMP '2025-05-24 08:00:00', NULL);

INSERT INTO seller_answer (question_id, seller_id, text, created_at) VALUES
(3, 1001, 'Estorno parcial processado em até 5 dias úteis.', TIMESTAMP '2025-05-16 09:00:00');
