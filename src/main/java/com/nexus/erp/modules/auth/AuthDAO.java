package com.nexus.erp.modules.auth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AuthDAO {

    private final JdbcTemplate jdbc;

    public AuthDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Map<String, Object>> buscarUsuarioPorEmail(String email) {
        var lista = jdbc.queryForList("""
                SELECT u.id,
                       u.des_nome,
                       u.des_email,
                       u.des_senha_hash,
                       u.ind_ativo,
                       tu.tenant_id,
                       t.des_nome AS des_nome_tenant
                FROM tab_usuario u
                JOIN tab_tenant_usuario tu ON tu.usuario_id = u.id
                JOIN tab_tenant t           ON t.id = tu.tenant_id
                WHERE u.des_email = ?
                  AND u.ind_ativo   = true
                  AND t.ind_ativo   = true
                  AND tu.ind_ativo  = true
                LIMIT 1
                """, email);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    public Map<String, Object> buscarUsuarioPorId(String id) {
        var lista = jdbc.queryForList("""
                SELECT u.id,
                       u.des_nome,
                       u.des_email,
                       u.des_senha_hash,
                       u.ind_ativo,
                       tu.tenant_id,
                       t.des_nome AS des_nome_tenant
                FROM tab_usuario u
                JOIN tab_tenant_usuario tu ON tu.usuario_id = u.id
                JOIN tab_tenant t           ON t.id = tu.tenant_id
                WHERE u.id = ?::uuid
                  AND u.ind_ativo   = true
                  AND t.ind_ativo   = true
                  AND tu.ind_ativo  = true
                LIMIT 1
                """, id);
        return lista.isEmpty() ? null : lista.getFirst();
    }

    /** Retorna os des_permissao do usuário em um tenant específico. */
    public List<String> buscarPermissoes(UUID usuarioId) {
        return jdbc.queryForList("""
                SELECT p.des_permissao
                FROM tab_usuario_permissao up
                JOIN tab_permissao p ON p.id = up.permissao_id
                WHERE up.usuario_id = ?::uuid
                """, String.class, usuarioId.toString());
    }

    public void salvarRefreshToken(UUID id, UUID usuarioId, String tenantId,
                                   String tokenHash, OffsetDateTime expiracao,
                                   String ip, String userAgent) {
        jdbc.update("""
                INSERT INTO tab_refresh_token
                    (id, usuario_id, tenant_id, des_token_hash, dta_expires_at,
                     des_ip, des_user_agent, dta_criado_em)
                VALUES (?::uuid, ?::uuid, ?::uuid, ?, ?, ?::inet, ?, now())
                """,
                id, usuarioId, tenantId, tokenHash, expiracao, ip, userAgent);
    }

    public Optional<Map<String, Object>> buscarRefreshToken(String tokenHash) {
        var lista = jdbc.queryForList("""
                SELECT rt.id,
                       rt.usuario_id,
                       rt.tenant_id,
                       rt.dta_expires_at,
                       rt.dta_revogado_em,
                       u.des_nome,
                       u.des_email
                FROM tab_refresh_token rt
                JOIN tab_usuario u ON u.id = rt.usuario_id
                WHERE rt.des_token_hash = ?
                """, tokenHash);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    public void revogarRefreshToken(String tokenHash) {
        jdbc.update("""
                UPDATE tab_refresh_token
                SET dta_revogado_em = now()
                WHERE des_token_hash = ? AND dta_revogado_em IS NULL
                """, tokenHash);
    }

    public void revogarTodosTokensDoUsuario(UUID usuarioId) {
        jdbc.update("""
                UPDATE tab_refresh_token
                SET dta_revogado_em = now()
                WHERE usuario_id = ?::uuid AND dta_revogado_em IS NULL
                """, usuarioId.toString());
    }

    public int limparTokensExpirados() {
        return jdbc.update("""
                DELETE FROM tab_refresh_token
                WHERE dta_expires_at < now()
                   OR dta_revogado_em < now() - INTERVAL '7 days'
                """);
    }
}
