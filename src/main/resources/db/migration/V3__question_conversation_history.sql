ALTER TABLE buyer_question ADD COLUMN resolved_at TIMESTAMP;

UPDATE buyer_question
SET resolved_at = answered_at
WHERE status = 'RESOLVED' AND answered_at IS NOT NULL;

CREATE TABLE seller_answer_v2 (
    id          BIGSERIAL PRIMARY KEY,
    question_id BIGINT       NOT NULL REFERENCES buyer_question (id),
    seller_id   BIGINT       NOT NULL,
    text        TEXT         NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO seller_answer_v2 (id, question_id, seller_id, text, created_at)
SELECT id, question_id, seller_id, text, created_at FROM seller_answer;

DROP TABLE seller_answer;

ALTER TABLE seller_answer_v2 RENAME TO seller_answer;

CREATE INDEX idx_seller_answer_question_id ON seller_answer (question_id);
