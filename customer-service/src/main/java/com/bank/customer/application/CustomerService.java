package com.bank.customer.application;

import com.bank.customer.domain.Customer;
import com.bank.customer.infrastructure.messaging.CustomerEvents;
import com.bank.customer.infrastructure.persistence.CustomerRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CustomerService {
    private final CustomerRepository repository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private final CustomerEvents events;

    public CustomerService(CustomerRepository repository, CustomerEvents events) {
        this.repository = repository;
        this.events = events;
    }

    public List<Customer> list() {
        return repository.findAll();
    }

    public Customer find(long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    @Transactional
    public Customer create(Details details) {
        var customer = new Customer(details.name(), details.gender(), details.age(), details.identification(),
            details.address(), details.phone(), encode(details.password()), details.active());
        repository.save(customer);
        events.enqueue(customer, false);
        return customer;
    }

    @Transactional
    public Customer update(long id, Details details) {
        var customer = findForUpdate(id);
        customer.update(details.name(), details.gender(), details.age(), details.identification(),
            details.address(), details.phone(), encode(details.password()), details.active());
        events.enqueue(customer, false);
        return customer;
    }

    @Transactional
    public void delete(long id) {
        var customer = findForUpdate(id);
        events.enqueue(customer, true);
        repository.delete(customer);
    }

    private Customer findForUpdate(long id) {
        return repository.findForUpdate(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    private String encode(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidPasswordException();
        }
        return passwordEncoder.encode(password);
    }

    public record Details(String name, String gender, int age, String identification,
                          String address, String phone, String password, boolean active) {
        @Override
        public String toString() {
            return "Customer details";
        }
    }

    public static class CustomerNotFoundException extends RuntimeException {
        public CustomerNotFoundException(long id) {
            super("No existe el cliente " + id);
        }
    }

    public static class InvalidPasswordException extends RuntimeException {
        public InvalidPasswordException() {
            super("La contraseña debe tener como máximo 72 bytes en UTF-8");
        }
    }
}
