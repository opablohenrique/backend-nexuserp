-- =====================================================
-- Marca
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_marca (
    id            UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id     UUID        NOT NULL REFERENCES tab_tenant(id),
    seq_marca                 INTEGER,
    des_marca                 VARCHAR(255) NOT NULL,
    ind_ativo                 BOOLEAN      NOT NULL DEFAULT true,
    dta_criado_em             TIMESTAMPTZ  NOT NULL DEFAULT now(),
    dta_atualizado_em         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    dta_deletado_em           TIMESTAMPTZ
);

CREATE INDEX idx_marca_tenant    ON tab_marca(tenant_id);
CREATE INDEX idx_marca_nome      ON tab_marca(tenant_id, des_marca);
CREATE INDEX idx_marca_ativo     ON tab_marca(tenant_id, ind_ativo);

ALTER TABLE tab_marca ENABLE ROW LEVEL SECURITY;

CREATE POLICY marca_tenant_isolation ON tab_marca
    USING (tenant_id::text = current_setting('app.tenant_id', true));
