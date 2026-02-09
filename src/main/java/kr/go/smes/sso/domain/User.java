package kr.go.smes.sso.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;          // sub

    private String name;
    private String email;
    private String phone;

    private String ci;
    private String di;

    private String memberType;
    private String roles;

    private String companyId;
    private String companyName;
    private String companyRegNo;
    private String companyIndustry;
    private String companySize;
    private String companyRegion;

    @Column(columnDefinition = "TEXT")
    private String attributesJson;
}
