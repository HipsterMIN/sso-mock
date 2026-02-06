package kr.go.smes.sso.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import kr.go.smes.sso.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    @Value("${mockidp.jwt.secret}")
    private String secret;

    @Value("${mockidp.jwt.issuer}")
    private String issuer;

    @Value("${mockidp.jwt.access-token-validity-seconds}")
    private long validitySeconds;

    public String createIdToken(User user, String clientId) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(validitySeconds);

        return Jwts.builder()
                .setIssuer(issuer)
                .setAudience(clientId)
                .setSubject(String.valueOf(user.getId()))
                .claim("name", user.getName())
                .claim("email", user.getEmail())
                .claim("phone_number", user.getPhone())
                .claim("ci", user.getCi())
                .claim("di", user.getDi())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();
    }
}
