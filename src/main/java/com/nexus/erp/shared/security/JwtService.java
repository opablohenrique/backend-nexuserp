package com.nexus.erp.shared.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey chave;
    private final long expiracaoMinutos;

    public JwtService(
            @Value("${nexus.jwt.secret}") String secret,
            @Value("${nexus.jwt.expiracao-minutos}") long expiracaoMinutos) {
        this.chave = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiracaoMinutos = expiracaoMinutos;
    }

    public String gerar(String usuarioId, String email, String tenantId, List<String> roles) {
        Instant agora = Instant.now();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())           // jti — identificador único
                .subject(usuarioId)
                .claim("email", email)
                .claim("tenant_id", tenantId)
                .claim("roles", roles)
                .issuedAt(Date.from(agora))
                .expiration(Date.from(agora.plusSeconds(expiracaoMinutos * 60)))
                .signWith(chave)
                .compact();
    }

    public Claims validar(String token) {
        return Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isValido(String token) {
        try {
            validar(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String extrairUsuarioId(String token) {
        return validar(token).getSubject();
    }

    public String extrairTenantId(String token) {
        return validar(token).get("tenant_id", String.class);
    }

    @SuppressWarnings("unchecked")
    public List<String> extrairRoles(String token) {
        return validar(token).get("roles", List.class);
    }
}
