package kr.go.smes.sso.repository;

import java.util.List;
import kr.go.smes.sso.domain.CompanyMember;
import kr.go.smes.sso.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CompanyMemberRepository extends JpaRepository<CompanyMember, Long> {
    
    @Query("SELECT cm FROM CompanyMember cm JOIN FETCH cm.company WHERE cm.user = :user AND cm.status = 'ACTIVE'")
    List<CompanyMember> findAllByUser(@Param("user") User user);
}
