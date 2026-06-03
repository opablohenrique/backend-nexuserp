-- =====================================================
-- SISTEMA — Sistema a qual as permissões estão vinculadas
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_sistema(
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    des_sistema     VARCHAR(255) NOT NULL
);

-- =====================================================
-- MODULO — Modulo a qual as permissões estão vinculadas
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_modulo(
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sistema_id      UUID REFERENCES tab_sistema(id) NOT NULL,
    des_modulo      VARCHAR(255) NOT NULL
);

-- =====================================================
-- TELA — Tela a qual as permissões estão vinculadas
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_tela(
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    modulo_id       UUID REFERENCES tab_modulo(id) NOT NULL,
    des_tela        VARCHAR(255) NOT NULL
);

-- =====================================================
-- PERMISSAO
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_permissao(
    id                 SERIAL PRIMARY KEY,
    tela_id            UUID REFERENCES tab_tela(id) NOT NULL,
    des_permissao      VARCHAR(255) NOT NULL
);

-- =====================================================
-- USUARIO — identidade de autenticação
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_usuario (
    id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    des_nome            VARCHAR(200) NOT NULL,
    des_email           VARCHAR(255) NOT NULL UNIQUE,
    des_senha_hash      VARCHAR(255) NOT NULL,
    ind_ativo           BOOLEAN      NOT NULL DEFAULT true,
    ind_primeiro_acesso BOOLEAN      NOT NULL DEFAULT true,
    dta_criado_em       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    dta_atualizado_em   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_usuario_email ON tab_usuario(des_email);

-- =====================================================
-- TENANT_USUARIO — vínculo usuário <-> empresa
-- Um usuário pode ter acesso a múltiplas empresas
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_tenant_usuario (
    id         UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id  UUID            NOT NULL REFERENCES tab_tenant(id),
    usuario_id UUID            NOT NULL REFERENCES tab_usuario(id),
    ind_ativo      BOOLEAN     NOT NULL DEFAULT true,
    dta_criado_em  TIMESTAMPTZ NOT NULL DEFAULT now(),

    UNIQUE (tenant_id, usuario_id)
);

CREATE INDEX idx_tenant_usuario_tenant   ON tab_tenant_usuario(tenant_id);
CREATE INDEX idx_tenant_usuario_usuario  ON tab_tenant_usuario(usuario_id);

-- =====================================================
-- USUARIO_PERMISSAO — vínculo usuário <-> permissao
-- =====================================================
CREATE TABLE IF NOT EXISTS tab_usuario_permissao (
    id            UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    permissao_id  INT             NOT NULL REFERENCES tab_permissao(id),
    usuario_id    UUID            NOT NULL REFERENCES tab_usuario(id),
    dta_criado_em TIMESTAMPTZ     NOT NULL DEFAULT now(),

    UNIQUE (permissao_id, usuario_id)
);

CREATE INDEX idx_usuario_permissao_permissao   ON tab_usuario_permissao(permissao_id);
CREATE INDEX idx_usuario_permissao_usuario     ON tab_usuario_permissao(usuario_id);



