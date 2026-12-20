package pl.stepczynski.payflow.money_request;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MoneyRequestRepository extends JpaRepository<MoneyRequest, Long> {

    Page<MoneyRequest> findByPayer_Id(Long payerId, Pageable pageable);

    Page<MoneyRequest> findByRequester_Id(Long requesterId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM MoneyRequest m WHERE m.id = :id")
    Optional<MoneyRequest> findByIdForUpdate(@Param("id") Long id);
}
