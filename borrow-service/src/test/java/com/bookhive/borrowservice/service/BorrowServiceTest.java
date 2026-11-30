package com.bookhive.borrowservice.service;

import com.bookhive.borrowservice.dto.BorrowRequest;
import com.bookhive.borrowservice.dto.BookSummary;
import com.bookhive.borrowservice.feign.BookServiceClient;
import com.bookhive.borrowservice.feign.FineServiceClient;
import com.bookhive.borrowservice.model.Borrow;
import com.bookhive.borrowservice.repository.BorrowRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowServiceTest {
    @Mock BorrowRepository borrowRepository;
    @Mock BookServiceClient bookServiceClient;
    @Mock FineServiceClient fineServiceClient;
    private BorrowService service;

    @BeforeEach
    void setUp() {
        service = new BorrowService(borrowRepository, bookServiceClient, fineServiceClient);
        ReflectionTestUtils.setField(service, "defaultLoanPeriod", 14);
        ReflectionTestUtils.setField(service, "fineRatePerDay", 2.50d);
    }

    @Test
    void reserveBookDecrementsCopyAndCreatesReservation() {
        when(borrowRepository.existsByUserIdAndBookIdAndStatusIn(eq(7L), eq(3L), anyList())).thenReturn(false);
        when(bookServiceClient.getBook(3L)).thenReturn(new BookSummary("Dune"));
        when(borrowRepository.save(any(Borrow.class))).thenAnswer(invocation -> invocation.getArgument(0));
        BorrowRequest request = BorrowRequest.builder().userId(7L).bookId(3L).loanDays(7).build();

        Borrow result = service.reserveBook(request);

        assertEquals(Borrow.BorrowStatus.RESERVED, result.getStatus());
        assertEquals(LocalDate.now().plusDays(7), result.getReturnDate());
        verify(bookServiceClient).decrementCopy(3L);
    }

    @Test
    void failedReservationPersistenceCompensatesInventory() {
        when(borrowRepository.existsByUserIdAndBookIdAndStatusIn(eq(7L), eq(3L), anyList())).thenReturn(false);
        when(bookServiceClient.getBook(3L)).thenReturn(new BookSummary("Dune"));
        when(borrowRepository.save(any(Borrow.class))).thenThrow(new IllegalStateException("database unavailable"));
        BorrowRequest request = BorrowRequest.builder().userId(7L).bookId(3L).build();

        assertThrows(IllegalStateException.class, () -> service.reserveBook(request));

        verify(bookServiceClient).decrementCopy(3L);
        verify(bookServiceClient).incrementCopy(3L);
    }

    @Test
    void duplicateReservationIsRejected() {
        when(borrowRepository.existsByUserIdAndBookIdAndStatusIn(eq(7L), eq(3L), anyList())).thenReturn(true);

        assertThrows(RuntimeException.class, () -> service.reserveBook(
                BorrowRequest.builder().userId(7L).bookId(3L).build()));
        verifyNoInteractions(bookServiceClient);
    }

    @Test
    void returnBookMarksReturnedAndRestoresCopy() {
        Borrow borrow = Borrow.builder().borrowId(5L).userId(7L).bookId(3L)
                .returnDate(LocalDate.now().plusDays(1)).status(Borrow.BorrowStatus.ACTIVE).build();
        when(borrowRepository.findById(5L)).thenReturn(Optional.of(borrow));
        when(borrowRepository.save(borrow)).thenReturn(borrow);

        Borrow result = service.returnBook(5L);

        assertEquals(Borrow.BorrowStatus.RETURNED, result.getStatus());
        assertEquals(LocalDate.now(), result.getActualReturnDate());
        verify(bookServiceClient).incrementCopy(3L);
    }

    @Test
    void missingBorrowIsReported() {
        when(borrowRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.getBorrowById(404L));
    }
}
