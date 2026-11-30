package com.bookhive.authservice.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestControllerAdvice
public class AuthExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> handleBadCredentials(
            BadCredentialsException e) {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                    "status", 401,
                    "message", "Incorrect username or password."
                ));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> handleError(
            ResponseStatusException e) {

        return ResponseEntity.status(e.getStatusCode())
                .body(Map.of(
                    "status", e.getStatusCode().value(),
                    "message", e.getReason() == null
                        ? "Request failed" : e.getReason()
                ));
    }
}