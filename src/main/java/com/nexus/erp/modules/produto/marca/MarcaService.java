package com.nexus.erp.modules.produto.marca;

import com.nexus.erp.modules.produto.marca.dto.MarcaDTO;
import com.nexus.erp.modules.produto.marca.dto.MarcaRequest;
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
public class MarcaService {

    private final MarcaDAO marcaDAO;
    private final AuditService auditService;

    public MarcaService(MarcaDAO marcaDAO, AuditService auditService) {
        this.marcaDAO = marcaDAO;
        this.auditService = auditService;
    }

    public List<MarcaDTO> listar(String busca, Boolean ativo) {
        return marcaDAO.listar(busca, ativo);
    }

    public MarcaDTO buscarPorId(UUID id) {
        return marcaDAO.buscarPorId(id)
                .orElseThrow(() -> AppException.naoEncontrado("Marca não encontrada."));
    }

    @Transactional
    public MarcaDTO criar(MarcaRequest request) {
        UUID tenantId = UUID.fromString(SecurityUtils.getTenantId());

        request = sanitizar(request);
        validarRequest(request);

        UUID id = marcaDAO.inserir(request, tenantId);

        auditService.registrar(AuditEntry.builder()
                .acao("marca.criar")
                .entidade("marca")
                .entidadeId(id)
                .depois(Map.of(
                        "desMarca", request.desMarca(),
                        "indAtivo", String.valueOf(request.ativo())
                ))
                .build());

        return marcaDAO.buscarPorId(id).orElseThrow();
    }

    @Transactional
    public MarcaDTO atualizar(UUID id, MarcaRequest request) {
        MarcaDTO antes = buscarPorId(id);

        request = sanitizar(request);
        validarRequest(request);

        if (!marcaDAO.atualizar(id, request)) {
            throw AppException.naoEncontrado("Marca não encontrada.");
        }

        auditService.registrar(AuditEntry.builder()
                .acao("marca.atualizar")
                .entidade("marca")
                .entidadeId(id)
                .depois(Map.of(
                        "desMarca", request.desMarca(),
                        "indAtivo", String.valueOf(request.ativo())
                ))
                .build());
        return marcaDAO.buscarPorId(id).orElseThrow();
    }

    @Transactional
    public void deletar(UUID id) {
        MarcaDTO marca = buscarPorId(id);

        if (!marcaDAO.deletar(id)) {
            throw AppException.naoEncontrado("Marca não encontrada.");
        }

        auditService.registrar(AuditEntry.builder()
                .acao("marca.deletar")
                .entidade("marca")
                .entidadeId(id)
                .depois(Map.of(
                        "id", id,
                        "desMarca", marca.desMarca()
                ))
                .build());
    }


    private MarcaRequest validarRequest(MarcaRequest request) {

        if (request.desMarca() == null || request.desMarca().isBlank())
            throw new RegraDeNegocioException("Descrição é obrigatória.");

        return request;
    }
    private MarcaRequest sanitizar(MarcaRequest request) {
        return new MarcaRequest(
                request.desMarca().trim(),
                request.ativo()
        );
    }

}
