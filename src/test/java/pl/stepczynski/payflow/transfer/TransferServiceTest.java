package pl.stepczynski.payflow.transfer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import pl.stepczynski.payflow.account.Account;
import pl.stepczynski.payflow.account.AccountRepository;
import pl.stepczynski.payflow.account.AccountStatus;
import pl.stepczynski.payflow.account.AccountType;
import pl.stepczynski.payflow.exception.*;
import pl.stepczynski.payflow.ledger_entry.LedgerEntryRepository;
import pl.stepczynski.payflow.transfer.dto.TransferDto;
import pl.stepczynski.payflow.user.User;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransferServiceTest {
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private LedgerEntryRepository ledgerEntryRepository;
    @Mock
    private TransferRepository transferRepository;
    @Mock
    ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private TransferService transferService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(transferService, "dailyLimit", new BigDecimal("50000"));
    }

    @Test
    void shouldThrowWhenSenderHasNotEnoughBalance() {

        Account sender = createAccount(10L, new BigDecimal("100"), AccountStatus.ACTIVE, AccountType.CUSTOMER);
        Account recipient = createAccount(20L, BigDecimal.ZERO, AccountStatus.ACTIVE, AccountType.CUSTOMER);


        when(transferRepository.findByIdempotencyKeyAndUser_Id("key-1", 1L))
                .thenReturn(Optional.empty());
        when(accountRepository.findAccountIdByUserId(1L))
                .thenReturn(Optional.of(10L));
        when(accountRepository.findAccountIdByUserPhoneNumber("123456789"))
                .thenReturn(Optional.of(20L));
        when(accountRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(sender));
        when(accountRepository.findByIdForUpdate(20L))
                .thenReturn(Optional.of(recipient));

        assertThrows(NotEnoughCashBalanceException.class, () -> transferService.transfer(
                1L, "123456789", new BigDecimal("300"), "key-1", "przelew"
        ));
        verify(transferRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenSenderAndRecipientAreTheSame() {
        when(transferRepository.findByIdempotencyKeyAndUser_Id("key-1",1L))
                .thenReturn(Optional.empty());
        when(accountRepository.findAccountIdByUserId(1L))
                .thenReturn(Optional.of(10L));
        when(accountRepository.findAccountIdByUserPhoneNumber("123456789"))
                .thenReturn(Optional.of(10L));


        assertThrows(SameTransferAccountException.class, () -> transferService.transfer(
                1L, "123456789", new BigDecimal("100"), "key-1", "przelew"
        ));
        verify(accountRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void shouldThrowWhenUserAccountStatusIsBlocked() {
        Account sender = createAccount(10L, new BigDecimal("100"), AccountStatus.BLOCKED, AccountType.CUSTOMER);
        Account recipient = createAccount(20L, new BigDecimal("100"), AccountStatus.ACTIVE, AccountType.CUSTOMER);

        when(transferRepository.findByIdempotencyKeyAndUser_Id("key-1", 1L))
                .thenReturn(Optional.empty());
        when(accountRepository.findAccountIdByUserId(1L))
                .thenReturn(Optional.of(10L));
        when(accountRepository.findAccountIdByUserPhoneNumber("123456789"))
                .thenReturn(Optional.of(20L));
        when(accountRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(sender));
        when(accountRepository.findByIdForUpdate(20L))
                .thenReturn(Optional.of(recipient));

        assertThrows(UserAccountStatusException.class, () -> transferService.transfer(
                1L, "123456789", new BigDecimal("50"), "key-1", "przelew"
        ));
        verify(transferRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenRecipientIsInternalAccount() {
        Account sender = createAccount(10L, new BigDecimal("100"), AccountStatus.ACTIVE, AccountType.CUSTOMER);
        Account recipient = createAccount(20L, BigDecimal.ZERO, AccountStatus.ACTIVE, AccountType.INTERNAL);


        when(transferRepository.findByIdempotencyKeyAndUser_Id("key-1", 1L))
                .thenReturn(Optional.empty());
        when(accountRepository.findAccountIdByUserId(1L))
                .thenReturn(Optional.of(10L));
        when(accountRepository.findAccountIdByUserPhoneNumber("123456789"))
                .thenReturn(Optional.of(20L));
        when(accountRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(sender));
        when(accountRepository.findByIdForUpdate(20L))
                .thenReturn(Optional.of(recipient));

        assertThrows(InvalidRecipientAccountException.class, () -> transferService.transfer(
                1L, "123456789", new BigDecimal("50"), "key-1", "przelew"
        ));
        verify(transferRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenDailyLimitExceed() {
        Account sender = createAccount(10L, new BigDecimal("100"), AccountStatus.ACTIVE, AccountType.CUSTOMER);
        Account recipient = createAccount(20L, BigDecimal.ZERO, AccountStatus.ACTIVE, AccountType.CUSTOMER);

        when(transferRepository.findByIdempotencyKeyAndUser_Id("key-1", 1L))
                .thenReturn(Optional.empty());
        when(accountRepository.findAccountIdByUserId(1L))
                .thenReturn(Optional.of(10L));
        when(accountRepository.findAccountIdByUserPhoneNumber("123456789"))
                .thenReturn(Optional.of(20L));
        when(accountRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(sender));
        when(accountRepository.findByIdForUpdate(20L))
                .thenReturn(Optional.of(recipient));
        when(transferRepository.sumTransferSince(eq(10L), eq(TransferType.TRANSFER), eq(TransferStatus.COMPLETED), any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("49980"));

        assertThrows(DailyLimitExceedException.class, () -> transferService.transfer(
                1L, "123456789", new BigDecimal("100"), "key-1", "przelew"
        ));
        verify(transferRepository, never()).save(any());
    }

    @Test
    void shouldReturnTransferWithExistKey() {
        User user = new User();
        user.setId(1L);
        user.setPhoneNumber("123456789");

        Account sender = createAccount(10L, new BigDecimal("100"), AccountStatus.ACTIVE, AccountType.CUSTOMER);
        Account recipient = createAccount(20L, BigDecimal.ZERO, AccountStatus.ACTIVE, AccountType.CUSTOMER);

        Transfer transfer = new Transfer();
        transfer.setTransferType(TransferType.TRANSFER);
        transfer.setTransferStatus(TransferStatus.COMPLETED);
        transfer.setAmount(new BigDecimal("50"));
        transfer.setCurrency("PLN");
        transfer.setTitle("Przelew");
        transfer.setCompletedAt(LocalDateTime.now());
        transfer.setFromAccount(sender);
        transfer.setToAccount(recipient);
        transfer.setUser(user);
        transfer.setId(5L);
        transfer.setIdempotencyKey("key-1");

        when(transferRepository.findByIdempotencyKeyAndUser_Id("key-1", 1L))
                .thenReturn(Optional.of(transfer));

        TransferDto transferDto = transferService.transfer(1L, "123456789", new BigDecimal("50"), "key-1", "przelew1");

        assertEquals(transfer.getId(), transferDto.getId());
        assertEquals(transfer.getIdempotencyKey(), transferDto.getIdempotencyKey());
        assertEquals(transfer.getAmount(), transferDto.getAmount());
        assertEquals(transfer.getTitle(), transferDto.getTitle());

        verify(accountRepository, never()).findByIdForUpdate(any());
        verify(transferRepository, never()).save(any());
    }

    @Test
    void shouldExecuteTransfer() {
        Account sender = createAccount(10L, new BigDecimal("100"), AccountStatus.ACTIVE, AccountType.CUSTOMER);
        Account recipient = createAccount(20L, BigDecimal.ZERO, AccountStatus.ACTIVE, AccountType.CUSTOMER);

        User user = new User();
        user.setId(1L);

        User recipientUser = new User();
        recipientUser.setId(2L);
        recipient.setUser(recipientUser);

        sender.setUser(user);

        when(transferRepository.findByIdempotencyKeyAndUser_Id("key-1", 1L))
                .thenReturn(Optional.empty());
        when(accountRepository.findAccountIdByUserId(1L))
                .thenReturn(Optional.of(10L));
        when(accountRepository.findAccountIdByUserPhoneNumber("123456789"))
                .thenReturn(Optional.of(20L));
        when(accountRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(sender));
        when(accountRepository.findByIdForUpdate(20L))
                .thenReturn(Optional.of(recipient));
        when(transferRepository.sumTransferSince(eq(10L), eq(TransferType.TRANSFER), eq(TransferStatus.COMPLETED), any(LocalDateTime.class)))
                .thenReturn(BigDecimal.ZERO);

        transferService.transfer(1L, "123456789", new BigDecimal("100"), "key-1", "przelew");

        assertEquals(BigDecimal.ZERO, sender.getCashBalance());
        assertEquals(new BigDecimal("100"), recipient.getCashBalance());

        verify(transferRepository).save(any());
        verify(ledgerEntryRepository, times(2)).save(any());
    }

    @Test
    void shouldExecuteTopUp() {
        Account internal = createAccount(10L, BigDecimal.ZERO, AccountStatus.ACTIVE, AccountType.INTERNAL);
        Account recipient = createAccount(20L, BigDecimal.ZERO, AccountStatus.ACTIVE, AccountType.CUSTOMER);

        User user = new User();
        user.setId(1L);
        recipient.setUser(user);

        Transfer transfer = new Transfer();
        transfer.setId(5L);
        transfer.setAmount(new BigDecimal("100"));
        transfer.setTitle("doładowanie");
        transfer.setTransferStatus(TransferStatus.COMPLETED);
        transfer.setTransferType(TransferType.TOP_UP);
        transfer.setFromAccount(internal);
        transfer.setToAccount(recipient);

        when(transferRepository.findByIdempotencyKeyAndUser_Id("key-1", 1L))
                .thenReturn(Optional.empty());
        when(accountRepository.findAccountIdByUserId(1L))
                .thenReturn(Optional.of(20L));
        when(accountRepository.findIdAccountByAccountType(AccountType.INTERNAL))
                .thenReturn(Optional.of(10L));
        when(accountRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(internal));
        when(accountRepository.findByIdForUpdate(20L))
                .thenReturn(Optional.of(recipient));

        transferService.topUp(1L, new BigDecimal("100"), "key-1", "doładowanie");

        assertEquals(new BigDecimal("100"), recipient.getCashBalance());
        assertEquals(new BigDecimal("100").negate(), internal.getCashBalance());

        verify(transferRepository).save(any());
        verify(accountRepository, times(2)).save(any());
    }

    @Test
    void shouldThrowWhenAccountIsBlocked() {
        Account internal = createAccount(10L, BigDecimal.ZERO, AccountStatus.ACTIVE, AccountType.INTERNAL);
        Account recipient = createAccount(20L, BigDecimal.ZERO, AccountStatus.BLOCKED, AccountType.CUSTOMER);

        when(transferRepository.findByIdempotencyKeyAndUser_Id("key-1", 1L))
                .thenReturn(Optional.empty());
        when(accountRepository.findAccountIdByUserId(1L))
                .thenReturn(Optional.of(20L));
        when(accountRepository.findIdAccountByAccountType(AccountType.INTERNAL))
                .thenReturn(Optional.of(10L));
        when(accountRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(internal));
        when(accountRepository.findByIdForUpdate(20L))
                .thenReturn(Optional.of(recipient));

        assertThrows(UserAccountStatusException.class, () -> transferService.topUp(
                1L, new BigDecimal("100"), "key-1", "doładowanie"
        ));
        verify(transferRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenAccountDoesNotExist() {
        when(transferRepository.findByIdempotencyKeyAndUser_Id("key-1", 1L))
                .thenReturn(Optional.empty());
        when(accountRepository.findAccountIdByUserId(1L))
                .thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> transferService.topUp(
                1L, new BigDecimal("100"), "key-1", "doładowanie"
        ));
        verify(transferRepository, never()).save(any());
    }

    @Test
    void shouldReturnTopUpWithExistKey() {
        Account internal = createAccount(10L, BigDecimal.ZERO, AccountStatus.ACTIVE, AccountType.INTERNAL);
        Account recipient = createAccount(20L, BigDecimal.ZERO, AccountStatus.ACTIVE, AccountType.CUSTOMER);

        User user = new User();
        user.setId(1L);
        recipient.setUser(user);

        Transfer transfer = new Transfer();
        transfer.setId(5L);
        transfer.setIdempotencyKey("key-1");
        transfer.setTransferType(TransferType.TOP_UP);
        transfer.setTransferStatus(TransferStatus.COMPLETED);
        transfer.setAmount(new BigDecimal("100"));
        transfer.setFromAccount(internal);
        transfer.setToAccount(recipient);
        transfer.setCurrency("PLN");
        transfer.setTitle("doładowanie");
        transfer.setCompletedAt(LocalDateTime.now());
        transfer.setUser(user);

        when(transferRepository.findByIdempotencyKeyAndUser_Id("key-1", 1L))
                .thenReturn(Optional.of(transfer));

        TransferDto transferDto = transferService.topUp(1L, new BigDecimal("100"), "key-1", "doładowanie");

        assertEquals(transfer.getIdempotencyKey(), transferDto.getIdempotencyKey());
        assertEquals(transfer.getId(), transferDto.getId());
        assertEquals(transfer.getAmount(), transferDto.getAmount());

        verify(accountRepository, never()).findByIdForUpdate(any());
        verify(transferRepository, never()).save(any());
    }

    private Account createAccount(Long accountId, BigDecimal cashBalance, AccountStatus status, AccountType type) {
        Account account = new Account();
        account.setId(accountId);
        account.setCashBalance(cashBalance);
        account.setAccountStatus(status);
        account.setAccountType(type);
        return account;
    }
}
