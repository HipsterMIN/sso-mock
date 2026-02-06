package kr.go.smes.sso.repository;

import kr.go.smes.sso.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByCi(String ci);
    Optional<User> findByDi(String di);
}
