package pl.stepczynski.payflow.account;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.stepczynski.payflow.user.User;

import java.math.BigDecimal;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final AccountNumberGenerator accountNumberGenerator;

    public AccountService(AccountRepository accountRepository, AccountNumberGenerator accountNumberGenerator) {
        this.accountRepository = accountRepository;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    @Transactional
    public Account createAccount(User user) {
        Account account = new Account();
        account.setCurrency("PLN");
        account.setCashBalance(BigDecimal.ZERO);
        account.setAccountStatus(AccountStatus.ACTIVE);
        account.setAccountNumber(accountNumberGenerator.generate());
        account.setAccountType(AccountType.CUSTOMER);
        account.setUser(user);
        accountRepository.save(account);
        return account;
    }
}
