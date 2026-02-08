package kr.go.smes.sso.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "company_members")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyMember {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    // OWNER(대표), MANAGER(담당자)
    private String role;

    // ACTIVE, PENDING(초대/승인대기)
    private String status;
}
