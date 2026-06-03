package com.nexus.erp.modules.cliente;

import com.nexus.erp.modules.cliente.dto.ClienteDTO;
import com.nexus.erp.modules.cliente.dto.ClienteRequest;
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
public class ClienteService {

    private final ClienteDAO clienteDAO;
    private final AuditService auditService;

    public ClienteService(ClienteDAO clienteDAO, AuditService auditService) {
        this.clienteDAO = clienteDAO;
        this.auditService = auditService;
    }

    public List<ClienteDTO> listar(String busca, Boolean ativo) {
        return clienteDAO.listar(busca, ativo);
    }

    public ClienteDTO buscarPorId(UUID id) {
        return clienteDAO.buscarPorId(id)
                .orElseThrow(() -> AppException.naoEncontrado("Cliente não encontrado."));
    }

    @Transactional
    public ClienteDTO criar(ClienteRequest request) {
        UUID tenantId = UUID.fromString(SecurityUtils.getTenantId());

        request = sanitizar(request);
        validarRequest(request);

        UUID id = clienteDAO.inserir(request, tenantId);

        auditService.registrar(AuditEntry.builder()
                .acao("cliente.criar")
                .entidade("cliente")
                .entidadeId(id)
                .depois(Map.of(
                        "razaoSocial", request.razaoSocial(),
                        "nomeFantasia", request.nomeFantasia(),
                        "cpfCnpj", String.valueOf(request.cpfCnpj())
                ))
                .build());

        return clienteDAO.buscarPorId(id).orElseThrow();
    }

    @Transactional
    public ClienteDTO atualizar(UUID id, ClienteRequest request) {
        ClienteDTO antes = buscarPorId(id);

        request = sanitizar(request);
        validarRequest(request);

        if (!clienteDAO.atualizar(id, request)) {
            throw AppException.naoEncontrado("Cliente não encontrado.");
        }

        auditService.registrar(AuditEntry.builder()
                .acao("cliente.atualizar")
                .entidade("cliente")
                .entidadeId(id)
                .antes(Map.of("razaoSocial", antes.razaoSocial(), "ativo", antes.ativo()))
                .depois(Map.of("razaoSocial", request.razaoSocial(), "ativo", request.ativo()))
                .build());

        return clienteDAO.buscarPorId(id).orElseThrow();
    }

    @Transactional
    public void deletar(UUID id) {
        ClienteDTO cliente = buscarPorId(id);

        if (!clienteDAO.deletar(id)) {
            throw AppException.naoEncontrado("Cliente não encontrado.");
        }

        auditService.registrar(AuditEntry.builder()
                .acao("cliente.deletar")
                .entidade("cliente")
                .entidadeId(id)
                .antes(Map.of("razaoSocial", cliente.razaoSocial()))
                .build());
    }


    private ClienteRequest validarRequest(ClienteRequest request) {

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
    private ClienteRequest sanitizar(ClienteRequest request) {
        return new ClienteRequest(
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
