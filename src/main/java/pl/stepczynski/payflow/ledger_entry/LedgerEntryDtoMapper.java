package pl.stepczynski.payflow.ledger_entry;

import pl.stepczynski.payflow.account.Account;
import pl.stepczynski.payflow.ledger_entry.dto.LedgerEntryDto;
import java.math.BigDecimal;

public class LedgerEntryDtoMapper {
    static LedgerEntryDto toDto(LedgerEntry ledgerEntry) {
        LedgerEntryDto ledgerEntryDto = new LedgerEntryDto();
        ledgerEntryDto.setAmount(ledgerEntry.getAmount());
        ledgerEntryDto.setCashBalanceAfter(ledgerEntry.getCashBalanceAfter());
        ledgerEntryDto.setTransferType(ledgerEntry.getTransfer().getTransferType());
        ledgerEntryDto.setTitle(ledgerEntry.getTransfer().getTitle());
        ledgerEntryDto.setAccountNumber(findCounterpartyAccount(ledgerEntry).getAccountNumber());
        ledgerEntryDto.setTransferDate(ledgerEntry.getCreatedAt());
        return ledgerEntryDto;
    }

    private static Account findCounterpartyAccount(LedgerEntry ledgerEntry) {
        if (ledgerEntry.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            return ledgerEntry.getTransfer().getFromAccount();
        } else {
            return ledgerEntry.getTransfer().getToAccount();
        }
    }
}
