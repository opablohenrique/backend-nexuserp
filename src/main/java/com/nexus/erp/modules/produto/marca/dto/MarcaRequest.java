package com.nexus.erp.modules.produto.marca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record MarcaRequest(
        @NotBlank @Size(max = 255) String desMarca,
        boolean ativo
) {}
