package pl.stepczynski.payflow.money_request;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.stepczynski.payflow.account.Account;
import pl.stepczynski.payflow.exception.InvalidMoneyRequestStatusException;
import pl.stepczynski.payflow.exception.MoneyRequestNotFoundException;
import pl.stepczynski.payflow.exception.SameTransferAccountException;
import pl.stepczynski.payflow.money_request.dto.MoneyRequestDto;
import pl.stepczynski.payflow.transfer.Transfer;
import pl.stepczynski.payflow.transfer.TransferRepository;
import pl.stepczynski.payflow.transfer.TransferService;
import pl.stepczynski.payflow.transfer.dto.TransferDto;
import pl.stepczynski.payflow.user.User;
import pl.stepczynski.payflow.user.UserRepository;
import pl.stepczynski.payflow.user.UserStatus;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MoneyRequestServiceTest {
    @Mock
    private MoneyRequestRepository moneyRequestRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TransferService transferService;
    @Mock
    private TransferRepository transferRepository;

    @InjectMocks
    private MoneyRequestService moneyRequestService;

    @Test
    void shouldCreateMoneyRequest() {
        User requester = createUser(1L, "123456789", UserStatus.ACTIVE);
        User payer = createUser(2L, "987654321", UserStatus.ACTIVE);

        when(userRepository.findById(1L)).thenReturn(Optional.of(requester));
        when(userRepository.findByPhoneNumber("987654321")).thenReturn(Optional.of(payer));
        when(moneyRequestRepository.save(any(MoneyRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MoneyRequestDto dto = moneyRequestService.createMoneyRequest(1L, "987654321", new BigDecimal("100"), "prosba o przelew");

        assertEquals(MoneyRequestStatus.PENDING, dto.getStatus());
        assertEquals(1L, dto.getRequesterId());
        assertEquals(2L, dto.getPayerId());
        assertEquals(0, new BigDecimal("100").compareTo(dto.getAmount()));
    }

    @Test
    void shouldThrowWhenPayerAndRequesterAreTheSame() {
        User requester = createUser(1L, "123456789", UserStatus.ACTIVE);
        User payer = createUser(1L, "123456789", UserStatus.ACTIVE);

        when(userRepository.findById(1L)).thenReturn(Optional.of(requester));
        when(userRepository.findByPhoneNumber("123456789")).thenReturn(Optional.of(payer));

        assertThrows(SameTransferAccountException.class, () -> moneyRequestService.createMoneyRequest(1L,
                "123456789", new BigDecimal("100"), "prośba o przelew"));
        verify(moneyRequestRepository, never()).save(any());
    }

    @Test
    void shouldNotAcceptWhenUserIsNotPayer() {
        User requester = createUser(1L, "123456789", UserStatus.ACTIVE);
        User payer = createUser(2L, "987654321", UserStatus.ACTIVE);

        MoneyRequest moneyRequest = new MoneyRequest();
        moneyRequest.setRequester(requester);
        moneyRequest.setPayer(payer);
        moneyRequest.setId(5L);
        moneyRequest.setStatus(MoneyRequestStatus.PENDING);

        when(moneyRequestRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(moneyRequest));

        assertThrows(MoneyRequestNotFoundException.class, () -> moneyRequestService.acceptRequest(
                requester.getId(), 5L));
        verify(transferService, never()).transfer(any(), any(), any(), any() , any());
    }

    @Test
    void shouldNotAcceptAlreadyAcceptedRequest() {
        User requester = createUser(1L, "123456789", UserStatus.ACTIVE);
        User payer = createUser(2L, "987654321", UserStatus.ACTIVE);

        MoneyRequest moneyRequest = new MoneyRequest();
        moneyRequest.setRequester(requester);
        moneyRequest.setPayer(payer);
        moneyRequest.setId(5L);
        moneyRequest.setStatus(MoneyRequestStatus.ACCEPTED);

        when(moneyRequestRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(moneyRequest));

        assertThrows(InvalidMoneyRequestStatusException.class, () ->
                moneyRequestService.acceptRequest(2L, moneyRequest.getId()));
        verify(transferService, never()).transfer(any(), any(), any(), any(), any());
    }

    @Test
    void shouldAcceptMoneyRequest() {
        User requester = createUser(1L, "123456789", UserStatus.ACTIVE);
        User payer = createUser(2L, "987654321", UserStatus.ACTIVE);

        Account requesterAccount = new Account();
        requesterAccount.setId(100L);
        requesterAccount.setUser(requester);

        Account payerAccount = new Account();
        payerAccount.setId(200L);
        payerAccount.setUser(payer);

        MoneyRequest moneyRequest = new MoneyRequest();
        moneyRequest.setRequester(requester);
        moneyRequest.setPayer(payer);
        moneyRequest.setId(5L);
        moneyRequest.setStatus(MoneyRequestStatus.PENDING);
        moneyRequest.setTitle("Prośba o przelew");
        moneyRequest.setAmount(new BigDecimal("100"));

        TransferDto transferDto = new TransferDto();
        transferDto.setId(10L);
        transferDto.setAmount(new BigDecimal("100"));
        transferDto.setToAccountId(100L);
        transferDto.setFromAccountId(200L);

        Transfer transfer = new Transfer();
        transfer.setId(15L);

        when(moneyRequestRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(moneyRequest));
        when(transferService.transfer(payer.getId(), requester.getPhoneNumber(), new BigDecimal("100"),
                "money-request-5", "Prośba o przelew")).thenReturn(transferDto);
        when(transferRepository.findById(10L)).thenReturn(Optional.of(transfer));

        MoneyRequestDto dto = moneyRequestService.acceptRequest(2L, 5L);

        assertEquals(1L, dto.getRequesterId());
        assertEquals(2L, dto.getPayerId());
        assertEquals(new BigDecimal("100"), dto.getAmount());
        assertEquals(5L, dto.getId());
        assertEquals(MoneyRequestStatus.ACCEPTED, dto.getStatus());
        assertEquals(15L, dto.getTransferId());
        assertNotNull(dto.getResolvedAt());
    }

    @Test
    void shouldRejectMoneyRequest() {
        User requester = createUser(1L, "123456789", UserStatus.ACTIVE);
        User payer = createUser(2L, "987654321", UserStatus.ACTIVE);

        MoneyRequest moneyRequest = new MoneyRequest();
        moneyRequest.setRequester(requester);
        moneyRequest.setPayer(payer);
        moneyRequest.setId(5L);
        moneyRequest.setStatus(MoneyRequestStatus.PENDING);
        moneyRequest.setTitle("Prośba o przelew");
        moneyRequest.setAmount(new BigDecimal("100"));

        when(moneyRequestRepository.findByIdForUpdate(moneyRequest.getId())).thenReturn(Optional.of(moneyRequest));

        MoneyRequestDto dto = moneyRequestService.rejectRequest(payer.getId(), moneyRequest.getId());

        assertEquals(MoneyRequestStatus.REJECTED, dto.getStatus());
        assertNotNull(dto.getResolvedAt());
        assertEquals(5L, dto.getId());
        assertEquals(new BigDecimal("100"), dto.getAmount());

        verify(transferService, never()).transfer(any(), any(), any(), any(), any());
    }

    private User createUser(Long userId, String phoneNumber, UserStatus status) {
        User user = new User();
        user.setId(userId);
        user.setPhoneNumber(phoneNumber);
        user.setUserStatus(status);
        return user;
    }
}
