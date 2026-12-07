package com.bank.customer.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CustomerOutboxRepository extends JpaRepository<CustomerOutboxEntry, Long> {
    @Query(value = "SELECT pg_try_advisory_xact_lock(3170421)", nativeQuery = true)
    boolean tryLockPublisher();

    List<CustomerOutboxEntry> findTop20ByOrderByIdAsc();
}
