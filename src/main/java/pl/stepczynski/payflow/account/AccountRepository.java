package pl.stepczynski.payflow.account;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUser_Id(Long userId);

    Optional<Account> findByAccountType(AccountType accountType);

    Optional<Account> findByUser_PhoneNumber(String userPhoneNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT a.id FROM Account a WHERE a.user.id = :userId")
    Optional<Long> findAccountIdByUserId(@Param("userId") Long userid);

    @Query("SELECT a.id FROM Account a WHERE a.user.phoneNumber = :phoneNumber")
    Optional<Long> findAccountIdByUserPhoneNumber(@Param("phoneNumber") String phoneNumber);

    @Query("SELECT a.id FROM Account a WHERE a.accountType = :accountType")
    Optional<Long> findIdAccountByAccountType(@Param("accountType") AccountType accountType);
}
