package kr.go.smes.sso.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "auth_codes")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthCode {

    @Id
    private String code;

    private Long userId;
    private String clientId;
    private String redirectUri;
    private String scope;
    private String claims;
    private Instant expiresAt;
}
