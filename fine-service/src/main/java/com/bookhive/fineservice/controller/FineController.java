package com.bookhive.fineservice.controller;

import com.bookhive.fineservice.dto.FineRequest;
import com.bookhive.fineservice.dto.PaymentRequest;
import com.bookhive.fineservice.model.Fine;
import com.bookhive.fineservice.service.FineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/fines")
public class FineController {

    private final FineService fineService;

    @Autowired
    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Fine>> getAllFines() {
        return ResponseEntity.ok(fineService.getAllFines());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Fine> getFineById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        Fine fine = fineService.getFineById(id);
        requireOwnerOrAdmin(fine, jwt);
        return ResponseEntity.ok(fine);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Fine>> getFinesByUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal Jwt jwt) {
        if (!isAdmin(jwt) && userId != authenticatedUserId(jwt)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own fines");
        }
        return ResponseEntity.ok(fineService.getFinesByUserId(userId));
    }

    @PostMapping("/create")
    public ResponseEntity<Fine> createFine(@Valid @RequestBody FineRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fineService.createFine(request));
    }

    @PutMapping("/{id}/pay")
    public ResponseEntity<Fine> payFine(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) PaymentRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        requireOwnerOrAdmin(fineService.getFineById(id), jwt);
        if (request == null) {
            request = new PaymentRequest("Online Payment", null);
        }
        return ResponseEntity.ok(fineService.payFine(id, request));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Fine Service is running");
    }

    private void requireOwnerOrAdmin(Fine fine, Jwt jwt) {
        if (!isAdmin(jwt) && fine.getUserId() != authenticatedUserId(jwt)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only access your own fines");
        }
    }

    private boolean isAdmin(Jwt jwt) {
        return "ADMIN".equals(jwt.getClaimAsString("role"));
    }

    private long authenticatedUserId(Jwt jwt) {
        Object claim = jwt.getClaim("userId");
        if (claim instanceof Number number && number.longValue() > 0) {
            return number.longValue();
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token does not contain a valid user ID");
    }
}