package pl.stepczynski.payflow.ledger_entry.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.stepczynski.payflow.transfer.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class LedgerEntryDto {
    private BigDecimal amount;
    private BigDecimal cashBalanceAfter;
    private TransferType transferType;
    private String title;
    private String accountNumber;
    private LocalDateTime transferDate;
}
