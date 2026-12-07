package com.bank.account.infrastructure.rest;

import com.bank.account.application.AccountService;
import com.bank.account.domain.Account;
import com.bank.account.infrastructure.rest.model.CreateAccount;
import com.bank.account.infrastructure.rest.model.UpdateAccount;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import org.springframework.data.web.PagedModel.PageMetadata;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/cuentas")
class AccountController {
    private final AccountService service;
    private final AccountMapper mapper;

    AccountController(AccountService service, AccountMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccount request) {
        var account = service.create(request.numeroCuenta(), request.tipo(), request.saldoInicial(),
            request.estado(), request.clienteId());
        return ResponseEntity.created(URI.create("/api/cuentas/" + account.getId())).body(mapper.toResponse(account));
    }

    @GetMapping
    AccountPage list(@RequestParam(defaultValue = "1") @Min(1) int page,
                     @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        int pageIndex = page - 1;
        if ((long) pageIndex * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La página solicitada supera el rango admitido");
        }
        var result = service.list(pageIndex, size).map(mapper::toResponse);
        var metadata = new PageMetadata(result.getSize(), page, result.getTotalElements(), result.getTotalPages());
        return new AccountPage(result.getContent(), metadata);
    }

    @GetMapping("/{id}")
    AccountResponse find(@PathVariable long id) {
        return mapper.toResponse(service.find(id));
    }

    @PutMapping("/{id}")
    AccountResponse update(@PathVariable long id, @Valid @RequestBody UpdateAccount request) {
        return mapper.toResponse(service.update(id, request.numeroCuenta(), request.tipo(), request.estado()));
    }

    record AccountPage(List<AccountResponse> content, PageMetadata page) {
    }

    record AccountResponse(long cuentaId, String numeroCuenta, Account.Type tipo, BigDecimal saldoInicial,
                           BigDecimal saldoDisponible, boolean estado, long clienteId) {
    }
}
