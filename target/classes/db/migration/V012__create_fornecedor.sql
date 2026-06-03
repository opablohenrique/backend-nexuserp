-- =====================================================
-- CLIENTE
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_fornecedor (
    id            UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id     UUID        NOT NULL REFERENCES tab_tenant(id),
    seq_fornecedor            INTEGER,
    des_razao_social          VARCHAR(60) NOT NULL,
    nom_fantasia              VARCHAR(60) NOT NULL,
    des_cpf_cnpj              VARCHAR(18),
    des_email                 VARCHAR(255),
    des_telefone              VARCHAR(20),
    des_cep                   VARCHAR(9),
    des_logradouro            VARCHAR(255),
    des_numero                VARCHAR(20),
    des_complemento           VARCHAR(100),
    des_bairro                VARCHAR(100),
    cidade_id                 UUID REFERENCES tab_cidade(id),
    ind_ativo                 BOOLEAN      NOT NULL DEFAULT true,
    dta_criado_em             TIMESTAMPTZ  NOT NULL DEFAULT now(),
    dta_atualizado_em         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    dta_deletado_em           TIMESTAMPTZ
);

CREATE INDEX idx_fornecedor_tenant    ON tab_fornecedor(tenant_id);
CREATE INDEX idx_fornecedor_nome      ON tab_fornecedor(tenant_id, des_razao_social);
CREATE INDEX idx_fornecedor_cpf_cnpj  ON tab_fornecedor(tenant_id, des_cpf_cnpj);
CREATE INDEX idx_fornecedor_ativo     ON tab_fornecedor(tenant_id, ind_ativo);

ALTER TABLE tab_fornecedor ENABLE ROW LEVEL SECURITY;

CREATE POLICY fornecedor_tenant_isolation ON tab_fornecedor
    USING (tenant_id::text = current_setting('app.tenant_id', true));
