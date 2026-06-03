package com.nexus.erp.modules.cliente.dto;

import java.util.UUID;

public record CidadeDTO(
   UUID id,
   String desCidade,
   String desSigla,
   String codIbge
) {}
