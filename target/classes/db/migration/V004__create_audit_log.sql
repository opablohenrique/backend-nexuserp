-- =====================================================
-- AUDIT_LOG — log imutável de operações
-- Nunca recebe UPDATE ou DELETE
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_audit_log (
    id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id           UUID        NOT NULL,
    usuario_id          UUID,
    des_usuario_email   VARCHAR(255),
    des_acao            VARCHAR(100) NOT NULL,
    des_entidade        VARCHAR(100) NOT NULL,
    entidade_id         UUID,
    valores_antes       JSONB,
    valores_depois      JSONB,
    des_ip              INET,
    des_user_agent      TEXT,
    dta_criado_em       TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_log_tenant    ON tab_audit_log(tenant_id);
CREATE INDEX idx_audit_log_criado_em ON tab_audit_log(dta_criado_em DESC);
CREATE INDEX idx_audit_log_entidade  ON tab_audit_log(des_entidade, entidade_id);
CREATE INDEX idx_audit_log_usuario   ON tab_audit_log(usuario_id);

-- RLS no audit_log: cada tenant só vê seus próprios registros
ALTER TABLE tab_audit_log ENABLE ROW LEVEL SECURITY;

CREATE POLICY audit_log_tenant_isolation ON tab_audit_log
    USING (tenant_id::text = current_setting('app.tenant_id', true));
