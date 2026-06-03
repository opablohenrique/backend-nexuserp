package com.nexus.erp.modules.produto.marca;

import com.nexus.erp.modules.produto.marca.dto.MarcaDTO;
import com.nexus.erp.modules.produto.marca.dto.MarcaRequest;
import com.nexus.erp.shared.tenant.TenantContext;
import com.nexus.erp.util.Validators;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class MarcaDAO {

    private final JdbcTemplate jdbc;

    public MarcaDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<MarcaDTO> mapper = (rs, row) -> new MarcaDTO(
            UUID.fromString(rs.getString("id")),
            rs.getInt("seq_marca"),
            rs.getString("des_marca"),
            rs.getBoolean("ind_ativo"),
            rs.getObject("dta_criado_em", java.time.OffsetDateTime.class)
    );

    public List<MarcaDTO> listar(String busca, Boolean ativo) {
        var sql = new StringBuilder("""
                SELECT *
                FROM tab_marca
                WHERE dta_deletado_em IS NULL AND tenant_id = ?::uuid
                """);

        var params = new ArrayList<>();

        params.add(TenantContext.get());
        if (busca != null && !busca.isBlank()) {
            sql.append("""
                    AND des_marca ILIKE ?
                    """);
            String like = "%" + busca.trim() + "%";
            params.add(like);
        }
        if (ativo != null) {
            sql.append(" AND ind_ativo = ?");
            params.add(ativo);
        }

        sql.append(" ORDER BY seq_marca DESC LIMIT 500");
        return jdbc.query(sql.toString(), mapper, params.toArray());
    }

    public Optional<MarcaDTO> buscarPorId(UUID id) {
        var lista = jdbc.query("""
                SELECT *
                FROM tab_marca
                WHERE id = ?::uuid AND dta_deletado_em IS NULL AND tenant_id = ?::uuid
                """, mapper, id.toString(), TenantContext.get());
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    public UUID inserir(MarcaRequest req, UUID tenantId) {
        UUID id = UUID.randomUUID();

        Integer seq = jdbc.queryForObject(
                "SELECT sp_proximo_seq(?::uuid, 'marca')",
                Integer.class,
                tenantId.toString()
        );


        jdbc.update("""
                INSERT INTO tab_marca
                    (id, tenant_id, seq_marca, des_marca, ind_ativo)
                VALUES (?::uuid, ?::uuid, ?, ?, ?)
                """,
                id, tenantId,
                seq, req.desMarca(),
                req.ativo()
        );
        return id;
    }

    public boolean atualizar(UUID id, MarcaRequest req) {
        int linhas = jdbc.update("""
                UPDATE tab_marca SET
                    des_marca         = ?,
                    ind_ativo         = ?,
                    dta_atualizado_em = now()
                WHERE id = ?::uuid AND dta_deletado_em IS NULL
                """,
                req.desMarca(),
                req.ativo(), id.toString()
        );
        return linhas > 0;
    }

    public boolean deletar(UUID id) {
        int linhas = jdbc.update("""
                UPDATE tab_marca
                SET dta_deletado_em   = now(),
                    dta_atualizado_em = now()
                WHERE id = ?::uuid AND dta_deletado_em IS NULL
                """, id.toString());
        return linhas > 0;
    }
}
