package kr.go.smes.sso.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "companies")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String loginId; // 기업 회원 로그인 ID (직접 로그인 시 사용)

    private String password; // 기업 회원 비밀번호

    private String companyName;
    private String bizNo; // 사업자 등록 번호

    private String representativeName; // 대표자명
    
    private String status; // ACTIVE, INACTIVE, PENDING
}
