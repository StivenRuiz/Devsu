package com.bank.account.infrastructure.rest;

import com.bank.account.application.MovementService;
import com.bank.account.infrastructure.rest.model.CreateMovement;
import com.bank.account.infrastructure.rest.model.UpdateMovement;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movimientos")
class MovementController {
    private final MovementService service;
    private final MovementMapper mapper;

    MovementController(MovementService service, MovementMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    ResponseEntity<MovementResponse> register(@Valid @RequestBody CreateMovement request) {
        var movement = service.register(request.cuentaId(), request.fecha(), request.valor(), request.descripcion());
        return ResponseEntity.created(URI.create("/api/movimientos/" + movement.getId()))
            .body(mapper.toResponse(movement));
    }

    @GetMapping
    List<MovementResponse> list() {
        return service.list().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    MovementResponse find(@PathVariable long id) {
        return mapper.toResponse(service.find(id));
    }

    @PutMapping("/{id}")
    MovementResponse update(@PathVariable long id, @Valid @RequestBody UpdateMovement request) {
        return mapper.toResponse(service.updateDescription(id, request.descripcion()));
    }

    record MovementResponse(long movimientoId, long cuentaId, LocalDate fecha, String tipo, BigDecimal valor,
                            BigDecimal saldoAnterior, BigDecimal saldoDisponible, String descripcion) {
    }
}
