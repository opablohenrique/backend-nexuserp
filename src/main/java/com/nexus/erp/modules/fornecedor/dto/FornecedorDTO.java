package com.nexus.erp.modules.fornecedor.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record FornecedorDTO(
        UUID id,
        String razaoSocial,
        String nomeFantasia,
        String cpfCnpj,
        String email,
        String telefone,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf,
        UUID cidadeId,
        boolean ativo,
        OffsetDateTime criadoEm,
        Integer seqFornecedor
) {}
