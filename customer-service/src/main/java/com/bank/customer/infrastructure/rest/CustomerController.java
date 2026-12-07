package com.bank.customer.infrastructure.rest;

import com.bank.customer.application.CustomerService;
import com.bank.customer.infrastructure.rest.model.CustomerRequest;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clientes")
public class CustomerController {
    private final CustomerService service;
    private final CustomerMapper mapper;

    public CustomerController(CustomerService service, CustomerMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        var customer = mapper.toResponse(service.create(request.toDetails()));
        return ResponseEntity.created(URI.create("/api/clientes/" + customer.clienteId())).body(customer);
    }

    @GetMapping
    List<CustomerResponse> list() {
        return service.list().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    CustomerResponse find(@PathVariable long id) {
        return mapper.toResponse(service.find(id));
    }

    @PutMapping("/{id}")
    CustomerResponse update(@PathVariable long id, @Valid @RequestBody CustomerRequest request) {
        return mapper.toResponse(service.update(id, request.toDetails()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }

    record CustomerResponse(Long clienteId, String nombre, String genero, int edad,
                            String identificacion, String direccion, String telefono, boolean estado) {
    }
}
