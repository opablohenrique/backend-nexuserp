package com.nexus.erp.modules.cliente.cidade;

import com.nexus.erp.modules.cliente.dto.CidadeDTO;
import com.nexus.erp.modules.cliente.dto.ClienteDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CidadeDAO {
    private final JdbcTemplate jdbc;

    public CidadeDAO(JdbcTemplate jdbc){
        this.jdbc = jdbc;
    }

    private final RowMapper<CidadeDTO> mapper = (rs, row) -> new CidadeDTO(
            UUID.fromString(rs.getString("id")),
            rs.getString("des_nome"),
            rs.getString("des_sigla"),
            rs.getString("cod_ibge")
    );


    public List<CidadeDTO> listar(String busca){
        StringBuilder sql = new StringBuilder("""
                SELECT c.id, c.des_nome, e.des_sigla, c.cod_ibge
                FROM tab_cidade c
                INNER JOIN tab_estado e ON e.id = c.id_estado
                WHERE 1=1
                """);

        List<String> params = new ArrayList<>();

        if(busca != null && !busca.isBlank()){
            sql.append(" AND c.des_nome ILIKE ?");
            params.add("%"+busca.trim()+"%");
        }


        sql.append(" ORDER BY c.des_nome LIMIT 500");
        return jdbc.query(sql.toString(), mapper, params.toArray());
    }

    public CidadeDTO buscarCidade(String nome, String uf){
            StringBuilder sql = new StringBuilder("""
                SELECT c.id, c.des_nome, e.des_sigla, c.cod_ibge
                FROM tab_cidade c
                INNER JOIN tab_estado e ON e.id = c.id_estado
                WHERE 1=1
                    """);

            List<String> params = new ArrayList<>();

            if(nome != null && !nome.isEmpty()){
                sql.append(" AND unaccent(lower(c.des_nome)) ILIKE unaccent(lower(?))");
                params.add("%" + nome.trim() + "%");
            }

            if(uf != null && !uf.isEmpty()){
                sql.append(" AND unaccent(lower(e.des_sigla)) ILIKE unaccent(lower(?))");
                params.add("%" + uf.trim() + "%");
            }
            List<CidadeDTO> lista = jdbc.query(sql.toString(), mapper, params.toArray());

            return  lista.isEmpty() ? null : lista.getFirst();
    }

}
