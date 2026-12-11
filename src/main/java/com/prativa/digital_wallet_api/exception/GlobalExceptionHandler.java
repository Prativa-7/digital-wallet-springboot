package com.prativa.digital_wallet_api.exception;

import com.prativa.digital_wallet_api.dto.ApiErrorResponse;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<ApiErrorResponse> error(HttpStatus s, String message) {
        return ResponseEntity.status(s).body(new ApiErrorResponse(Instant.now(), s.value(), message));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> invalid(MethodArgumentNotValidException e) {
        return error(HttpStatus.BAD_REQUEST, e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage()).collect(Collectors.joining(", ")));
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingRequestHeaderException.class})
    ResponseEntity<ApiErrorResponse> malformed(Exception e) { return error(HttpStatus.BAD_REQUEST, "Invalid request"); }

    @ExceptionHandler({InsufficientBalanceException.class, IllegalArgumentException.class})
    ResponseEntity<ApiErrorResponse> bad(RuntimeException e) { return error(HttpStatus.BAD_REQUEST, e.getMessage()); }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ApiErrorResponse> auth(AuthenticationException e) { return error(HttpStatus.UNAUTHORIZED, "Invalid email or password"); }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiErrorResponse> denied(AccessDeniedException e) { return error(HttpStatus.FORBIDDEN, "Access denied"); }

    @ExceptionHandler(WalletFrozenException.class)
    ResponseEntity<ApiErrorResponse> frozen(WalletFrozenException e) { return error(HttpStatus.FORBIDDEN, e.getMessage()); }

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiErrorResponse> missing(ResourceNotFoundException e) { return error(HttpStatus.NOT_FOUND, e.getMessage()); }

    @ExceptionHandler(DuplicateTransactionException.class)
    ResponseEntity<ApiErrorResponse> duplicate(DuplicateTransactionException e) { return error(HttpStatus.CONFLICT, e.getMessage()); }

    @ExceptionHandler({DataIntegrityViolationException.class, ConcurrencyFailureException.class})
    ResponseEntity<ApiErrorResponse> conflict(Exception e) { return error(HttpStatus.CONFLICT, "Conflicting request, please retry"); }
}