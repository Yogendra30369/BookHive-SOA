package com.bookhive.borrowservice.controller;

import com.bookhive.borrowservice.dto.BorrowRequest;
import com.bookhive.borrowservice.model.Borrow;
import com.bookhive.borrowservice.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    private final BorrowService borrowService;

    @Autowired
    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Borrow>> getAllBorrows() {
        return ResponseEntity.ok(borrowService.getAllBorrows());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Borrow> getBorrowById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        Borrow borrow = borrowService.getBorrowById(id);
        requireOwnerOrAdmin(borrow, jwt);
        return ResponseEntity.ok(borrow);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Borrow>> getBorrowsByUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal Jwt jwt) {
        if (!isAdmin(jwt) && userId != authenticatedUserId(jwt)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own borrow records");
        }
        return ResponseEntity.ok(borrowService.getBorrowsByUser(userId));
    }

    @PostMapping("/reserve")
    public ResponseEntity<Borrow> reserveBook(
            @Valid @RequestBody BorrowRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        request.setUserId(authenticatedUserId(jwt));
        request.setUserName(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(borrowService.reserveBook(request));
    }

    @PutMapping("/{id}/collect")
    public ResponseEntity<Borrow> markCollected(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        requireOwnerOrAdmin(borrowService.getBorrowById(id), jwt);
        return ResponseEntity.ok(borrowService.markCollected(id));
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<Borrow> returnBook(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        requireOwnerOrAdmin(borrowService.getBorrowById(id), jwt);
        return ResponseEntity.ok(borrowService.returnBook(id));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Borrow Service is running");
    }

    private void requireOwnerOrAdmin(Borrow borrow, Jwt jwt) {
        if (!isAdmin(jwt) && borrow.getUserId() != authenticatedUserId(jwt)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only access your own borrow records");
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