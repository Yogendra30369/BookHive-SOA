package com.bookhive.borrowservice.controller;

import com.bookhive.borrowservice.dto.BorrowRequest;
import com.bookhive.borrowservice.model.Borrow;
import com.bookhive.borrowservice.service.BorrowService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class BorrowControllerTest {

    private final BorrowService service = mock(BorrowService.class);
    private final BorrowController controller = new BorrowController(service);

    @Test
    void borrowerCanReadOwnBorrow() {
        Borrow borrow = Borrow.builder().borrowId(1L).userId(2L).bookId(3L)
                .status(Borrow.BorrowStatus.ACTIVE).build();
        when(service.getBorrowById(1L)).thenReturn(borrow);

        assertSame(borrow, controller.getBorrowById(1L, userJwt()).getBody());
    }

    @Test
    void borrowerCannotReadAnotherUsersBorrow() {
        when(service.getBorrowById(1L)).thenReturn(
                Borrow.builder().borrowId(1L).userId(99L).build());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> controller.getBorrowById(1L, userJwt()));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void reserveUsesAuthenticatedIdentityInsteadOfRequestIdentity() {
        BorrowRequest request = BorrowRequest.builder()
                .userId(99L).bookId(3L).userName("forged").build();
        Borrow saved = Borrow.builder().borrowId(4L).userId(2L).bookId(3L).build();
        when(service.reserveBook(request)).thenReturn(saved);

        assertEquals(HttpStatus.CREATED, controller.reserveBook(request, userJwt()).getStatusCode());
        verify(service).reserveBook(argThat(reservation ->
                reservation.getUserId().equals(2L)
                        && reservation.getUserName().equals("reader")));
    }

    private Jwt userJwt() {
        return Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .subject("reader")
                .claim("userId", 2L)
                .claim("role", "USER")
                .build();
    }
}
