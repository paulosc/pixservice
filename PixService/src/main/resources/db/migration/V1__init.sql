-- =====================================================
-- EXTENSÕES
-- =====================================================
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE DATABASE pix_service;

-- =====================================================
-- TABELA: wallets
-- =====================================================
CREATE TABLE wallets (
    id UUID PRIMARY KEY,
    owner_id UUID NOT NULL,
    balance NUMERIC(19,2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

-- Um usuário só pode ter uma wallet
CREATE UNIQUE INDEX uk_wallet_owner
    ON wallets(owner_id);

-- Pix Key única
CREATE UNIQUE INDEX uk_wallet_pix_key
    ON wallets(pix_key)
    WHERE pix_key IS NOT NULL;

-- =====================================================
-- TABELA: ledger_entries
-- =====================================================
CREATE TABLE ledger_entries (
    id UUID PRIMARY KEY,
    wallet_id UUID NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    type VARCHAR(30) NOT NULL,
    reference_id VARCHAR(100),
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL
);

-- Índices para leitura de saldo
CREATE INDEX idx_ledger_wallet
    ON ledger_entries(wallet_id);

CREATE INDEX idx_ledger_wallet_occurred
    ON ledger_entries(wallet_id, occurred_at);

-- Integridade referencial
ALTER TABLE ledger_entries
    ADD CONSTRAINT fk_ledger_wallet
    FOREIGN KEY (wallet_id)
    REFERENCES wallets(id);

-- Ledger não aceita valor zero
ALTER TABLE ledger_entries
    ADD CONSTRAINT chk_ledger_amount_non_zero
    CHECK (amount <> 0);

-- =====================================================
-- TABELA: pix_transfers
-- =====================================================
CREATE TABLE pix_transfers (
    id UUID PRIMARY KEY,
    from_wallet_id UUID NOT NULL,
    to_wallet_id UUID,
    to_pix_key VARCHAR(140) NOT NULL,
    end_to_end_id UUID NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL
);

-- EndToEndId garante idempotência
CREATE UNIQUE INDEX uk_pix_end_to_end
    ON pix_transfers(end_to_end_id);

-- Índices operacionais
CREATE INDEX idx_pix_from_wallet
    ON pix_transfers(from_wallet_id);

CREATE INDEX idx_pix_to_wallet
    ON pix_transfers(to_wallet_id);

CREATE INDEX idx_pix_status
    ON pix_transfers(status);

-- Integridade referencial
ALTER TABLE pix_transfers
    ADD CONSTRAINT fk_pix_from_wallet
    FOREIGN KEY (from_wallet_id)
    REFERENCES wallets(id);

ALTER TABLE pix_transfers
    ADD CONSTRAINT fk_pix_to_wallet
    FOREIGN KEY (to_wallet_id)
    REFERENCES wallets(id);

-- =====================================================
-- BOAS PRÁTICAS
-- =====================================================

-- Evita valores negativos inválidos em Pix
ALTER TABLE pix_transfers
    ADD CONSTRAINT chk_pix_amount_positive
    CHECK (amount > 0);

CREATE TABLE IF NOT EXISTS idempotency_keys (
    id UUID PRIMARY KEY,
    scope VARCHAR(100) NOT NULL,
    key VARCHAR(255) NOT NULL,
    response TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_idempotency_scope_key UNIQUE (scope, key)
);

CREATE INDEX IF NOT EXISTS idx_idempotency_scope ON idempotency_keys(scope);
CREATE INDEX IF NOT EXISTS idx_idempotency_created_at ON idempotency_keys(created_at);


ALTER TABLE wallets
    ADD COLUMN IF NOT EXISTS owner_pix_key VARCHAR(140);

-- se já existirem registros, popular antes de travar NOT NULL
UPDATE wallets
SET owner_pix_key = owner_id::text
WHERE owner_pix_key IS NULL;

ALTER TABLE wallets
    ALTER COLUMN owner_pix_key SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uk_wallet_owner_pix_key
    ON wallets(owner_pix_key);

-- =====================================================
-- FIM
-- =====================================================
