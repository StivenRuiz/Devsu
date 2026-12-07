package com.bank.account.application;

import com.bank.account.domain.Account;
import com.bank.account.infrastructure.persistence.AccountRepository;
import com.bank.account.infrastructure.persistence.CustomerProjectionRepository;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AccountService {
    private final AccountRepository repository;

    private final CustomerProjectionRepository customers;

    public AccountService(AccountRepository repository, CustomerProjectionRepository customers) {
        this.repository = repository;
        this.customers = customers;
    }

    @Transactional
    public Account create(String number, Account.Type type, BigDecimal balance, boolean active, long customerId) {
        customers.findByCustomerIdAndActiveTrueAndDeletedFalse(customerId)
            .orElseThrow(CustomerUnavailableException::new);
        return repository.save(new Account(number, type, balance, active, customerId));
    }

    public Page<Account> list(int page, int size) {
        return repository.findAll(PageRequest.of(page, size, Sort.by("id")));
    }

    public Account find(long id) {
        return repository.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
    }

    @Transactional
    public Account update(long id, String number, Account.Type type, boolean active) {
        var account = repository.findForUpdate(id).orElseThrow(() -> new AccountNotFoundException(id));
        account.update(number, type, active);
        return account;
    }

    public static class AccountNotFoundException extends RuntimeException {
        public AccountNotFoundException(long id) {
            super("No existe la cuenta " + id);
        }
    }

    public static class CustomerUnavailableException extends RuntimeException {
        public CustomerUnavailableException() {
            super("El cliente aún no está disponible o está inactivo");
        }
    }
}
