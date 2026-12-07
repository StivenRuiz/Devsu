package com.bank.account.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface CustomerProjectionRepository extends JpaRepository<CustomerProjection, Long> {
    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<CustomerProjection> findByCustomerIdAndActiveTrueAndDeletedFalse(long customerId);

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO customer_projection (customer_id, name, active, deleted, event_id)
        VALUES (:customerId, :name, :active, :deleted, :eventId)
        ON CONFLICT (customer_id) DO UPDATE SET name = EXCLUDED.name, active = EXCLUDED.active,
            deleted = EXCLUDED.deleted, event_id = EXCLUDED.event_id
        WHERE customer_projection.event_id < EXCLUDED.event_id
        """, nativeQuery = true)
    void applyEvent(long customerId, String name, boolean active, boolean deleted, long eventId);
}
