package pl.stepczynski.payflow.transfer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.stepczynski.payflow.account.Account;
import pl.stepczynski.payflow.account.AccountRepository;
import pl.stepczynski.payflow.account.AccountStatus;
import pl.stepczynski.payflow.account.AccountType;
import pl.stepczynski.payflow.exception.AccountNotFoundException;
import pl.stepczynski.payflow.exception.UserAccountStatusException;
import pl.stepczynski.payflow.ledger_entry.LedgerEntry;
import pl.stepczynski.payflow.ledger_entry.LedgerEntryRepository;
import pl.stepczynski.payflow.transfer.dto.TransferDto;
import pl.stepczynski.payflow.user.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class TransferService {
    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final TransferRepository transferRepository;

    public TransferService(AccountRepository accountRepository,
                           LedgerEntryRepository ledgerEntryRepository,
                           TransferRepository transferRepository) {
        this.accountRepository = accountRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public TransferDto topUp(Long userId, BigDecimal sum, String idempotencyKey, String title) {
        Optional<Transfer> byIdempotencyKey = transferRepository.findByIdempotencyKeyAndUser_Id(idempotencyKey, userId);
        if (byIdempotencyKey.isPresent()) {
            return TransferDtoMapper.toDto(byIdempotencyKey.get());
        }
        Account internalAccount = findInternalAccount();
        Account userAccount = findUserAccount(userId);
        checkUserAccountStatus(userAccount.getAccountStatus());
        internalAccount.setCashBalance(internalAccount.getCashBalance().subtract(sum));
        userAccount.setCashBalance(userAccount.getCashBalance().add(sum));
        accountRepository.save(internalAccount);
        accountRepository.save(userAccount);
        Transfer transfer = createTransfer(sum, internalAccount, userAccount, userAccount.getUser(), idempotencyKey, title);
        LedgerEntry userLedgerEntry = createLedgerEntry(sum, userAccount.getCashBalance(), transfer, userAccount);
        LedgerEntry internalLedgerEntry = createLedgerEntry(sum.multiply(new BigDecimal(-1)), internalAccount.getCashBalance(), transfer, internalAccount);
        transferRepository.save(transfer);
        ledgerEntryRepository.save(userLedgerEntry);
        ledgerEntryRepository.save(internalLedgerEntry);
        return TransferDtoMapper.toDto(transfer);
    }

    private Transfer createTransfer(BigDecimal sum,
                                    Account fromAccount,
                                    Account toAccount,
                                    User initiatedBy,
                                    String idempotencyKey,
                                    String title) {
        Transfer transfer = new Transfer();
        transfer.setTransferType(TransferType.TOP_UP);
        transfer.setTransferStatus(TransferStatus.COMPLETED);
        transfer.setAmount(sum);
        transfer.setCurrency("PLN");
        transfer.setTitle(title);
        transfer.setIdempotencyKey(idempotencyKey);
        transfer.setToAccount(toAccount);
        transfer.setFromAccount(fromAccount);
        transfer.setCompletedAt(LocalDateTime.now());
        transfer.setUser(initiatedBy);
        return transfer;
    }

    private Account findInternalAccount() {
        return accountRepository.findByAccountType(AccountType.INTERNAL)
                .orElseThrow(() -> new AccountNotFoundException("Couldn't find internal account"));
    }

    private Account findUserAccount(Long userId) {
        return  accountRepository.findByUser_Id(userId)
                .orElseThrow(() -> new AccountNotFoundException("Couldn't find account"));
    }

    private LedgerEntry createLedgerEntry(BigDecimal sum, BigDecimal cashBalanceAfter, Transfer transfer, Account account) {
        LedgerEntry userLedgerEntry = new LedgerEntry();
        userLedgerEntry.setAmount(sum);
        userLedgerEntry.setCashBalanceAfter(cashBalanceAfter);
        userLedgerEntry.setTransfer(transfer);
        userLedgerEntry.setAccount(account);
        return userLedgerEntry;
    }

    private void checkUserAccountStatus(AccountStatus accountStatus) {
        if (!accountStatus.equals(AccountStatus.ACTIVE)) {
            throw new UserAccountStatusException("User account is blocked");
        }
    }
}
