package pl.stepczynski.payflow.notification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.stepczynski.payflow.exception.TransferNotFoundException;
import pl.stepczynski.payflow.exception.UserNotFoundException;
import pl.stepczynski.payflow.notification.dto.NotificationDto;
import pl.stepczynski.payflow.transfer.Transfer;
import pl.stepczynski.payflow.transfer.TransferRepository;
import pl.stepczynski.payflow.user.User;
import pl.stepczynski.payflow.user.UserRepository;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final TransferRepository transferRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository, TransferRepository transferRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public void createFromTransferEvent(TransferCompletedEvent event) {
        if (notificationRepository.existsByTransfer_Id(event.transferId())) {
            return;
        }
        User sender = findUserById(event.senderId(), "Sender not found");
        User recipient = findUserById(event.recipientId(), "Recipient not found");
        String message = createMessage(sender, event);
        Transfer transfer = transferRepository.findById(event.transferId())
                .orElseThrow(() -> new TransferNotFoundException("Transfer not found"));
        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setUser(recipient);
        notification.setTransfer(transfer);
        notificationRepository.save(notification);
    }

    private String createMessage(User sender, TransferCompletedEvent event) {
        return String.format("You received %s %s from %s %s: %s",
                event.amount(), event.currency(), sender.getFirstName(), sender.getLastName(),
                event.title());
    }

    private User findUserById(Long userId, String message) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(message));
    }

    @Transactional(readOnly = true)
    public Page<NotificationDto> getNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUser_Id(userId, pageable)
                .map(NotificationMapperDto::toDto);
    }
}
