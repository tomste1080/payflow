package pl.stepczynski.payflow.transfer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    Optional<Transfer> findByIdempotencyKeyAndUser_Id(String idempotencyKey, Long userId);

    String id(Long id);
}
