package kr.go.smes.sso.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kr.go.smes.sso.domain.CompanyMember;
import kr.go.smes.sso.domain.User;
import kr.go.smes.sso.repository.CompanyMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserInfoClaimsService {

    private final ObjectMapper objectMapper;
    private final CompanyMemberRepository companyMemberRepository;

    @Transactional(readOnly = true)
    public Map<String, Object> buildUserInfo(User user, Set<String> effectiveClaims) {
        Map<String, Object> response = new LinkedHashMap<>();
        Set<String> handled = new LinkedHashSet<>();

        response.put("sub", String.valueOf(user.getId()));
        handled.add("sub");

        putIfRequested(response, handled, "name", user.getName(), effectiveClaims);
        putIfRequested(response, handled, "email", user.getEmail(), effectiveClaims);
        putIfRequested(response, handled, "phone_number", user.getPhone(), effectiveClaims);
        putIfRequested(response, handled, "ci", user.getCi(), effectiveClaims);
        putIfRequested(response, handled, "di", user.getDi(), effectiveClaims);
        putIfRequested(response, handled, "member_type", user.getMemberType(), effectiveClaims);

        if (effectiveClaims.contains("roles") && user.getRoles() != null && !user.getRoles().isBlank()) {
            List<String> roles = List.of(user.getRoles().split(",")).stream()
                    .map(String::trim)
                    .filter(token -> !token.isBlank())
                    .toList();
            response.put("roles", roles);
            handled.add("roles");
        }

        // 개인 회원(INDIVIDUAL)인 경우: 연결된 기업 목록(linked_companies) 제공
        if ("INDIVIDUAL".equalsIgnoreCase(user.getMemberType())) {
            List<CompanyMember> members = companyMemberRepository.findAllByUser(user);
            if (!members.isEmpty()) {
                List<Map<String, Object>> linkedCompanies = new ArrayList<>();
                for (CompanyMember cm : members) {
                    Map<String, Object> info = new LinkedHashMap<>();
                    info.put("company_id", String.valueOf(cm.getCompany().getId()));
                    info.put("company_name", cm.getCompany().getCompanyName());
                    info.put("biz_no", cm.getCompany().getBizNo());
                    info.put("role", cm.getRole());
                    linkedCompanies.add(info);
                }
                response.put("linked_companies", linkedCompanies);
                handled.add("linked_companies");
            }
        } 
        // 기업 회원(CORPORATE)인 경우: 자신의 기업 정보 제공 (기존 로직 유지 또는 확장)
        else if (effectiveClaims.contains("company")) {
             Map<String, Object> company = buildCompanyProfile(user);
             if (!company.isEmpty()) {
                 response.put("company", company);
                 handled.add("company");
             }
        }

        Map<String, Object> extras = parseAttributes(user.getAttributesJson());
        for (String claim : effectiveClaims) {
            if (!handled.contains(claim) && extras.containsKey(claim)) {
                response.put(claim, extras.get(claim));
            }
        }

        return response;
    }

    private void putIfRequested(
            Map<String, Object> response,
            Set<String> handled,
            String claim,
            String value,
            Set<String> effectiveClaims
    ) {
        if (effectiveClaims.contains(claim) && value != null && !value.isBlank()) {
            response.put(claim, value);
            handled.add(claim);
        }
    }

    private Map<String, Object> buildCompanyProfile(User user) {
        Map<String, Object> company = new LinkedHashMap<>();
        if (user.getCompanyId() != null && !user.getCompanyId().isBlank()) {
            company.put("company_id", user.getCompanyId());
        }
        if (user.getCompanyName() != null && !user.getCompanyName().isBlank()) {
            company.put("company_name", user.getCompanyName());
        }
        if (user.getCompanyRegNo() != null && !user.getCompanyRegNo().isBlank()) {
            company.put("business_reg_no", user.getCompanyRegNo());
        }
        if (user.getCompanyIndustry() != null && !user.getCompanyIndustry().isBlank()) {
            company.put("industry", user.getCompanyIndustry());
        }
        if (user.getCompanySize() != null && !user.getCompanySize().isBlank()) {
            company.put("size", user.getCompanySize());
        }
        if (user.getCompanyRegion() != null && !user.getCompanyRegion().isBlank()) {
            company.put("region", user.getCompanyRegion());
        }
        return company;
    }

    private Map<String, Object> parseAttributes(String attributesJson) {
        if (attributesJson == null || attributesJson.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(attributesJson, new TypeReference<Map<String, Object>>() {});
        } catch (Exception ex) {
            return Map.of();
        }
    }
}
