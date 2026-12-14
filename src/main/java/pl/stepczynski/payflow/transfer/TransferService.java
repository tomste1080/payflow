package pl.stepczynski.payflow.transfer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.stepczynski.payflow.account.Account;
import pl.stepczynski.payflow.account.AccountRepository;
import pl.stepczynski.payflow.account.AccountStatus;
import pl.stepczynski.payflow.account.AccountType;
import pl.stepczynski.payflow.exception.*;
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
    public TransferDto transfer(Long fromUserId, String phoneNumber, BigDecimal sum, String idempotencyKey, String title) {
        Optional<Transfer> byIdempotencyKey = transferRepository.findByIdempotencyKeyAndUser_Id(idempotencyKey, fromUserId);
        if (byIdempotencyKey.isPresent()) {
            return TransferDtoMapper.toDto(byIdempotencyKey.get());
        }
        Account fromAccount = findUserAccount(fromUserId);
        Account toAccount = findAccountByPhoneNumber(phoneNumber);
        checkConditions(fromAccount, toAccount, sum);
        BigDecimal fromAccountCashBalanceAfterTransfer = fromAccount.getCashBalance().subtract(sum);
        BigDecimal toAccountCashBalanceAfterTransfer = toAccount.getCashBalance().add(sum);
        fromAccount.setCashBalance(fromAccountCashBalanceAfterTransfer);
        toAccount.setCashBalance(toAccountCashBalanceAfterTransfer);
        Transfer transfer = createTransfer(sum, fromAccount, toAccount, fromAccount.getUser(), TransferType.TRANSFER, idempotencyKey, title);
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        transferRepository.save(transfer);
        LedgerEntry fromAccountLedgerEntry = createLedgerEntry(sum.negate(), fromAccountCashBalanceAfterTransfer, transfer, fromAccount);
        LedgerEntry toAccountLedgerEntry = createLedgerEntry(sum, toAccountCashBalanceAfterTransfer, transfer, toAccount);
        ledgerEntryRepository.save(fromAccountLedgerEntry);
        ledgerEntryRepository.save(toAccountLedgerEntry);
        return TransferDtoMapper.toDto(transfer);
    }

    private void checkConditions(Account fromAccount, Account toAccount, BigDecimal sum) {
        if (fromAccount.getCashBalance().compareTo(sum) < 0) {
            throw new NotEnoughCashBalanceException("Not enough cash to execute transfer");
        }
        if (fromAccount.getAccountStatus() != AccountStatus.ACTIVE || toAccount.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UserAccountStatusException("User account is blocked");
        }
        if (fromAccount.getId().equals(toAccount.getId())) {
            throw new SameTransferAccountException("Sender and recipient couldn't be the same");
        }
        if (!toAccount.getAccountType().equals(AccountType.CUSTOMER)) {
            throw new InvalidRecipientAccountException("You can transfer cash only to customer");
        }
    }

    private Account findAccountByPhoneNumber(String phoneNumber) {
        return accountRepository.findByUser_PhoneNumber(phoneNumber)
                .orElseThrow(() -> new AccountNotFoundException("Couldn't find account by phone number: " + phoneNumber));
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
        Transfer transfer = createTransfer(sum, internalAccount, userAccount, userAccount.getUser(), TransferType.TOP_UP, idempotencyKey, title);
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
                                    TransferType transferType,
                                    String idempotencyKey,
                                    String title) {
        Transfer transfer = new Transfer();
        transfer.setTransferType(transferType);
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
