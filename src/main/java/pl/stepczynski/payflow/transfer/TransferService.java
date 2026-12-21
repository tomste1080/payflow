package pl.stepczynski.payflow.transfer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.stepczynski.payflow.account.Account;
import pl.stepczynski.payflow.account.AccountRepository;
import pl.stepczynski.payflow.account.AccountStatus;
import pl.stepczynski.payflow.account.AccountType;
import pl.stepczynski.payflow.exception.*;
import pl.stepczynski.payflow.ledger_entry.LedgerEntry;
import pl.stepczynski.payflow.ledger_entry.LedgerEntryRepository;
import pl.stepczynski.payflow.notification.TransferCompletedEvent;
import pl.stepczynski.payflow.transfer.dto.TransferDto;
import pl.stepczynski.payflow.user.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class TransferService {
    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final TransferRepository transferRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Value("${payflow.limits.daily-transfer}")
    private  BigDecimal dailyLimit;

    public TransferService(AccountRepository accountRepository,
                           LedgerEntryRepository ledgerEntryRepository,
                           TransferRepository transferRepository,
                           ApplicationEventPublisher applicationEventPublisher) {
        this.accountRepository = accountRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.transferRepository = transferRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    private LocalDateTime getStartOfDay() {
        ZoneId warsaw = ZoneId.of("Europe/Warsaw");
        return LocalDate.now(warsaw)
                .atStartOfDay(warsaw)
                .withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }

    public void checkDailyLimit(Account fromAccount, BigDecimal sum) {
        LocalDateTime startOfDay = getStartOfDay();
        BigDecimal sumFromDay = transferRepository.sumTransferSince(fromAccount.getId(), TransferType.TRANSFER, TransferStatus.COMPLETED, startOfDay);
        BigDecimal totalSum = sumFromDay.add(sum);
        if (totalSum.compareTo(dailyLimit) > 0) {
            throw new DailyLimitExceedException("Daily transfer limit exceeded");
        }
    }

    @Transactional
    public TransferDto transfer(Long fromUserId, String phoneNumber, BigDecimal sum, String idempotencyKey, String title) {
        Optional<Transfer> byIdempotencyKey = transferRepository.findByIdempotencyKeyAndUser_Id(idempotencyKey, fromUserId);
        if (byIdempotencyKey.isPresent()) {
            return TransferDtoMapper.toDto(byIdempotencyKey.get());
        }
        Long accountIdByUserId = findAccountIdByUserId(fromUserId);
        Long accountIdByPhoneNumber = findAccountIdByUserPhoneNumber(phoneNumber);
        if (accountIdByUserId.equals(accountIdByPhoneNumber)) {
            throw new SameTransferAccountException("Sender and recipient couldn't be the same");
        }
        Map<Long, Account> accountMap = lockAccounts(accountIdByUserId, accountIdByPhoneNumber);
        Account fromAccount = accountMap.get(accountIdByUserId);
        Account toAccount = accountMap.get(accountIdByPhoneNumber);
        checkConditions(fromAccount, toAccount, sum);
        checkDailyLimit(fromAccount, sum);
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
        TransferCompletedEvent transferEvent = new TransferCompletedEvent(transfer.getId(), fromUserId,
                toAccount.getUser().getId(), transfer.getAmount(), transfer.getCurrency(), transfer.getTitle(), LocalDateTime.now());
        applicationEventPublisher.publishEvent(transferEvent);
        return TransferDtoMapper.toDto(transfer);
    }

    private void checkConditions(Account fromAccount, Account toAccount, BigDecimal sum) {
        if (fromAccount.getCashBalance().compareTo(sum) < 0) {
            throw new NotEnoughCashBalanceException("Not enough cash to execute transfer");
        }
        if (fromAccount.getAccountStatus() != AccountStatus.ACTIVE || toAccount.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UserAccountStatusException("User account is blocked");
        }
        if (!toAccount.getAccountType().equals(AccountType.CUSTOMER)) {
            throw new InvalidRecipientAccountException("You can transfer cash only to customer");
        }
    }

    private Long findAccountIdByUserId(Long userId) {
        return accountRepository.findAccountIdByUserId(userId)
                .orElseThrow(() -> new AccountNotFoundException("Couldn't find account ID with user ID: " + userId));
    }

    private Long findAccountIdByUserPhoneNumber(String phoneNumber) {
        return accountRepository.findAccountIdByUserPhoneNumber(phoneNumber)
                .orElseThrow(() -> new AccountNotFoundException("Couldn't find account ID with phone number: " + phoneNumber));
    }

    private Long findInternalAccountId() {
        return accountRepository.findIdAccountByAccountType(AccountType.INTERNAL)
                .orElseThrow(() -> new AccountNotFoundException("Couldn't find account ID with account type: " + AccountType.INTERNAL));
    }

    private Map<Long, Account> lockAccounts(Long firstId, Long secondId) {
        long min = Math.min(firstId, secondId);
        long max = Math.max(firstId, secondId);
        Account minIdAccount = accountRepository.findByIdForUpdate(min)
                .orElseThrow(() -> new AccountNotFoundException("Couldn't find account with ID: " + min));
        Account maxIdAccount = accountRepository.findByIdForUpdate(max)
                .orElseThrow(() -> new AccountNotFoundException("Couldn't find account with ID: " + max));
        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(min, minIdAccount);
        accountMap.put(max, maxIdAccount);
        return accountMap;
    }

    @Transactional
    public TransferDto topUp(Long userId, BigDecimal sum, String idempotencyKey, String title) {
        Optional<Transfer> byIdempotencyKey = transferRepository.findByIdempotencyKeyAndUser_Id(idempotencyKey, userId);
        if (byIdempotencyKey.isPresent()) {
            return TransferDtoMapper.toDto(byIdempotencyKey.get());
        }
        Long accountIdByUserId = findAccountIdByUserId(userId);
        Long internalAccountId = findInternalAccountId();
        if (accountIdByUserId.equals(internalAccountId)) {
            throw new SameTransferAccountException("Sender and recipient couldn't be the same");
        }
        Map<Long, Account> accountMap = lockAccounts(accountIdByUserId, internalAccountId);
        Account userAccount = accountMap.get(accountIdByUserId);
        Account internalAccount = accountMap.get(internalAccountId);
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
