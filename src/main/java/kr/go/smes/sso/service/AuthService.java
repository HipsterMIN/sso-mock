package kr.go.smes.sso.service;

import kr.go.smes.sso.domain.AuthCode;
import kr.go.smes.sso.domain.User;
import kr.go.smes.sso.domain.UserIdentity;
import kr.go.smes.sso.repository.AuthCodeRepository;
import kr.go.smes.sso.repository.UserIdentityRepository;
import kr.go.smes.sso.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserIdentityRepository userIdentityRepository;
    private final AuthCodeRepository authCodeRepository;

    public User loginByCiDi(
            String ci,
            String di,
            String name,
            String email,
            String phone,
            String memberType,
            String roles,
            String companyId,
            String companyName,
            String companyRegNo,
            String companyIndustry,
            String companySize,
            String companyRegion,
            String attributesJson
    ) {
        Optional<User> existing = userRepository.findByCi(ci)
                .or(() -> userRepository.findByDi(di));

        if (existing.isPresent()) {
            User user = existing.get();
            applyIfPresent(ci, user::setCi);
            applyIfPresent(di, user::setDi);
            applyIfPresent(name, user::setName);
            applyIfPresent(email, user::setEmail);
            applyIfPresent(phone, user::setPhone);
            applyIfPresent(memberType, user::setMemberType);
            applyIfPresent(roles, user::setRoles);
            applyIfPresent(companyId, user::setCompanyId);
            applyIfPresent(companyName, user::setCompanyName);
            applyIfPresent(companyRegNo, user::setCompanyRegNo);
            applyIfPresent(companyIndustry, user::setCompanyIndustry);
            applyIfPresent(companySize, user::setCompanySize);
            applyIfPresent(companyRegion, user::setCompanyRegion);
            applyIfPresent(attributesJson, user::setAttributesJson);
            return userRepository.save(user);
        }

        return userRepository.save(
                User.builder()
                        .ci(ci)
                        .di(di)
                        .name(name)
                        .email(email)
                        .phone(phone)
                        .memberType(memberType)
                        .roles(roles)
                        .companyId(companyId)
                        .companyName(companyName)
                        .companyRegNo(companyRegNo)
                        .companyIndustry(companyIndustry)
                        .companySize(companySize)
                        .companyRegion(companyRegion)
                        .attributesJson(attributesJson)
                        .build()
        );
    }

    public User loginByProvider(String provider, String providerUserId, String name, String email) {
        return userIdentityRepository.findByProviderAndProviderUserId(provider, providerUserId)
                .map(UserIdentity::getUser)
                .orElseGet(() -> {
                    User user = userRepository.save(
                            User.builder()
                                    .name(name)
                                    .email(email)
                                    .build()
                    );
                    userIdentityRepository.save(
                            UserIdentity.builder()
                                    .provider(provider)
                                    .providerUserId(providerUserId)
                                    .user(user)
                                    .build()
                    );
                    return user;
                });
    }

    public String createAuthCode(Long userId, String clientId, String redirectUri, String scope, String claims) {
        String code = UUID.randomUUID().toString();
        AuthCode authCode = AuthCode.builder()
                .code(code)
                .userId(userId)
                .clientId(clientId)
                .redirectUri(redirectUri)
                .scope(scope)
                .claims(claims)
                .expiresAt(Instant.now().plusSeconds(300))
                .build();
        authCodeRepository.save(authCode);
        return code;
    }

    public Optional<AuthCode> consumeAuthCode(String code, String clientId, String redirectUri) {
        return authCodeRepository.findById(code)
                .filter(ac -> ac.getClientId().equals(clientId))
                .filter(ac -> ac.getRedirectUri().equals(redirectUri))
                .filter(ac -> ac.getExpiresAt().isAfter(Instant.now()))
                .map(ac -> {
                    authCodeRepository.delete(ac);
                    return ac;
                });
    }

    private void applyIfPresent(String value, Consumer<String> setter) {
        if (value != null && !value.isBlank()) {
            setter.accept(value);
        }
    }
}
