package com.nexus.erp.modules.fornecedor;

import com.nexus.erp.modules.fornecedor.dto.FornecedorDTO;
import com.nexus.erp.modules.fornecedor.dto.FornecedorRequest;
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
public class FornecedorDAO {

    private final JdbcTemplate jdbc;

    public FornecedorDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<FornecedorDTO> mapper = (rs, row) -> new FornecedorDTO(
            UUID.fromString(rs.getString("id")),
            rs.getString("des_razao_social"),
            rs.getString("nom_fantasia"),
            Validators.formataCpfCnpj(rs.getString("des_cpf_cnpj")),
            rs.getString("des_email"),
            Validators.formataCelular(rs.getString("des_telefone")),
            Validators.formataCEP(rs.getString("des_cep")),
            rs.getString("des_logradouro"),
            rs.getString("des_numero"),
            rs.getString("des_complemento"),
            rs.getString("des_bairro"),
            rs.getString("des_nome"),
            rs.getString("des_sigla"),
            rs.getString("cidade_id") != null ? UUID.fromString(rs.getString("cidade_id")) : null,
            rs.getBoolean("ind_ativo"),
            rs.getObject("dta_criado_em", java.time.OffsetDateTime.class),
            rs.getInt("seq_fornecedor")
    );

    public List<FornecedorDTO> listar(String busca, Boolean ativo) {
        var sql = new StringBuilder("""
                SELECT c.id, des_razao_social, nom_fantasia, des_cpf_cnpj, des_email,
                       des_telefone, des_cep, des_logradouro, des_numero, des_complemento,
                       des_bairro, cidade_id, ind_ativo, dta_criado_em, cd.des_nome, es.des_sigla, seq_fornecedor
                FROM tab_fornecedor c
                LEFT JOIN tab_cidade cd ON c.cidade_id = cd.id
                LEFT JOIN tab_estado es ON cd.id_estado = es.id
                WHERE dta_deletado_em IS NULL AND tenant_id = ?::uuid
                """);

        var params = new ArrayList<>();

        params.add(TenantContext.get());
        if (busca != null && !busca.isBlank()) {
            sql.append("""
                    AND (des_razao_social ILIKE ?
                      OR nom_fantasia     ILIKE ?
                      OR des_cpf_cnpj    ILIKE ?
                      OR des_email       ILIKE ?)
                    """);
            String like = "%" + busca.trim() + "%";
            params.add(like); params.add(like); params.add(like); params.add(like);
        }
        if (ativo != null) {
            sql.append(" AND ind_ativo = ?");
            params.add(ativo);
        }

        sql.append(" ORDER BY des_razao_social LIMIT 500");
        return jdbc.query(sql.toString(), mapper, params.toArray());
    }

    public Optional<FornecedorDTO> buscarPorId(UUID id) {
        var lista = jdbc.query("""
                SELECT c.id, des_razao_social, nom_fantasia, des_cpf_cnpj, des_email,
                       des_telefone, des_cep, des_logradouro, des_numero, des_complemento,
                       des_bairro, cidade_id, ind_ativo, dta_criado_em, cd.des_nome, es.des_sigla, seq_fornecedor
                FROM tab_fornecedor c
                LEFT JOIN tab_cidade cd ON c.cidade_id = cd.id
                LEFT JOIN tab_estado es ON cd.id_estado = es.id
                WHERE c.id = ?::uuid AND dta_deletado_em IS NULL AND tenant_id = ?::uuid
                """, mapper, id.toString(), TenantContext.get());
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    public UUID inserir(FornecedorRequest req, UUID tenantId) {
        UUID id = UUID.randomUUID();

        Integer seq = jdbc.queryForObject(
                "SELECT sp_proximo_seq(?::uuid, 'fornecedor')",
                Integer.class,
                tenantId.toString()
        );


        jdbc.update("""
                INSERT INTO tab_fornecedor
                    (id, tenant_id, des_razao_social, nom_fantasia, des_cpf_cnpj, des_email,
                     des_telefone, des_cep, des_logradouro, des_numero, des_complemento,
                     des_bairro, cidade_id, ind_ativo, seq_fornecedor)
                VALUES (?::uuid, ?::uuid, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::uuid, ?,?)
                """,
                id, tenantId,
                req.razaoSocial(), req.nomeFantasia(), req.cpfCnpj(), req.email(),
                req.telefone(), req.cep(), req.logradouro(), req.numero(),
                req.complemento(), req.bairro(),
                req.cidadeId() != null ? req.cidadeId().toString() : null,
                req.ativo(),
                seq
        );
        return id;
    }

    public boolean atualizar(UUID id, FornecedorRequest req) {
        int linhas = jdbc.update("""
                UPDATE tab_fornecedor SET
                    des_razao_social  = ?,
                    nom_fantasia      = ?,
                    des_cpf_cnpj      = ?,
                    des_email         = ?,
                    des_telefone      = ?,
                    des_cep           = ?,
                    des_logradouro    = ?,
                    des_numero        = ?,
                    des_complemento   = ?,
                    des_bairro        = ?,
                    cidade_id         = ?::uuid,
                    ind_ativo         = ?,
                    dta_atualizado_em = now()
                WHERE id = ?::uuid AND dta_deletado_em IS NULL
                """,
                req.razaoSocial(), req.nomeFantasia(), req.cpfCnpj(), req.email(),
                req.telefone(), req.cep(), req.logradouro(), req.numero(),
                req.complemento(), req.bairro(),
                req.cidadeId() != null ? req.cidadeId().toString() : null,
                req.ativo(), id.toString()
        );
        return linhas > 0;
    }

    public boolean deletar(UUID id) {
        int linhas = jdbc.update("""
                UPDATE tab_fornecedor
                SET dta_deletado_em   = now(),
                    dta_atualizado_em = now()
                WHERE id = ?::uuid AND dta_deletado_em IS NULL
                """, id.toString());
        return linhas > 0;
    }
}
