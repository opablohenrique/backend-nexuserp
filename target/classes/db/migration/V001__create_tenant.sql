-- =====================================================
-- TENANT — empresas cadastradas no SaaS
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_tenant (
    id               UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    des_nome         VARCHAR(200) NOT NULL,
    des_slug         VARCHAR(100) NOT NULL UNIQUE,
    des_cnpj         VARCHAR(18),
    des_email        VARCHAR(255),
    tip_plano        VARCHAR(50)  NOT NULL DEFAULT 'BASICO' CHECK (tip_plano IN ('BASICO', 'PROFISSIONAL', 'ENTERPRISE')),
    ind_ativo        BOOLEAN      NOT NULL DEFAULT true,
    dta_criado_em    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    dta_atualizado_em TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_tenant_slug  ON tab_tenant(des_slug);
CREATE INDEX idx_tenant_ativo ON tab_tenant(ind_ativo);

COMMENT ON TABLE  tab_tenant           IS 'Empresas (tenants) do SaaS';
COMMENT ON COLUMN tab_tenant.des_slug      IS 'Identificador amigável para URLs e subdomínios';
COMMENT ON COLUMN tab_tenant.tip_plano     IS 'BASICO | PROFISSIONAL | ENTERPRISE';
