package kr.go.smes.sso.controller;

import io.jsonwebtoken.Claims;
import java.util.Map;
import java.util.Set;
import kr.go.smes.sso.domain.User;
import kr.go.smes.sso.jwt.JwtTokenProvider;
import kr.go.smes.sso.repository.UserRepository;
import kr.go.smes.sso.service.ClaimSelectionService;
import kr.go.smes.sso.service.UserInfoClaimsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class OAuthUserInfoController {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final ClaimSelectionService claimSelectionService;
    private final UserInfoClaimsService userInfoClaimsService;

    @GetMapping("/userinfo")
    public ResponseEntity<?> userinfo(@RequestHeader("Authorization") String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String token = authorization.substring(7);
        Claims claims;
        try {
            claims = jwtTokenProvider.parseAccessTokenClaims(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String clientId = claims.getAudience();
        if (clientId == null || clientId.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Long userId = Long.valueOf(claims.getSubject());
        User user = userRepository.findById(userId).orElseThrow();

        String scope = claims.get("scope", String.class);
        String claimsParam = claims.get("claims", String.class);
        Set<String> effectiveClaims = claimSelectionService.resolveEffectiveClaims(clientId, scope, claimsParam);
        Map<String, Object> body = userInfoClaimsService.buildUserInfo(user, effectiveClaims);

        return ResponseEntity.ok(body);
    }
}
