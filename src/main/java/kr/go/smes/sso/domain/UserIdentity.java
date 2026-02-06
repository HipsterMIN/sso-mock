package kr.go.smes.sso.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_identities")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserIdentity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String provider;         // kakao, naver, phone, cert, anyid 등
    private String providerUserId;   // sns id, di 등

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
