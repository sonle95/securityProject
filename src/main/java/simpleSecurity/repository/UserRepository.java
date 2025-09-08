package simpleSecurity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import simpleSecurity.entity.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<simpleSecurity.entity.User, Long> {
    boolean existsByUsername(String name);
    Optional<User> findByUsername(String username);
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
}
