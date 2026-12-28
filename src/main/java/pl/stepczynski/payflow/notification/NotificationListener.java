package pl.stepczynski.payflow.notification;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pl.stepczynski.payflow.config.KafkaConfig;

@Component
public class NotificationListener {
    private final NotificationService notificationService;

    public NotificationListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = KafkaConfig.TRANSFER_EVENTS_TOPIC)
    public void onTransferCompleted(TransferCompletedEvent event) {
        notificationService.createFromTransferEvent(event);
    }
}
