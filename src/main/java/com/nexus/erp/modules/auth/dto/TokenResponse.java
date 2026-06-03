package com.nexus.erp.modules.auth.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tipo,
        long expiracaoSegundos,
        UsuarioInfo usuario
) {
    public record UsuarioInfo(String id, String nome, String email, String tenantId, java.util.List<String> roles) {}

    public static TokenResponse de(String accessToken, String refreshToken, long expiracaoSegundos, UsuarioInfo usuario) {
        return new TokenResponse(accessToken, refreshToken, "Bearer", expiracaoSegundos, usuario);
    }
}
