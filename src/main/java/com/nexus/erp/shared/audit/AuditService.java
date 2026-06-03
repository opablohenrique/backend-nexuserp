package com.nexus.erp.shared.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.erp.shared.security.SecurityUtils;
import com.nexus.erp.shared.tenant.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Serviço de auditoria — chamado explicitamente no service de negócio.
 * Best-effort: falha silenciosa, nunca aborta a operação principal.
 */
@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public AuditService(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    public void registrar(AuditEntry entry) {
        try {
            String tenantId  = TenantContext.get();
            String usuarioId = null;
            String email     = null;

            try {
                var principal = SecurityUtils.getPrincipal();
                usuarioId = principal.usuarioId();
                email     = principal.email();
            } catch (Exception ignored) {
                // Ação de sistema sem usuário autenticado
            }

            jdbc.update("""
                    INSERT INTO tab_audit_log
                        (id, tenant_id, usuario_id, des_usuario_email, des_acao, des_entidade,
                         entidade_id, valores_antes, valores_depois, des_ip, des_user_agent, dta_criado_em)
                    VALUES (?::uuid, ?::uuid, ?::uuid, ?, ?, ?, ?::uuid, ?::jsonb, ?::jsonb, ?::inet, ?, ?)
                    """,
                    UUID.randomUUID(),
                    tenantId,
                    usuarioId,
                    email,
                    entry.acao(),
                    entry.entidade(),
                    entry.entidadeId() != null ? entry.entidadeId().toString() : null,
                    toJson(entry.antes()),
                    toJson(entry.depois()),
                    resolverIp(),
                    resolverUserAgent(),
                    OffsetDateTime.now()
            );

        } catch (Exception e) {
            log.error("Falha ao registrar auditoria: acao={}, entidade={}",
                    entry.acao(), entry.entidade(), e);
        }
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }

    private String resolverIp() {
        try {
            var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return null;
            HttpServletRequest req = attrs.getRequest();
            String forwarded = req.getHeader("X-Forwarded-For");
            return (forwarded != null && !forwarded.isBlank())
                    ? forwarded.split(",")[0].trim()
                    : req.getRemoteAddr();
        } catch (Exception e) {
            return null;
        }
    }

    private String resolverUserAgent() {
        try {
            var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return null;
            return attrs.getRequest().getHeader("User-Agent");
        } catch (Exception e) {
            return null;
        }
    }
}
