package kr.go.smes.sso.controller;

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

    @PostMapping("/token")
    public ResponseEntity<?> token(
            @RequestParam("grant_type") String grantType,
            @RequestParam String code,
            @RequestParam("redirect_uri") String redirectUri,
            @RequestParam("client_id") String clientId
    ) {
        if (!"authorization_code".equals(grantType)) {
            return ResponseEntity.badRequest().body(Map.of("error", "unsupported_grant_type"));
        }

        Optional<AuthCode> authCodeOpt = authService.consumeAuthCode(code, clientId);
        if (authCodeOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "invalid_code"));
        }

        AuthCode authCode = authCodeOpt.get();
        User user = userRepository.findById(authCode.getUserId())
                .orElseThrow();

        String idToken = jwtTokenProvider.createIdToken(user, clientId);
        // 개발용: access_token = userId 문자열
        String accessToken = String.valueOf(user.getId());

        Map<String, Object> body = new HashMap<>();
        body.put("access_token", accessToken);
        body.put("id_token", idToken);
        body.put("token_type", "Bearer");
        body.put("expires_in", 3600);

        return ResponseEntity.ok(body);
    }
}
