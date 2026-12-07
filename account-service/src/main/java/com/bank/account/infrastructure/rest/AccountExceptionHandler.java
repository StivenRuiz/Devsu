package com.bank.account.infrastructure.rest;

import com.bank.account.application.AccountService.AccountNotFoundException;
import com.bank.account.application.AccountService.CustomerUnavailableException;
import com.bank.account.application.MovementService.InvalidMovementException;
import com.bank.account.application.MovementService.MovementConflictException;
import com.bank.account.application.MovementService.MovementNotFoundException;
import org.springframework.beans.TypeMismatchException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
class AccountExceptionHandler extends ResponseEntityExceptionHandler {
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var problem = ProblemDetail.forStatusAndDetail(status, "Revisa los campos indicados");
        var errors = exception.getBindingResult().getFieldErrors().stream()
            .map(error -> new FieldProblem(error.getField(), error.isBindingFailure()
                ? "El valor tiene un formato inválido" : error.getDefaultMessage()))
            .distinct()
            .toList();
        problem.setProperty("campos", errors.stream().map(FieldProblem::campo).distinct().toList());
        problem.setProperty("errores", errors);
        return handleExceptionInternal(exception, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var problem = ProblemDetail.forStatusAndDetail(status, "El cuerpo de la solicitud es inválido");
        return handleExceptionInternal(exception, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var problem = ProblemDetail.forStatusAndDetail(status, "Un parámetro tiene un formato inválido");
        if (exception.getPropertyName() != null) {
            problem.setProperty("parametro", exception.getPropertyName());
        }
        return handleExceptionInternal(exception, problem, headers, status, request);
    }

    private record FieldProblem(String campo, String mensaje) {
    }

    @ExceptionHandler({AccountNotFoundException.class, MovementNotFoundException.class})
    ProblemDetail notFound(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler({CustomerUnavailableException.class, MovementConflictException.class})
    ProblemDetail conflict(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(InvalidMovementException.class)
    ProblemDetail invalidMovement(InvalidMovementException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail integrityConflict(DataIntegrityViolationException exception) {
        if (exception.getCause() instanceof ConstraintViolationException violation
                && "account_account_number_key".equals(violation.getConstraintName())) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Ya existe el número de cuenta");
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Los datos entran en conflicto con un registro existente");
    }
}
