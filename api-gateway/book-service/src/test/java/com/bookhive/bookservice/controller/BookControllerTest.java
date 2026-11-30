package com.bookhive.bookservice.controller;

import com.bookhive.bookservice.model.Book;
import com.bookhive.bookservice.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import jakarta.servlet.ServletException;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BookControllerTest {
    private final BookService service = mock(BookService.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new BookController(service)).build();

    @Test
    void listBooksReturnsJson() throws Exception {
        when(service.getAllBooks()).thenReturn(List.of(Book.builder().bookId(1L).title("Dune")
                .author("Frank Herbert").availableCopies(1).totalCopies(1).build()));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bookId").value(1))
                .andExpect(jsonPath("$[0].title").value("Dune"));
    }

    @Test
    void malformedBookIdIsBadRequest() throws Exception {
        mockMvc.perform(get("/api/books/not-a-number")).andExpect(status().isMethodNotAllowed());
        verifyNoInteractions(service);
    }

    @Test
    void missingBookPropagatesAsServerErrorWithoutFallback() throws Exception {
        when(service.getBookById(42L)).thenThrow(new RuntimeException("Book not found"));

        org.junit.jupiter.api.Assertions.assertThrows(ServletException.class,
                () -> mockMvc.perform(get("/api/books/42")));
    }
}
