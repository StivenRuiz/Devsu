package com.bank.account.infrastructure.persistence;

import com.bank.account.domain.Movement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MovementRepository extends JpaRepository<Movement, Long> {
    Optional<Movement> findFirstByAccountIdOrderByDateDescIdDesc(long accountId);

    List<Movement> findAllByOrderByDateDescIdDesc();

    @Query("""
        select m from Movement m, Account a
        where a.id = m.accountId and a.customerId = :customerId and m.date between :start and :end
        order by m.date desc, m.id desc
        """)
    List<Movement> findForReport(long customerId, LocalDate start, LocalDate end);
}
