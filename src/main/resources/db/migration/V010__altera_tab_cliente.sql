ALTER TABLE tab_cliente ADD COLUMN seq_cliente INTEGER;

-- Cria uma tabela de sequência por tenant
CREATE TABLE IF NOT EXISTS tab_seq_tenant (
    tenant_id   UUID        NOT NULL REFERENCES tab_tenant(id),
    entidade    VARCHAR(50) NOT NULL,  -- 'cliente', 'venda', etc
    ultimo_seq  INTEGER     NOT NULL DEFAULT 0,

    PRIMARY KEY (tenant_id, entidade)
);

-- Função que incrementa e retorna o próximo número
CREATE OR REPLACE FUNCTION sp_proximo_seq(p_tenant_id UUID, p_entidade VARCHAR)
RETURNS INTEGER AS $$
DECLARE
    v_seq INTEGER;
BEGIN
    INSERT INTO tab_seq_tenant (tenant_id, entidade, ultimo_seq)
    VALUES (p_tenant_id, p_entidade, 1)
    ON CONFLICT (tenant_id, entidade)
    DO UPDATE SET ultimo_seq = tab_seq_tenant.ultimo_seq + 1
    RETURNING ultimo_seq INTO v_seq;

    RETURN v_seq;
END;
$$ LANGUAGE plpgsql;