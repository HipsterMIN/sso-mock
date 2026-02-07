package kr.go.smes.sso.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import kr.go.smes.sso.config.ClientRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClaimSelectionService {

    private static final Map<String, Set<String>> SCOPE_CLAIMS = Map.of(
            "openid", Set.of("sub"),
            "profile", Set.of("name"),
            "email", Set.of("email"),
            "phone", Set.of("phone_number"),
            "company", Set.of("member_type", "company"),
            "roles", Set.of("roles"),
            "ci", Set.of("ci"),
            "di", Set.of("di")
    );

    private final ClientRegistry clientRegistry;

    public Set<String> resolveEffectiveClaims(String clientId, String scope, String claimsParam) {
        Set<String> requestedScopes = parseScopes(scope);
        List<String> allowedScopes = clientRegistry.getAllowedScopes(clientId);
        if (!allowedScopes.isEmpty()) {
            requestedScopes.retainAll(allowedScopes);
        }

        Set<String> effectiveClaims = new LinkedHashSet<>(clientRegistry.getDefaultClaims(clientId));
        effectiveClaims.addAll(mapScopesToClaims(requestedScopes));
        effectiveClaims.addAll(parseClaimsParam(claimsParam));
        effectiveClaims.add("sub");

        List<String> allowedClaims = clientRegistry.getAllowedClaims(clientId);
        if (!allowedClaims.isEmpty()) {
            effectiveClaims.retainAll(allowedClaims);
        }

        return effectiveClaims;
    }

    private Set<String> parseScopes(String scope) {
        if (scope == null || scope.isBlank()) {
            return new LinkedHashSet<>();
        }
        return List.of(scope.split("\\s+")).stream()
                .filter(token -> !token.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<String> parseClaimsParam(String claimsParam) {
        if (claimsParam == null || claimsParam.isBlank()) {
            return new LinkedHashSet<>();
        }
        return List.of(claimsParam.split(",")).stream()
                .map(String::trim)
                .filter(token -> !token.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<String> mapScopesToClaims(Set<String> scopes) {
        Set<String> claims = new LinkedHashSet<>();
        for (String scope : scopes) {
            Set<String> mapped = SCOPE_CLAIMS.get(scope);
            if (mapped != null) {
                claims.addAll(mapped);
            }
        }
        return claims;
    }
}
