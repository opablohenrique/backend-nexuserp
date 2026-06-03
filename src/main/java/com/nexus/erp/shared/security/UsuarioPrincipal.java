package com.nexus.erp.shared.security;

/**
 * Representa o usuário autenticado no SecurityContext.
 * Acessível via SecurityContextHolder em qualquer ponto da aplicação.
 */
public record UsuarioPrincipal(
        String usuarioId,
        String email,
        String tenantId
) {}
