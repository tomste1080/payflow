package pl.stepczynski.payflow.account;

import pl.stepczynski.payflow.account.dto.AccountDto;

public class AccountDtoMapper {
    static AccountDto toDto(Account account) {
        AccountDto accountDto = new AccountDto();
        accountDto.setId(account.getId());
        accountDto.setCurrency(account.getCurrency());
        accountDto.setCashBalance(account.getCashBalance());
        accountDto.setAccountStatus(account.getAccountStatus());
        accountDto.setAccountNumber(account.getAccountNumber());
        accountDto.setAccountType(account.getAccountType());
        accountDto.setCreatedAt(account.getCreatedAt());
        accountDto.setUserId(account.getUser().getId());
        return accountDto;
    }
}
