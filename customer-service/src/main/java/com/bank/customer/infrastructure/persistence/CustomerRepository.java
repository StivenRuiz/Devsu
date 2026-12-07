package com.bank.customer.infrastructure.persistence;

import com.bank.customer.domain.Customer;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT customer FROM Customer customer WHERE customer.id = :id")
    Optional<Customer> findForUpdate(long id);
}
