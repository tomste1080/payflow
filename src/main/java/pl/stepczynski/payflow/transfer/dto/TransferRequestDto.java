package pl.stepczynski.payflow.transfer.dto;

import jakarta.validation.constraints.*;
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
    @DecimalMax(value = "20000.00")
    private BigDecimal sum;
    @NotBlank
    private String title;
}
