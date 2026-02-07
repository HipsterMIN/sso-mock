package kr.go.smes.sso.jwt;

import io.jsonwebtoken.Claims;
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
        return createToken(user, clientId, "id_token");
    }

    public String createAccessToken(User user, String clientId, String scope, String claims) {
        return createToken(user, clientId, "access_token", scope, claims);
    }

    public long getAccessTokenValiditySeconds() {
        return validitySeconds;
    }

    public Claims parseAccessTokenClaims(String token) {
        Claims claims = parseToken(token);
        String tokenType = claims.get("token_type", String.class);
        if (!"access_token".equals(tokenType)) {
            throw new IllegalArgumentException("token_type is not access_token");
        }
        return claims;
    }

    public Long parseAccessToken(String token) {
        Claims claims = parseAccessTokenClaims(token);
        return Long.valueOf(claims.getSubject());
    }

    private String createToken(User user, String clientId, String tokenType) {
        return createToken(user, clientId, tokenType, null, null);
    }

    private String createToken(User user, String clientId, String tokenType, String scope, String claims) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(validitySeconds);

        io.jsonwebtoken.JwtBuilder builder = Jwts.builder()
                .setIssuer(issuer)
                .setAudience(clientId)
                .setSubject(String.valueOf(user.getId()))
                .claim("token_type", tokenType)
                .claim("name", user.getName())
                .claim("email", user.getEmail())
                .claim("phone_number", user.getPhone())
                .claim("ci", user.getCi())
                .claim("di", user.getDi())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256);

        if ("access_token".equals(tokenType)) {
            if (scope != null && !scope.isBlank()) {
                builder.claim("scope", scope);
            }
            if (claims != null && !claims.isBlank()) {
                builder.claim("claims", claims);
            }
        }

        return builder.compact();
    }

    private Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .requireIssuer(issuer)
                .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
