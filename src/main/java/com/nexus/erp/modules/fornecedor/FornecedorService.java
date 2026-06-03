package com.nexus.erp.modules.fornecedor;

import com.nexus.erp.modules.fornecedor.dto.FornecedorDTO;
import com.nexus.erp.modules.fornecedor.dto.FornecedorRequest;
import com.nexus.erp.shared.audit.AuditEntry;
import com.nexus.erp.shared.audit.AuditService;
import com.nexus.erp.shared.exception.AppException;
import com.nexus.erp.shared.exception.RegraDeNegocioException;
import com.nexus.erp.shared.security.SecurityUtils;
import com.nexus.erp.util.Validators;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FornecedorService {

    private final FornecedorDAO fornecedorDAO;
    private final AuditService auditService;

    public FornecedorService(FornecedorDAO fornecedorDAO, AuditService auditService) {
        this.fornecedorDAO = fornecedorDAO;
        this.auditService = auditService;
    }

    public List<FornecedorDTO> listar(String busca, Boolean ativo) {
        return fornecedorDAO.listar(busca, ativo);
    }

    public FornecedorDTO buscarPorId(UUID id) {
        return fornecedorDAO.buscarPorId(id)
                .orElseThrow(() -> AppException.naoEncontrado("Fornecedor não encontrado."));
    }

    @Transactional
    public FornecedorDTO criar(FornecedorRequest request) {
        UUID tenantId = UUID.fromString(SecurityUtils.getTenantId());

        request = sanitizar(request);
        validarRequest(request);

        UUID id = fornecedorDAO.inserir(request, tenantId);

        auditService.registrar(AuditEntry.builder()
                .acao("fornecedor.criar")
                .entidade("fornecedor")
                .entidadeId(id)
                .depois(Map.of(
                        "razaoSocial", request.razaoSocial(),
                        "nomeFantasia", request.nomeFantasia(),
                        "cpfCnpj", String.valueOf(request.cpfCnpj())
                ))
                .build());

        return fornecedorDAO.buscarPorId(id).orElseThrow();
    }

    @Transactional
    public FornecedorDTO atualizar(UUID id, FornecedorRequest request) {
        FornecedorDTO antes = buscarPorId(id);

        request = sanitizar(request);
        validarRequest(request);

        if (!fornecedorDAO.atualizar(id, request)) {
            throw AppException.naoEncontrado("Fornecedor não encontrado.");
        }

        auditService.registrar(AuditEntry.builder()
                .acao("fornecedor.atualizar")
                .entidade("fornecedor")
                .entidadeId(id)
                .antes(Map.of("razaoSocial", antes.razaoSocial(), "ativo", antes.ativo()))
                .depois(Map.of("razaoSocial", request.razaoSocial(), "ativo", request.ativo()))
                .build());

        return fornecedorDAO.buscarPorId(id).orElseThrow();
    }

    @Transactional
    public void deletar(UUID id) {
        FornecedorDTO fornecedor = buscarPorId(id);

        if (!fornecedorDAO.deletar(id)) {
            throw AppException.naoEncontrado("Fornecedor não encontrado.");
        }

        auditService.registrar(AuditEntry.builder()
                .acao("fornecedor.deletar")
                .entidade("fornecedor")
                .entidadeId(id)
                .antes(Map.of("razaoSocial", fornecedor.razaoSocial()))
                .build());
    }


    private FornecedorRequest validarRequest(FornecedorRequest request) {

        if (request.razaoSocial() == null || request.razaoSocial().isBlank())
            throw new RegraDeNegocioException("Razão Social é obrigatória.");

        if (request.cpfCnpj() == null || request.cpfCnpj().isBlank())
            throw new RegraDeNegocioException("CPF / CNPJ é obrigatório.");

        String numeros = request.cpfCnpj().replaceAll("\\D", "");

        if (numeros.length() != 11 && numeros.length() != 14)
            throw new RegraDeNegocioException("CPF / CNPJ inválido.");

        if (numeros.length() == 11 && !Validators.isCPFValid(numeros))
            throw new RegraDeNegocioException("CPF inválido.");

        if (numeros.length() == 14 && !Validators.isCNPJValid(numeros))
            throw new RegraDeNegocioException("CNPJ inválido.");

        if (request.cep() == null || request.cep().isBlank())
            throw new RegraDeNegocioException("CEP é obrigatório.");

        if (request.logradouro() == null || request.logradouro().isBlank())
            throw new RegraDeNegocioException("Logradouro é obrigatório.");

        if (request.numero() == null || request.numero().isBlank())
            throw new RegraDeNegocioException("Número é obrigatório.");

        if (request.bairro() == null || request.bairro().isBlank())
            throw new RegraDeNegocioException("Bairro é obrigatório.");

        if (request.cidadeId() == null)
            throw new RegraDeNegocioException("Cidade é obrigatória.");

        return request;
    }
    private FornecedorRequest sanitizar(FornecedorRequest request) {
        return new FornecedorRequest(
                request.razaoSocial().trim(),
                request.nomeFantasia()  != null ? request.nomeFantasia().trim()  : null,
                request.cpfCnpj().replaceAll("\\D", ""),   // remove . / - do CPF/CNPJ
                request.email()         != null ? request.email().trim().toLowerCase() : null,
                request.telefone()      != null ? request.telefone().replaceAll("\\D", "") : null, // remove ( ) -
                request.cep().replaceAll("\\D", ""),        // remove - do CEP
                request.logradouro().trim(),
                request.numero().trim(),
                request.complemento()   != null ? request.complemento().trim()   : null,
                request.bairro().trim(),
                request.cidadeId(),
                request.ativo()
        );
    }

}
