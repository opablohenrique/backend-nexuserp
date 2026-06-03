package com.nexus.erp.modules.produto.marca.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MarcaDTO(
        UUID id,
        Integer seqMarca,
        String desMarca,
        boolean ativo,
        OffsetDateTime criadoEm
) {}
