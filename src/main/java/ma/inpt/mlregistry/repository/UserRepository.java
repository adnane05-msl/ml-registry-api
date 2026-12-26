package ma.inpt.mlregistry.repository;

import ma.inpt.mlregistry.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository
        extends JpaRepository<User, String> {

    boolean existsByEmail(String email);
}