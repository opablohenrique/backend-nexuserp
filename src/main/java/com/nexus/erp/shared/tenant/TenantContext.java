package com.nexus.erp.shared.tenant;

/**
 * Armazena o tenant_id da requisição corrente via ThreadLocal.
 * OBRIGATÓRIO: sempre limpar com clear() no finally — nunca vazar entre threads.
 */
public final class TenantContext {

    private static final ThreadLocal<String> TENANT = new ThreadLocal<>();

    private TenantContext() {}

    public static void set(String tenantId) {
        TENANT.set(tenantId);
    }

    public static String get() {
        return TENANT.get();
    }

    public static boolean isPresente() {
        String id = TENANT.get();
        return id != null && !id.isBlank();
    }

    public static void clear() {
        TENANT.remove();
    }
}
