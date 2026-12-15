package pl.stepczynski.payflow.ledger_entry;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.stepczynski.payflow.account.AccountRepository;
import pl.stepczynski.payflow.exception.AccountNotFoundException;
import pl.stepczynski.payflow.ledger_entry.dto.LedgerEntryDto;

@Service
public class LedgerEntryService {
    private final LedgerEntryRepository ledgerEntryRepository;
    private final AccountRepository accountRepository;

    public LedgerEntryService(LedgerEntryRepository ledgerEntryRepository, AccountRepository accountRepository) {
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public Page<LedgerEntryDto> getHistory(Long userId, Pageable pageable) {
        Long accountId = accountRepository.findAccountIdByUserId(userId)
                .orElseThrow(() -> new AccountNotFoundException("Couldn't find account with user ID: " + userId));
        Page<LedgerEntry> accountsPage = ledgerEntryRepository.findByAccount_Id(accountId, pageable);
        return accountsPage.map(LedgerEntryDtoMapper::toDto);
    }
}
