package pl.stepczynski.payflow.ledger_entry;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

    @EntityGraph(attributePaths = {"transfer", "transfer.fromAccount", "transfer.toAccount"})
    Page<LedgerEntry> findByAccount_Id(Long accountId, Pageable pageable);
}
