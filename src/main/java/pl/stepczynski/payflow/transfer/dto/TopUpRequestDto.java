package pl.stepczynski.payflow.transfer.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class TopUpRequestDto {
    @NotNull
    @Positive
    @Digits(integer = 6, fraction = 2)
    private BigDecimal sum;
}
