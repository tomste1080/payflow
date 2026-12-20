package pl.stepczynski.payflow.money_request;

import pl.stepczynski.payflow.money_request.dto.MoneyRequestDto;

public class MoneyRequestDtoMapper {
    static MoneyRequestDto toDto(MoneyRequest moneyRequest) {
        MoneyRequestDto dto = new MoneyRequestDto();
        dto.setId(moneyRequest.getId());
        dto.setAmount(moneyRequest.getAmount());
        dto.setCurrency(moneyRequest.getCurrency());
        dto.setTitle(moneyRequest.getTitle());
        dto.setStatus(moneyRequest.getStatus());
        dto.setCreatedAt(moneyRequest.getCreatedAt());
        dto.setResolvedAt(moneyRequest.getResolvedAt());
        dto.setPayerId(moneyRequest.getPayer().getId());
        dto.setRequesterId(moneyRequest.getRequester().getId());
        dto.setTransferId(moneyRequest.getTransfer() != null ? moneyRequest.getTransfer().getId() : null);
        return dto;
    }
}
