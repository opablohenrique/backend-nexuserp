-- =====================================================
-- PAIS
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_pais (
    id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    des_nome  VARCHAR(100) NOT NULL,
    des_sigla CHAR(2)      NOT NULL UNIQUE
);

-- =====================================================
-- ESTADO
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_estado (
    id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    id_pais   UUID NOT NULL REFERENCES tab_pais(id),
    des_nome  VARCHAR(100) NOT NULL,
    des_sigla CHAR(2)      NOT NULL UNIQUE
);

-- =====================================================
-- CIDADE
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_cidade (
    id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    id_estado UUID NOT NULL REFERENCES tab_estado(id),
    des_nome  VARCHAR(100) NOT NULL,
    cod_ibge  VARCHAR(8)   NOT NULL UNIQUE
);

CREATE INDEX idx_cidade_estado ON tab_cidade(id_estado);
CREATE INDEX idx_cidade_ibge   ON tab_cidade(cod_ibge);
-- =====================================================
-- CLIENTE
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_cliente (
    id            UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id     UUID        NOT NULL REFERENCES tab_tenant(id),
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

CREATE INDEX idx_cliente_tenant    ON tab_cliente(tenant_id);
CREATE INDEX idx_cliente_nome      ON tab_cliente(tenant_id, des_razao_social);
CREATE INDEX idx_cliente_cpf_cnpj  ON tab_cliente(tenant_id, des_cpf_cnpj);
CREATE INDEX idx_cliente_ativo     ON tab_cliente(tenant_id, ind_ativo);

ALTER TABLE tab_cliente ENABLE ROW LEVEL SECURITY;

CREATE POLICY cliente_tenant_isolation ON tab_cliente
    USING (tenant_id::text = current_setting('app.tenant_id', true));
