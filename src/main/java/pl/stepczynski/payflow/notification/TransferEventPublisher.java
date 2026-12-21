package pl.stepczynski.payflow.notification;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import pl.stepczynski.payflow.config.KafkaConfig;

@Component
public class TransferEventPublisher {
    private final KafkaTemplate<String, TransferCompletedEvent> kafkaTemplate;

    public TransferEventPublisher(KafkaTemplate<String, TransferCompletedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @TransactionalEventListener
    public void handle(TransferCompletedEvent event) {
        kafkaTemplate.send(KafkaConfig.TRANSFER_EVENTS_TOPIC, String.valueOf(event.recipientId()), event);
    }
}
