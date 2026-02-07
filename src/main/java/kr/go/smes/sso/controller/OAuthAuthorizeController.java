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
        model.addAttribute("clientId", clientId);
        model.addAttribute("redirectUri", redirectUri);
        model.addAttribute("state", state);
        return "login-form";
    }

    @PostMapping("/login-ci-di")
    public String loginByCiDi(
            @RequestParam String ci,
            @RequestParam String di,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String clientId,
            @RequestParam String redirectUri,
            @RequestParam(required = false) String state
    ) {
        if (!clientRegistry.isClientAllowed(clientId)) {
            throw new ResponseStatusException(BAD_REQUEST, "invalid_client");
        }
        if (!clientRegistry.isRedirectUriAllowed(clientId, redirectUri)) {
            throw new ResponseStatusException(BAD_REQUEST, "invalid_redirect_uri");
        }
        User user = authService.loginByCiDi(ci, di, name, email, phone);
        String code = authService.createAuthCode(user.getId(), clientId, redirectUri);

        String redirect = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("code", code)
                .queryParamIfPresent("state", java.util.Optional.ofNullable(state))
                .toUriString();

        return "redirect:" + redirect;
    }
}
