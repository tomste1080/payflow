package pl.stepczynski.payflow.notification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.stepczynski.payflow.exception.UserNotFoundException;
import pl.stepczynski.payflow.transfer.Transfer;
import pl.stepczynski.payflow.transfer.TransferRepository;
import pl.stepczynski.payflow.user.User;
import pl.stepczynski.payflow.user.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TransferRepository transferRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void shouldCreateNotification() {
        Transfer transfer = new Transfer();
        transfer.setId(5L);

        User sender = new User();
        sender.setId(1L);
        sender.setPhoneNumber("123456789");
        sender.setFirstName("Tomasz");
        sender.setLastName("Stepczynski");

        User recipient = new User();
        recipient.setId(2L);
        recipient.setPhoneNumber("987654321");

        when(notificationRepository.existsByTransfer_Id(5L)).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(userRepository.findById(2L)).thenReturn(Optional.of(recipient));
        when(transferRepository.findById(5L)).thenReturn(Optional.of(transfer));

        notificationService.createFromTransferEvent(new TransferCompletedEvent(5L, 1L, 2L,
                new BigDecimal("100"), "PLN", "request", LocalDateTime.now()));

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification savedNotification = captor.getValue();

        assertEquals(recipient, savedNotification.getUser());
        assertEquals(transfer, savedNotification.getTransfer());
        assertTrue(savedNotification.getMessage().contains("100"));
        assertTrue(savedNotification.getMessage().contains("Tomasz Stepczynski"));
        assertTrue(savedNotification.getMessage().contains("request"));
    }

    @Test
    void shouldSkipDuplicateNotification() {
        Transfer transfer = new Transfer();
        transfer.setId(5L);

        when(notificationRepository.existsByTransfer_Id(5L)).thenReturn(true);

        notificationService.createFromTransferEvent(new TransferCompletedEvent(5L, 1L, 2L,
                new BigDecimal("100"), "PLN", "request", LocalDateTime.now()));

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenSenderNotFound() {
        Transfer transfer = new Transfer();
        transfer.setId(5L);

        when(notificationRepository.existsByTransfer_Id(5L)).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> notificationService.createFromTransferEvent(new TransferCompletedEvent(5L, 1L, 2L,
                new BigDecimal("100"), "PLN", "request", LocalDateTime.now())));
        verify(notificationRepository, never()).save(any());
    }
}
