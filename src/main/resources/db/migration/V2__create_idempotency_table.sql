CREATE TABLE idempotency_keys (
    key_id VARCHAR(255) PRIMARY KEY,
    response_status INT NOT NULL,
    response_body TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
