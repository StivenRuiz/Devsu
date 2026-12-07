package com.bank.account.application;

import com.bank.account.application.AccountService.AccountNotFoundException;
import com.bank.account.domain.Movement;
import com.bank.account.infrastructure.persistence.AccountRepository;
import com.bank.account.infrastructure.persistence.MovementRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovementService {
    private static final BigDecimal MAX_BALANCE = new BigDecimal("99999999999999999.99");
    private final AccountRepository accounts;
    private final MovementRepository movements;

    public MovementService(AccountRepository accounts, MovementRepository movements) {
        this.accounts = accounts;
        this.movements = movements;
    }

    @Transactional
    public Movement register(long accountId, LocalDate date, BigDecimal amount, String description) {
        if (amount.signum() == 0) {
            throw new InvalidMovementException("El valor del movimiento debe ser distinto de cero");
        }
        var account = accounts.findForUpdate(accountId).orElseThrow(() -> new AccountNotFoundException(accountId));
        if (!account.isActive()) {
            throw new MovementConflictException("La cuenta está inactiva");
        }
        if (movements.findFirstByAccountIdOrderByDateDescIdDesc(accountId).map(Movement::getDate).filter(date::isBefore).isPresent()) {
            throw new MovementConflictException("La fecha es anterior al último movimiento de la cuenta");
        }
        var balance = account.getAvailableBalance().add(amount);
        if (balance.signum() < 0) {
            throw new MovementConflictException("Saldo no disponible");
        }
        if (balance.compareTo(MAX_BALANCE) > 0) {
            throw new MovementConflictException("El saldo supera el máximo permitido");
        }
        var movement = new Movement(accountId, date, amount, account.getAvailableBalance(), balance, description);
        account.updateBalance(balance);
        return movements.save(movement);
    }

    public List<Movement> list() {
        return movements.findAllByOrderByDateDescIdDesc();
    }

    public Movement find(long id) {
        return movements.findById(id).orElseThrow(() -> new MovementNotFoundException(id));
    }

    @Transactional
    public Movement updateDescription(long id, String description) {
        var movement = find(id);
        movement.updateDescription(description);
        return movement;
    }

    public static class InvalidMovementException extends RuntimeException {
        public InvalidMovementException(String message) {
            super(message);
        }
    }

    public static class MovementConflictException extends RuntimeException {
        public MovementConflictException(String message) {
            super(message);
        }
    }

    public static class MovementNotFoundException extends RuntimeException {
        public MovementNotFoundException(long id) {
            super("No existe el movimiento " + id);
        }
    }
}
