package com.bookhive.borrowservice.controller;

import com.bookhive.borrowservice.model.Borrow;
import com.bookhive.borrowservice.service.BorrowService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import jakarta.servlet.ServletException;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BorrowControllerTest {
    private final BorrowService service = mock(BorrowService.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new BorrowController(service)).build();

    @Test
    void getBorrowReturnsJson() throws Exception {
        when(service.getBorrowById(1L)).thenReturn(Borrow.builder().borrowId(1L).userId(2L)
                .bookId(3L).status(Borrow.BorrowStatus.ACTIVE).build());

        mockMvc.perform(get("/api/borrows/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.borrowId").value(1))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void missingBorrowReturnsServerErrorFromExistingBehavior() throws Exception {
        when(service.getBorrowById(99L)).thenThrow(new RuntimeException("Borrow record not found"));
        org.junit.jupiter.api.Assertions.assertThrows(ServletException.class,
                () -> mockMvc.perform(get("/api/borrows/99")));
    }
}
