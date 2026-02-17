package springSecurity.SpringSecurity.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import springSecurity.SpringSecurity.Entity.user;

import java.util.Optional;

public interface userRepository extends JpaRepository<user,Long> {
    Optional<user> findByEmail(String email);
}
