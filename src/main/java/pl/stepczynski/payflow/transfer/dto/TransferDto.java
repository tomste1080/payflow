package pl.stepczynski.payflow.transfer.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.stepczynski.payflow.transfer.TransferStatus;
import pl.stepczynski.payflow.transfer.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class TransferDto {
    private Long id;
    private TransferType transferType;
    private TransferStatus transferStatus;
    private BigDecimal amount;
    private String currency;
    private String title;
    private String idempotencyKey;
    private String failureReason;
    private LocalDateTime completedAt;
    private Long toAccountId;
    private Long fromAccountId;
    private Long userId;
}
