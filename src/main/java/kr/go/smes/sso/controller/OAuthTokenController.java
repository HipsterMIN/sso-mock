package kr.go.smes.sso.controller;

import kr.go.smes.sso.config.ClientRegistry;
import kr.go.smes.sso.domain.AuthCode;
import kr.go.smes.sso.domain.User;
import kr.go.smes.sso.jwt.JwtTokenProvider;
import kr.go.smes.sso.repository.UserRepository;
import kr.go.smes.sso.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class OAuthTokenController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final ClientRegistry clientRegistry;

    @PostMapping("/token")
    public ResponseEntity<?> token(
            @RequestParam("grant_type") String grantType,
            @RequestParam String code,
            @RequestParam("redirect_uri") String redirectUri,
            @RequestParam("client_id") String clientId
    ) {
        if (!"authorization_code".equals(grantType)) {
            return oauthError("unsupported_grant_type", "grant_type must be authorization_code");
        }
        if (!clientRegistry.isClientAllowed(clientId)) {
            return oauthError("invalid_client", "client_id is not registered");
        }
        if (!clientRegistry.isRedirectUriAllowed(clientId, redirectUri)) {
            return oauthError("invalid_redirect_uri", "redirect_uri is not allowed");
        }

        Optional<AuthCode> authCodeOpt = authService.consumeAuthCode(code, clientId, redirectUri);
        if (authCodeOpt.isEmpty()) {
            return oauthError("invalid_grant", "authorization code is invalid or expired");
        }

        AuthCode authCode = authCodeOpt.get();
        User user = userRepository.findById(authCode.getUserId())
                .orElseThrow();

        String idToken = jwtTokenProvider.createIdToken(user, clientId);
        String accessToken = jwtTokenProvider.createAccessToken(
                user,
                clientId,
                authCode.getScope(),
                authCode.getClaims()
        );

        Map<String, Object> body = new HashMap<>();
        body.put("access_token", accessToken);
        body.put("id_token", idToken);
        body.put("token_type", "Bearer");
        body.put("expires_in", jwtTokenProvider.getAccessTokenValiditySeconds());
        if (authCode.getScope() != null && !authCode.getScope().isBlank()) {
            body.put("scope", authCode.getScope());
        }

        return ResponseEntity.ok(body);
    }

    private ResponseEntity<Map<String, Object>> oauthError(String error, String description) {
        return ResponseEntity.badRequest().body(Map.of(
                "error", error,
                "error_description", description
        ));
    }
}
