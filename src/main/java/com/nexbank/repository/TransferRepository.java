package com.nexbank.repository;

import com.nexbank.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer,Long> {

    Optional<Transfer> findByReferenceNumber(String referenceNumber);

    Optional<Transfer> findByIdempotencyKey(String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);
}
