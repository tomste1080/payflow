package pl.stepczynski.payflow.money_request.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.stepczynski.payflow.money_request.MoneyRequestStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class MoneyRequestDto {
    private Long id;
    private BigDecimal amount;
    private String currency;
    private String title;
    private MoneyRequestStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
    private Long payerId;
    private Long requesterId;
    private Long transferId;
}
