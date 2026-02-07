package kr.go.smes.sso.controller;

import kr.go.smes.sso.domain.User;
import kr.go.smes.sso.jwt.JwtTokenProvider;
import kr.go.smes.sso.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class OAuthUserInfoController {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping("/userinfo")
    public ResponseEntity<?> userinfo(@RequestHeader("Authorization") String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String token = authorization.substring(7);
        Long userId;
        try {
            userId = jwtTokenProvider.parseAccessToken(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userRepository.findById(userId).orElseThrow();

        Map<String, Object> body = new HashMap<>();
        body.put("sub", String.valueOf(user.getId()));
        body.put("name", user.getName());
        body.put("email", user.getEmail());
        body.put("phone_number", user.getPhone());
        body.put("ci", user.getCi());
        body.put("di", user.getDi());

        return ResponseEntity.ok(body);
    }
}
