package pl.stepczynski.payflow.transfer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    Optional<Transfer> findByIdempotencyKeyAndUser_Id(String idempotencyKey, Long userId);

    @Override
    Optional<Transfer> findById(Long aLong);

    String id(Long id);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transfer t " +
            "WHERE t.fromAccount.id = :accountId " +
            "AND t.transferType = :type " +
            "AND t.transferStatus = :status " +
            "AND t.createdAt >= :since ")
    BigDecimal sumTransferSince(@Param("accountId") Long id,
                                @Param("type") TransferType type,
                                @Param("status") TransferStatus status,
                                @Param("since")LocalDateTime since);
}
