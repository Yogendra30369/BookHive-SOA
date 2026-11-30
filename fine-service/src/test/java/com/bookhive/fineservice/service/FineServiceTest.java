package com.bookhive.fineservice.service;

import com.bookhive.fineservice.dto.FineRequest;
import com.bookhive.fineservice.dto.PaymentRequest;
import com.bookhive.fineservice.model.Fine;
import com.bookhive.fineservice.repository.FineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FineServiceTest {
    @Mock FineRepository fineRepository;
    private FineService service;

    @BeforeEach
    void setUp() { service = new FineService(fineRepository); }

    @Test
    void createFineReturnsExistingUnpaidFine() {
        Fine existing = Fine.builder().fineId(1L).borrowId(4L).status(Fine.FineStatus.UNPAID).build();
        when(fineRepository.findFirstByBorrowIdOrderByFineIdAsc(4L))
                .thenReturn(Optional.of(existing));

        assertSame(existing, service.createFine(FineRequest.builder().borrowId(4L).amount(5.0).build()));
        verify(fineRepository, never()).save(any());
    }

    @Test
    void createFineSavesNewFine() {
        when(fineRepository.findFirstByBorrowIdOrderByFineIdAsc(4L))
                .thenReturn(Optional.empty());
        when(fineRepository.save(any(Fine.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Fine result = service.createFine(FineRequest.builder().borrowId(4L).userId(7L).amount(5.0)
                .daysLate(2L).ratePerDay(2.5).build());

        assertEquals(Fine.FineStatus.UNPAID, result.getStatus());
        assertEquals(5.0, result.getAmount());
        verify(fineRepository).save(any(Fine.class));
    }

    @Test
    void payFineSetsPaymentDetails() {
        Fine fine = Fine.builder().fineId(2L).status(Fine.FineStatus.UNPAID).build();
        when(fineRepository.findById(2L)).thenReturn(Optional.of(fine));
        when(fineRepository.save(fine)).thenReturn(fine);

        service.payFine(2L, new PaymentRequest("UPI", "TX-1"));

        assertEquals(Fine.FineStatus.PAID, fine.getStatus());
        assertEquals("UPI", fine.getPaymentMethod());
        assertEquals("TX-1", fine.getTransactionId());
        verify(fineRepository).save(fine);
    }

    @Test
    void missingFineIsReported() {
        when(fineRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.getFineById(404L));
    }
}
