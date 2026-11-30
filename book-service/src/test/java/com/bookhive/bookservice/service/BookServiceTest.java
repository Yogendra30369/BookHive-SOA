package com.bookhive.bookservice.service;

import com.bookhive.bookservice.dto.BookRequest;
import com.bookhive.bookservice.model.Book;
import com.bookhive.bookservice.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock BookRepository bookRepository;
    private BookService service;

    @BeforeEach
    void setUp() { service = new BookService(bookRepository); }

    @Test
    void addBookMapsRequestAndSaves() {
    	BookRequest request = new BookRequest();

    	request.setTitle("Dune");
    	request.setAuthor("Frank Herbert");
    	request.setTotalCopies(3);
    	request.setAvailableCopies(2);
        Book saved = Book.builder().bookId(1L).title("Dune").author("Frank Herbert")
                .totalCopies(3).availableCopies(2).build();
        when(bookRepository.save(any(Book.class))).thenReturn(saved);

        assertEquals(1L, service.addBook(request).getBookId());
        verify(bookRepository).save(argThat(book -> "Dune".equals(book.getTitle())
                && book.getAvailableCopies() == 2));
    }

    @Test
    void missingBookThrowsAndDoesNotSave() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getBookById(99L));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void decrementCopyReducesAvailableCopies() {
        Book book = Book.builder().bookId(1L).availableCopies(2).build();
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        service.decrementCopy(1L);

        assertEquals(1, book.getAvailableCopies());
        verify(bookRepository).save(book);
    }

    @Test
    void decrementCopyRejectsUnavailableBook() {
        Book book = Book.builder().bookId(1L).availableCopies(0).build();
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));

        assertThrows(RuntimeException.class, () -> service.decrementCopy(1L));
        verify(bookRepository, never()).save(any());
    }
}
