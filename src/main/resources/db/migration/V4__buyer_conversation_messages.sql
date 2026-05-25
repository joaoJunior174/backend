CREATE TABLE buyer_message (
    id          BIGSERIAL PRIMARY KEY,
    question_id BIGINT       NOT NULL REFERENCES buyer_question (id),
    buyer_id    VARCHAR(64)  NOT NULL,
    text        TEXT         NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_buyer_message_question_id ON buyer_message (question_id);

INSERT INTO buyer_message (question_id, buyer_id, text, created_at)
VALUES (
    1,
    'buyer-001',
    'Ainda não apareceu estorno no extrato, podem verificar?',
    TIMESTAMP '2025-05-23 14:00:00'
);
