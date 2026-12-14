package pl.stepczynski.payflow.account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUser_Id(Long userId);

    Optional<Account> findByAccountType(AccountType accountType);

    Optional<Account> findByUser_PhoneNumber(String userPhoneNumber);
}
