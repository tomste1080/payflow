package pl.stepczynski.payflow.money_request;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.stepczynski.payflow.exception.*;
import pl.stepczynski.payflow.money_request.dto.MoneyRequestDto;
import pl.stepczynski.payflow.transfer.Transfer;
import pl.stepczynski.payflow.transfer.TransferRepository;
import pl.stepczynski.payflow.transfer.TransferService;
import pl.stepczynski.payflow.transfer.dto.TransferDto;
import pl.stepczynski.payflow.user.User;
import pl.stepczynski.payflow.user.UserRepository;
import pl.stepczynski.payflow.user.UserStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class MoneyRequestService {
    private final MoneyRequestRepository moneyRequestRepository;
    private final UserRepository userRepository;
    private final TransferService transferService;
    private final TransferRepository transferRepository;

    public MoneyRequestService(MoneyRequestRepository moneyRequestRepository,
                               UserRepository userRepository,
                               TransferService transferService,
                               TransferRepository transferRepository) {
        this.moneyRequestRepository = moneyRequestRepository;
        this.userRepository = userRepository;
        this.transferService = transferService;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public MoneyRequestDto createMoneyRequest(Long requesterId, String phoneNumber, BigDecimal amount, String title) {
        User requester = getRequester(requesterId);
        User payer = getPayer(phoneNumber);
        checkConditionBeforeCreateRequest(payer, requester);
        MoneyRequest moneyRequest = new MoneyRequest();
        moneyRequest.setAmount(amount);
        moneyRequest.setCurrency("PLN");
        moneyRequest.setTitle(title);
        moneyRequest.setStatus(MoneyRequestStatus.PENDING);
        moneyRequest.setPayer(payer);
        moneyRequest.setRequester(requester);
        MoneyRequest saved = moneyRequestRepository.save(moneyRequest);
        return MoneyRequestDtoMapper.toDto(saved);
    }

    private User getRequester(Long requesterId) {
        return userRepository.findById(requesterId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private User getPayer(String phoneNumber) {
        return userRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private void checkConditionBeforeCreateRequest(User payer, User requester) {
        if (requester.getId().equals(payer.getId())) {
            throw new SameTransferAccountException("You cannot request money from yourself");
        }
        if (payer.getUserStatus() != UserStatus.ACTIVE) {
            throw new UserAccountStatusException("User has status blocked");
        }
    }

    @Transactional(readOnly = true)
    public Page<MoneyRequestDto> getIncoming(Long payerId, Pageable pageable) {
        return moneyRequestRepository.findByPayer_Id(payerId, pageable)
                .map(MoneyRequestDtoMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<MoneyRequestDto> getOutgoing(Long requesterId, Pageable pageable) {
        return moneyRequestRepository.findByRequester_Id(requesterId, pageable)
                .map(MoneyRequestDtoMapper::toDto);
    }

    private MoneyRequest getMoneyRequest(Long moneyRequestId) {
        return moneyRequestRepository.findByIdForUpdate(moneyRequestId)
                .orElseThrow(() -> new MoneyRequestNotFoundException("Request not found"));
    }

    @Transactional
    public MoneyRequestDto acceptRequest(Long userId, Long moneyRequestId) {
        MoneyRequest moneyRequest = getMoneyRequest(moneyRequestId);
        checkConditions(userId, moneyRequest);
        TransferDto transfer = transferService.transfer(moneyRequest.getPayer().getId(),
                moneyRequest.getRequester().getPhoneNumber(),
                moneyRequest.getAmount(),
                "money-request-" + moneyRequestId,
                moneyRequest.getTitle());
        moneyRequest.setStatus(MoneyRequestStatus.ACCEPTED);
        moneyRequest.setResolvedAt(LocalDateTime.now());
        Transfer transferById = transferRepository.findById(transfer.getId())
                        .orElseThrow(() -> new TransferNotFoundException("Transfer not found"));
        moneyRequest.setTransfer(transferById);
        return MoneyRequestDtoMapper.toDto(moneyRequest);
    }

    private void checkConditions(Long userId, MoneyRequest moneyRequest) {
        if (!moneyRequest.getPayer().getId().equals(userId)) {
            throw new MoneyRequestNotFoundException("Request not found");
        }
        if (moneyRequest.getStatus() != MoneyRequestStatus.PENDING) {
            throw new InvalidMoneyRequestStatusException("Request has a status other than PENDING");
        }
    }

    @Transactional
    public MoneyRequestDto rejectRequest(Long userId, Long moneyRequestId) {
        MoneyRequest moneyRequest = getMoneyRequest(moneyRequestId);
        checkConditions(userId, moneyRequest);
        moneyRequest.setStatus(MoneyRequestStatus.REJECTED);
        moneyRequest.setResolvedAt(LocalDateTime.now());
        return MoneyRequestDtoMapper.toDto(moneyRequest);
    }
}
