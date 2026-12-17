package pl.stepczynski.payflow.transfer;

import pl.stepczynski.payflow.transfer.dto.TransferDto;

public class TransferDtoMapper {
    static TransferDto toDto(Transfer transfer) {
        TransferDto transferDto = new TransferDto();
        transferDto.setId(transfer.getId());
        transferDto.setTransferType(transfer.getTransferType());
        transferDto.setTransferStatus(transfer.getTransferStatus());
        transferDto.setAmount(transfer.getAmount());
        transferDto.setCurrency(transfer.getCurrency());
        transferDto.setTitle(transfer.getTitle());
        transferDto.setIdempotencyKey(transfer.getIdempotencyKey());
        transferDto.setFailureReason(transfer.getFailureReason());
        transferDto.setCompletedAt(transfer.getCompletedAt());
        transferDto.setToAccountId(transfer.getToAccount().getId());
        transferDto.setFromAccountId(transfer.getFromAccount().getId());
        transferDto.setUserId(transfer.getUser().getId());
        return transferDto;
    }
}
