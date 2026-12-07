package com.bank.account.infrastructure.persistence;

import com.bank.account.domain.Account;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface AccountRepository extends JpaRepository<Account, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findForUpdate(long id);

    List<Account> findByCustomerIdOrderById(long customerId);

    @Query(value = """
        SELECT a.id AS "accountId",
               COALESCE((SELECT m.balance FROM movement m
                         WHERE m.account_id = a.id AND m.movement_date <= :end
                         ORDER BY m.movement_date DESC, m.id DESC LIMIT 1), a.initial_balance) AS balance
        FROM account a WHERE a.customer_id = :customerId
        """, nativeQuery = true)
    List<ClosingBalance> closingBalances(long customerId, LocalDate end);

    interface ClosingBalance {
        long getAccountId();
        BigDecimal getBalance();
    }
}
