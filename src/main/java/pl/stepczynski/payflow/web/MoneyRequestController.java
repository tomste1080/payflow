package pl.stepczynski.payflow.web;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pl.stepczynski.payflow.money_request.MoneyRequestService;
import pl.stepczynski.payflow.money_request.dto.CreateMoneyRequestDto;
import pl.stepczynski.payflow.money_request.dto.MoneyRequestDto;


@RestController
@RequestMapping("/api/money-requests")
public class MoneyRequestController {
    private final MoneyRequestService moneyRequestService;

    public MoneyRequestController(MoneyRequestService moneyRequestService) {
        this.moneyRequestService = moneyRequestService;
    }

    @PostMapping
    public ResponseEntity<MoneyRequestDto> createMoneyRequest(@AuthenticationPrincipal Jwt jwt,
                                                              @Valid @RequestBody CreateMoneyRequestDto dto) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(moneyRequestService.createMoneyRequest(userId, dto.getPhoneNumber(), dto.getAmount(), dto.getTitle()));
    }

    @GetMapping("/incoming")
    public ResponseEntity<Page<MoneyRequestDto>> getIncoming(@AuthenticationPrincipal Jwt jwt,
                                                             @PageableDefault(size = 20, sort = "createdAt",
                                                                     direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(moneyRequestService.getIncoming(userId, pageable));
    }

    @GetMapping("/outgoing")
    public ResponseEntity<Page<MoneyRequestDto>> getOutgoing(@AuthenticationPrincipal Jwt jwt,
                                                             @PageableDefault(size = 20, sort = "createdAt",
                                                                     direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(moneyRequestService.getOutgoing(userId, pageable));
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<MoneyRequestDto> acceptRequest(@AuthenticationPrincipal Jwt jwt,
                                                         @PathVariable("id") Long moneyRequestId) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(moneyRequestService.acceptRequest(userId, moneyRequestId));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<MoneyRequestDto> rejectRequest(@AuthenticationPrincipal Jwt jwt,
                                                         @PathVariable("id") Long moneyRequestId) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(moneyRequestService.rejectRequest(userId, moneyRequestId));
    }
}
