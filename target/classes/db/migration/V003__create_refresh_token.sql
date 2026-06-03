-- =====================================================
-- REFRESH_TOKEN — controle de sessão
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_refresh_token (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id      UUID        NOT NULL REFERENCES tab_usuario(id),
    tenant_id       UUID        NOT NULL REFERENCES tab_tenant(id),
    des_token_hash  VARCHAR(500) NOT NULL UNIQUE,
    dta_expires_at  TIMESTAMPTZ  NOT NULL,
    dta_revogado_em TIMESTAMPTZ,
    des_ip          INET,
    des_user_agent  TEXT,
    dta_criado_em   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_refresh_token_hash    ON tab_refresh_token(des_token_hash);
CREATE INDEX idx_refresh_token_usuario ON tab_refresh_token(usuario_id);
CREATE INDEX idx_refresh_token_expires ON tab_refresh_token(dta_expires_at);
