package com.nexus.erp.modules.auth;

import com.nexus.erp.modules.auth.dto.LoginRequest;
import com.nexus.erp.modules.auth.dto.RefreshRequest;
import com.nexus.erp.modules.auth.dto.TokenResponse;
import com.nexus.erp.shared.security.SecurityUtils;
import com.nexus.erp.shared.security.UsuarioPrincipal;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Value("${nexus.cookie.secure:false}")
    private boolean cookieSecure;

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request,
                                               HttpServletRequest httpRequest,
                                               HttpServletResponse httpResponse) {
        TokenResponse response = authService.login(request, resolverIp(httpRequest), resolverUserAgent(httpRequest));
        setarCookie(httpResponse, "accessToken", response.accessToken(), (int)response.expiracaoSegundos());
        setarCookie(httpResponse, "refreshToken", response.accessToken(), 7 * 24 * 60 * 60);


        return ResponseEntity.ok(new TokenResponse(null, null, response.tipo(), response.expiracaoSegundos(), response.usuario()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(HttpServletRequest httpRequest,
                                                 HttpServletResponse httpResponse) {
        // Lê o refreshToken do cookie
        String refreshToken = lerCookie(httpRequest, "refreshToken");

        if (refreshToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        TokenResponse response = authService.refresh(
                new RefreshRequest(refreshToken),
                resolverIp(httpRequest),
                resolverUserAgent(httpRequest)
        );

        setarCookie(httpResponse, "accessToken",  response.accessToken(), (int) response.expiracaoSegundos());
        setarCookie(httpResponse, "refreshToken", response.refreshToken(), 7 * 24 * 60 * 60); // ← estava errado, era accessToken

        return ResponseEntity.ok(new TokenResponse(null, null, response.tipo(), response.expiracaoSegundos(), response.usuario()));
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        String refreshToken = lerCookie(httpRequest, "refreshToken");

        if(refreshToken != null){
            authService.logout(refreshToken);
        }
        limparCookie(httpResponse, "accessToken");
        limparCookie(httpResponse, "refreshToken");

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(){
        UsuarioPrincipal principal = SecurityUtils.getPrincipal();
        Map<String, Object> usuario = authService.buscaUsuarioPorId(principal.usuarioId());

        List<String> roles = SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .map(a -> a.getAuthority())
                .toList();

        ;

        return ResponseEntity.ok(Map.of(
                "id",           principal.usuarioId(),
                "email",        principal.email(),
                "tenantId",     principal.tenantId(),
                "nome",         usuario.get("des_nome"),
                "nomeEmpresa",  usuario.get("des_nome_tenant"),
                "permissoes",   roles
                ));
    }

    private String resolverIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isBlank())
                ? forwarded.split(",")[0].trim()
                : req.getRemoteAddr();
    }

    private String resolverUserAgent(HttpServletRequest req) {
        return req.getHeader("User-Agent");
    }

    private void setarCookie(HttpServletResponse response, String nome, String valor, int maxAge){
        Cookie cookie = new Cookie(nome, valor);
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }

    private void limparCookie(HttpServletResponse response, String nome){
        Cookie cookie = new Cookie(nome, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    private String lerCookie(HttpServletRequest request, String nome){
        if(request.getCookies() == null) return null;
        for(Cookie cookie : request.getCookies()){
            if(nome.equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }
}
