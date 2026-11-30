package com.bookhive.fineservice.controller;

import com.bookhive.fineservice.dto.PaymentRequest;
import com.bookhive.fineservice.model.Fine;
import com.bookhive.fineservice.service.FineService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class FineControllerTest {

    private final FineService service = mock(FineService.class);
    private final FineController controller = new FineController(service);

    @Test
    void borrowerCanPayOwnFineWithDefaultPayment() {
        Fine unpaid = Fine.builder().fineId(1L).userId(2L).status(Fine.FineStatus.UNPAID).build();
        Fine paid = Fine.builder().fineId(1L).userId(2L).status(Fine.FineStatus.PAID).build();
        when(service.getFineById(1L)).thenReturn(unpaid);
        when(service.payFine(eq(1L), any(PaymentRequest.class))).thenReturn(paid);

        assertEquals(HttpStatus.OK, controller.payFine(1L, null, userJwt()).getStatusCode());
        verify(service).payFine(eq(1L), argThat(request ->
                "Online Payment".equals(request.getPaymentMethod())));
    }

    @Test
    void borrowerCannotAccessAnotherUsersFine() {
        when(service.getFineById(1L)).thenReturn(
                Fine.builder().fineId(1L).userId(99L).build());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> controller.getFineById(1L, userJwt()));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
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
