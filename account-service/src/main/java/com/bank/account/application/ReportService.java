package com.bank.account.application;

import com.bank.account.domain.Movement;
import com.bank.account.infrastructure.persistence.AccountRepository;
import com.bank.account.infrastructure.persistence.AccountRepository.ClosingBalance;
import com.bank.account.infrastructure.persistence.CustomerProjectionRepository;
import com.bank.account.infrastructure.persistence.MovementRepository;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReportService {
    private final CustomerProjectionRepository customers;
    private final AccountRepository accounts;
    private final MovementRepository movements;

    public ReportService(CustomerProjectionRepository customers, AccountRepository accounts,
                         MovementRepository movements) {
        this.customers = customers;
        this.accounts = accounts;
        this.movements = movements;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Statement statement(long customerId, LocalDate start, LocalDate end) {
        var customer = customers.findById(customerId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el cliente " + customerId));
        var movementsByAccount = movements.findForReport(customerId, start, end).stream()
            .collect(Collectors.groupingBy(Movement::getAccountId));
        var closingBalances = accounts.closingBalances(customerId, end).stream()
            .collect(Collectors.toMap(ClosingBalance::getAccountId, ClosingBalance::getBalance));

        var statementAccounts = accounts.findByCustomerIdOrderById(customerId).stream()
            .map(account -> {
                var details = movementsByAccount.getOrDefault(account.getId(), List.of()).stream()
                    .map(movement -> new StatementMovement(movement.getDate(), customer.name(), account.getAccountNumber(),
                        account.getAccountType().name(), movement.getPreviousBalance(), account.isActive(),
                        movement.getAmount(), movement.getBalance()))
                    .toList();
                return new StatementAccount(account.getId(), account.getAccountNumber(), account.getAccountType().name(),
                    account.isActive(), account.getInitialBalance(), closingBalances.get(account.getId()), details);
            })
            .toList();
        return new Statement(customerId, customer.name(), start, end, statementAccounts);
    }

    public record Statement(long clienteId, String cliente, LocalDate desde, LocalDate hasta,
                            List<StatementAccount> cuentas) {
    }

    public record StatementAccount(long cuentaId, String numeroCuenta, String tipo, boolean estado,
                                   BigDecimal saldoAperturaCuenta, BigDecimal saldoAlCierre,
                                   List<StatementMovement> movimientos) {
    }

    public record StatementMovement(
        @JsonProperty("Fecha") LocalDate fecha,
        @JsonProperty("Cliente") String cliente,
        @JsonProperty("Numero Cuenta") String numeroCuenta,
        @JsonProperty("Tipo") String tipo,
        @JsonProperty("Saldo Inicial") BigDecimal saldoAnterior,
        @JsonProperty("Estado") boolean estado,
        @JsonProperty("Movimiento") BigDecimal movimiento,
        @JsonProperty("Saldo Disponible") BigDecimal saldoDisponible
    ) {
    }
}
