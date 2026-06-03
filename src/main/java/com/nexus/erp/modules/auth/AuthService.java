package com.nexus.erp.modules.auth;

import com.nexus.erp.modules.auth.dto.LoginRequest;
import com.nexus.erp.modules.auth.dto.RefreshRequest;
import com.nexus.erp.modules.auth.dto.TokenResponse;
import com.nexus.erp.shared.exception.AppException;
import com.nexus.erp.shared.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthDAO authDAO;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Value("${nexus.jwt.expiracao-minutos}")
    private long expiracaoMinutos;

    @Value("${nexus.jwt.refresh-expiracao-dias}")
    private long refreshExpiracaoDias;

    public AuthService(AuthDAO authDAO, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.authDAO = authDAO;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public TokenResponse login(LoginRequest request, String ip, String userAgent) {
        System.out.println(new BCryptPasswordEncoder().encode("nexus123"));
        Map<String, Object> usuario = authDAO.buscarUsuarioPorEmail(request.email())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED,
                        "CREDENCIAL_INVALIDA", "E-mail ou senha inválidos."));

        String senhaHash = (String) usuario.get("des_senha_hash");
        if (!passwordEncoder.matches(request.senha(), senhaHash)) {
            throw new AppException(HttpStatus.UNAUTHORIZED,
                    "CREDENCIAL_INVALIDA", "E-mail ou senha inválidos.");
        }

        return emitirTokens(usuario, ip, userAgent);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest request, String ip, String userAgent) {
        String hash = hashToken(request.refreshToken());

        Map<String, Object> tokenData = authDAO.buscarRefreshToken(hash)
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED,
                        "TOKEN_INVALIDO", "Refresh token inválido."));

        if (tokenData.get("dta_revogado_em") != null) {
            throw new AppException(HttpStatus.UNAUTHORIZED,
                    "TOKEN_REVOGADO", "Refresh token revogado.");
        }

        OffsetDateTime expiracao = (OffsetDateTime) tokenData.get("dta_expires_at");
        if (expiracao.isBefore(OffsetDateTime.now())) {
            throw new AppException(HttpStatus.UNAUTHORIZED,
                    "TOKEN_EXPIRADO", "Refresh token expirado.");
        }

        // Rotação obrigatória: revoga o token atual antes de emitir novo
        authDAO.revogarRefreshToken(hash);

        return emitirTokens(tokenData, ip, userAgent);
    }

    @Transactional
    public void logout(String refreshToken) {
        authDAO.revogarRefreshToken(hashToken(refreshToken));
    }

    @Scheduled(cron = "0 0 3 * * SUN")
    public void limparTokensExpirados() {
        int removidos = authDAO.limparTokensExpirados();
        if (removidos > 0) {
            log.info("Limpeza de refresh tokens: {} registros removidos", removidos);
        }
    }

    public Map<String, Object> buscaUsuarioPorId(String id){
        return authDAO.buscarUsuarioPorId(id);
    }

    // --- privado ---

    private TokenResponse emitirTokens(Map<String, Object> dados, String ip, String userAgent) {
        String usuarioId = dados.get("id").toString();
        String email     = (String) dados.get("des_email");
        String nome      = (String) dados.get("des_nome");
        String tenantId  = dados.get("tenant_id").toString();

        // Permissões do usuário vindas de tab_usuario_permissao
        List<String> permissoes = authDAO.buscarPermissoes(UUID.fromString(usuarioId));

        String accessToken  = jwtService.gerar(usuarioId, email, tenantId, permissoes);
        String refreshToken = UUID.randomUUID().toString();
        String refreshHash  = hashToken(refreshToken);

        authDAO.salvarRefreshToken(
                UUID.randomUUID(),
                UUID.fromString(usuarioId),
                tenantId,
                refreshHash,
                OffsetDateTime.now().plusDays(refreshExpiracaoDias),
                ip,
                userAgent
        );

        var userInfo = new TokenResponse.UsuarioInfo(usuarioId, nome, email, tenantId, permissoes);
        return TokenResponse.de(accessToken, refreshToken, expiracaoMinutos * 60, userInfo);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 não disponível", e);
        }
    }
}
