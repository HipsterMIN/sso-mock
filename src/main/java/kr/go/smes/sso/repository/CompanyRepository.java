package kr.go.smes.sso.repository;

import java.util.Optional;
import kr.go.smes.sso.domain.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByLoginId(String loginId);
}
