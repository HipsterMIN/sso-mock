package kr.go.smes.sso.service;

import kr.go.smes.sso.domain.AuthCode;
import kr.go.smes.sso.domain.Company;
import kr.go.smes.sso.domain.CompanyMember;
import kr.go.smes.sso.domain.User;
import kr.go.smes.sso.domain.UserIdentity;
import kr.go.smes.sso.repository.AuthCodeRepository;
import kr.go.smes.sso.repository.CompanyMemberRepository;
import kr.go.smes.sso.repository.CompanyRepository;
import kr.go.smes.sso.repository.UserIdentityRepository;
import kr.go.smes.sso.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final CompanyRepository companyRepository;
    private final CompanyMemberRepository companyMemberRepository;

    @Transactional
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
        // 1. User 처리
        User user = userRepository.findByCi(ci)
                .or(() -> userRepository.findByDi(di))
                .orElseGet(() -> User.builder()
                        .ci(ci)
                        .di(di)
                        .build());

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
        
        user = userRepository.save(user);

        // 2. Company 및 CompanyMember 처리 (Mock 데이터 생성용)
        if (companyId != null && !companyId.isBlank()) {
            Company company = companyRepository.findByLoginId(companyId)
                    .orElseGet(() -> Company.builder()
                            .loginId(companyId)
                            .build());
            
            applyIfPresent(companyName, company::setCompanyName);
            applyIfPresent(companyRegNo, company::setBizNo);
            company.setStatus("ACTIVE");
            company = companyRepository.save(company);

            // 관계 설정
            // 이미 존재하는 관계인지 확인
            User finalUser = user;
            Company finalCompany = company;
            boolean exists = companyMemberRepository.findAllByUser(user).stream()
                    .anyMatch(cm -> cm.getCompany().getId().equals(finalCompany.getId()));

            if (!exists) {
                String role = "corporate".equalsIgnoreCase(memberType) ? "OWNER" : "MANAGER";
                CompanyMember member = CompanyMember.builder()
                        .user(finalUser)
                        .company(finalCompany)
                        .role(role)
                        .status("ACTIVE")
                        .build();
                companyMemberRepository.save(member);
            }
        }

        return user;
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
