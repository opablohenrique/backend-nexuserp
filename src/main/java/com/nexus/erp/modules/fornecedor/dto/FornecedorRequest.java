package com.nexus.erp.modules.fornecedor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record FornecedorRequest(
        @NotBlank @Size(max = 60) String razaoSocial,
        @Size(max = 60) String nomeFantasia,
        @NotBlank @Size(max = 18) String cpfCnpj,
        @Size(max = 255) String email,
        @Size(max = 20) String telefone,
        @NotBlank @Size(max = 9) String cep,
        @NotBlank @Size(max = 255) String logradouro,
        @NotBlank @Size(max = 20) String numero,
        @Size(max = 100) String complemento,
        @NotBlank @Size(max = 100) String bairro,
        @NotNull UUID cidadeId,
        boolean ativo
) {}
