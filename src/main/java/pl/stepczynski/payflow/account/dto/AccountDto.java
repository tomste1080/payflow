package pl.stepczynski.payflow.account.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.stepczynski.payflow.account.AccountStatus;
import pl.stepczynski.payflow.account.AccountType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class AccountDto {
    private Long id;
    private String currency;
    private BigDecimal cashBalance;
    private AccountStatus accountStatus;
    private String accountNumber;
    private AccountType accountType;
    private LocalDateTime createdAt;
    private Long userId;
}
