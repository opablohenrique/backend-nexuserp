package com.nexus.erp.shared.tenant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor que aplica o tenant_id no contexto de cada request.
 *
 * Ordem de resolução:
 *  1. JWT claim (definido pelo JwtAuthFilter antes deste interceptor)
 *  2. Header X-Tenant-ID (útil para testes e integrações)
 *
 * O SET LOCAL garante que o valor é descartado ao fim de cada transação,
 * nunca vazando para a próxima requisição no pool.
 */
@Component
public class
TenantInterceptor implements HandlerInterceptor {

    private static final String HEADER_TENANT = "X-Tenant-ID";

    private final JdbcTemplate jdbc;

    public TenantInterceptor(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {

        // Tenta pegar tenant do contexto (preenchido pelo JwtAuthFilter)
        String tenantId = TenantContext.get();

        // Fallback: header explícito (útil em chamadas internas/testes)
        if (tenantId == null || tenantId.isBlank()) {
            tenantId = request.getHeader(HEADER_TENANT);
        }

        if (tenantId != null && !tenantId.isBlank()) {
            TenantContext.set(tenantId);
            // SET LOCAL: escopo de transação — descartado no commit/rollback
            jdbc.execute("SET LOCAL app.tenant_id = '" + tenantId + "'");
        }

        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request,
                                @NonNull HttpServletResponse response,
                                @NonNull Object handler,
                                Exception ex) {
        TenantContext.clear();
    }
}
