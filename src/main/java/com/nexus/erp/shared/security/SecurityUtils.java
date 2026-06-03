package com.nexus.erp.shared.security;

import com.nexus.erp.shared.exception.NaoAutenticadoException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utilitário para acessar o usuário autenticado de qualquer camada.
 */
public final class SecurityUtils {

    private SecurityUtils() {}

    public static UsuarioPrincipal getPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UsuarioPrincipal principal)) {
            throw new NaoAutenticadoException("Usuário não autenticado.");
        }
        return principal;
    }

    public static String getUsuarioId() {
        return getPrincipal().usuarioId();
    }

    public static String getTenantId() {
        return getPrincipal().tenantId();
    }

    public static String getEmail() {
        return getPrincipal().email();
    }
}
