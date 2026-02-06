package kr.go.smes.sso.controller;

import kr.go.smes.sso.domain.User;
import kr.go.smes.sso.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class OAuthAuthorizeController {

    private final AuthService authService;

    @GetMapping("/authorize")
    public String authorize(
            @RequestParam String response_type,
            @RequestParam("client_id") String clientId,
            @RequestParam("redirect_uri") String redirectUri,
            @RequestParam(required = false) String scope,
            @RequestParam(required = false) String state,
            Model model
    ) {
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
        User user = authService.loginByCiDi(ci, di, name, email, phone);
        String code = authService.createAuthCode(user.getId(), clientId);

        String redirect = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("code", code)
                .queryParamIfPresent("state", java.util.Optional.ofNullable(state))
                .toUriString();

        return "redirect:" + redirect;
    }
}
