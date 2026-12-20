package pl.stepczynski.payflow.money_request.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class CreateMoneyRequestDto {
    @NotNull
    private String phoneNumber;
    @NotNull
    @Positive
    @Digits(integer = 6, fraction = 2)
    private BigDecimal amount;
    @NotNull
    private String title;
}
