package com.bookhive.bookservice.controller;

import com.bookhive.bookservice.model.Book;
import com.bookhive.bookservice.exception.GlobalExceptionHandler;
import com.bookhive.bookservice.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BookControllerTest {
    private final BookService service = mock(BookService.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new BookController(service))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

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
        mockMvc.perform(get("/api/books/not-a-number")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void missingBookReturnsNotFoundErrorResponse() throws Exception {
        when(service.getBookById(42L)).thenThrow(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));

        mockMvc.perform(get("/api/books/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Book not found"));
    }

    @Test
    void invalidBookRequestReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType("application/json")
                        .content("{\"title\":\"\",\"author\":\"\",\"totalCopies\":-1,\"availableCopies\":3}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(service);
    }
}
