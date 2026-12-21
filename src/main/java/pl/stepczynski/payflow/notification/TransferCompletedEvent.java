package pl.stepczynski.payflow.notification;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferCompletedEvent (
        Long transferId,
        Long senderId,
        Long recipientId,
        BigDecimal amount,
        String currency,
        String title,
        LocalDateTime occurredAt
)
{}
