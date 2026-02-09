package kr.go.smes.sso.controller;

import kr.go.smes.sso.config.ClientRegistry;
import kr.go.smes.sso.domain.User;
import kr.go.smes.sso.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Controller
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class OAuthAuthorizeController {

    private final AuthService authService;
    private final ClientRegistry clientRegistry;

    @GetMapping("/authorize")
    public String authorize(
            @RequestParam String response_type,
            @RequestParam("client_id") String clientId,
            @RequestParam("redirect_uri") String redirectUri,
            @RequestParam(required = false) String scope,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String claims,
            Model model
    ) {
        if (!"code".equals(response_type)) {
            throw new ResponseStatusException(BAD_REQUEST, "unsupported_response_type");
        }
        if (!clientRegistry.isClientAllowed(clientId)) {
            throw new ResponseStatusException(BAD_REQUEST, "invalid_client");
        }
        if (!clientRegistry.isRedirectUriAllowed(clientId, redirectUri)) {
            throw new ResponseStatusException(BAD_REQUEST, "invalid_redirect_uri");
        }
        if (!isScopeAllowed(clientId, scope)) {
            throw new ResponseStatusException(BAD_REQUEST, "invalid_scope");
        }
        model.addAttribute("clientId", clientId);
        model.addAttribute("redirectUri", redirectUri);
        model.addAttribute("state", state);
        model.addAttribute("scope", scope);
        model.addAttribute("claims", claims);
        return "login-form";
    }

    @PostMapping("/login-ci-di")
    public String loginByCiDi(
            @RequestParam String ci,
            @RequestParam String di,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam(required = false) String memberType,
            @RequestParam(required = false) String roles,
            @RequestParam(required = false) String companyId,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String companyRegNo,
            @RequestParam(required = false) String companyIndustry,
            @RequestParam(required = false) String companySize,
            @RequestParam(required = false) String companyRegion,
            @RequestParam(required = false) String attributesJson,
            @RequestParam String clientId,
            @RequestParam String redirectUri,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String scope,
            @RequestParam(required = false) String claims
    ) {
        if (!clientRegistry.isClientAllowed(clientId)) {
            throw new ResponseStatusException(BAD_REQUEST, "invalid_client");
        }
        if (!clientRegistry.isRedirectUriAllowed(clientId, redirectUri)) {
            throw new ResponseStatusException(BAD_REQUEST, "invalid_redirect_uri");
        }
        if (!isScopeAllowed(clientId, scope)) {
            throw new ResponseStatusException(BAD_REQUEST, "invalid_scope");
        }
        User user = authService.loginByCiDi(
                ci,
                di,
                name,
                email,
                phone,
                memberType,
                roles,
                companyId,
                companyName,
                companyRegNo,
                companyIndustry,
                companySize,
                companyRegion,
                attributesJson
        );
        String code = authService.createAuthCode(user.getId(), clientId, redirectUri, scope, claims);

        String redirect = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("code", code)
                .queryParamIfPresent("state", java.util.Optional.ofNullable(state))
                .toUriString();

        return "redirect:" + redirect;
    }

    @PostMapping("/login-provider")
    public String loginByProvider(
            @RequestParam String provider,
            @RequestParam String providerUserId,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String clientId,
            @RequestParam String redirectUri,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String scope,
            @RequestParam(required = false) String claims
    ) {
        if (!clientRegistry.isClientAllowed(clientId)) {
            throw new ResponseStatusException(BAD_REQUEST, "invalid_client");
        }
        if (!clientRegistry.isRedirectUriAllowed(clientId, redirectUri)) {
            throw new ResponseStatusException(BAD_REQUEST, "invalid_redirect_uri");
        }
        if (!isScopeAllowed(clientId, scope)) {
            throw new ResponseStatusException(BAD_REQUEST, "invalid_scope");
        }

        // 1. SNS 정보로 로그인/가입 처리
        User user = authService.loginByProvider(provider, providerUserId, name, email);

        // 2. Auth Code 발급
        String code = authService.createAuthCode(user.getId(), clientId, redirectUri, scope, claims);

        // 3. 리다이렉트
        String redirect = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("code", code)
                .queryParamIfPresent("state", java.util.Optional.ofNullable(state))
                .toUriString();

        return "redirect:" + redirect;
    }

    private boolean isScopeAllowed(String clientId, String scope) {
        if (scope == null || scope.isBlank()) {
            return true;
        }
        java.util.List<String> allowedScopes = clientRegistry.getAllowedScopes(clientId);
        if (allowedScopes.isEmpty()) {
            return true;
        }
        for (String token : scope.split("\\s+")) {
            if (!token.isBlank() && !allowedScopes.contains(token)) {
                return false;
            }
        }
        return true;
    }
}
