package pl.stepczynski.payflow.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Override
    Optional<User> findById(Long aLong);

    boolean existsByEmail(String email);
    
    boolean existsByPhoneNumber(String phoneNumber);
}
