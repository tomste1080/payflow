package pl.stepczynski.payflow.transfer.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class TransferRequestDto {
    @NotBlank
    private String phoneNumber;
    @Positive
    @NotNull
    @Digits(integer = 6, fraction = 2)
    private BigDecimal sum;
    @NotBlank
    private String title;
}
