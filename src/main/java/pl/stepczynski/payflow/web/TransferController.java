package pl.stepczynski.payflow.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.stepczynski.payflow.transfer.TransferService;
import pl.stepczynski.payflow.transfer.dto.TransferDto;
import pl.stepczynski.payflow.transfer.dto.TopUpRequestDto;
import pl.stepczynski.payflow.transfer.dto.TransferRequestDto;

@RestController
@RequestMapping("/api/accounts")
public class TransferController {
    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/top-up")
    public ResponseEntity<TransferDto> topUp(@RequestHeader("X-User-Id") Long userId,
                                             @RequestHeader("Idempotency-Key") String idempotencyKey,
                                             @Valid @RequestBody TopUpRequestDto topUpRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transferService.topUp(userId,topUpRequestDto.getSum(), idempotencyKey, topUpRequestDto.getTitle()));
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferDto> transfer(@RequestHeader("X-User-Id") Long userId,
                                                @RequestHeader("Idempotency-Key") String idempotencyKey,
                                                @Valid @RequestBody TransferRequestDto transferRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transferService.transfer(userId, transferRequestDto.getPhoneNumber(), transferRequestDto.getSum(), idempotencyKey, transferRequestDto.getTitle()));
    }
}
