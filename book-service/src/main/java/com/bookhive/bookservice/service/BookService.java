package com.bookhive.bookservice.service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.bookhive.bookservice.dto.BookRequest;
import com.bookhive.bookservice.model.Book;
import com.bookhive.bookservice.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    @Autowired
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Book not found with id: " + id));
    }
    
    @Transactional(readOnly = true)
    public List<Book> searchBooks(String keyword) {
        return bookRepository.searchByKeyword(keyword);
    }

    @Transactional(readOnly = true)
    public List<Book> getAvailableBooks() {
        return bookRepository.findByAvailableCopiesGreaterThan(0);
    }

    @Transactional
    public Book addBook(BookRequest request) {
        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .type(request.getType())
                .category(request.getCategory())
                .isbn(request.getIsbn())
                .publisher(request.getPublisher())
                .year(request.getYear())
                .cover(request.getCover())
                .description(request.getDescription())
                .totalCopies(request.getTotalCopies())
                .availableCopies(request.getAvailableCopies())
                .build();
        return bookRepository.save(book);
    }

    @Transactional
    public Book updateBook(Long id, BookRequest request) {
        Book book = getBookById(id);
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setType(request.getType());
        book.setCategory(request.getCategory());
        book.setIsbn(request.getIsbn());
        book.setPublisher(request.getPublisher());
        book.setYear(request.getYear());
        book.setCover(request.getCover());
        book.setDescription(request.getDescription());
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(request.getAvailableCopies());
        return bookRepository.save(book);
    }

    @Transactional
    public void deleteBook(Long id) {
        getBookById(id);
        bookRepository.deleteById(id);
    }

    // Called by Borrow Service to reduce available copies
    @Transactional
    public Book decrementCopy(Long bookId) {
        Book book = bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Book not found with id: " + bookId));

        if (book.getAvailableCopies() <= 0) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No copies available for book: " + bookId);
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        return bookRepository.save(book);
    }

    // Called by Borrow Service when book is returned
    @Transactional
    public Book incrementCopy(Long bookId) {
        Book book = bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Book not found with id: " + bookId));
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "All copies are already available");
        }
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        return bookRepository.save(book);
    }
}
