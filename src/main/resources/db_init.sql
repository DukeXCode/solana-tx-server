CREATE TABLE payment_session
(
    reference   VARCHAR PRIMARY KEY,
    amount      DECIMAL(30, 10) NOT NULL,
    merchant_id VARCHAR         NOT NULL,
    status      VARCHAR         NOT NULL,
    created_at  TIMESTAMP       NOT NULL,
    updated_at  TIMESTAMP       NOT NULL
);
