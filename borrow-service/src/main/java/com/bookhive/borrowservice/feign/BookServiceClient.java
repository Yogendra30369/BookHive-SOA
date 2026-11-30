package com.bookhive.borrowservice.feign;

import com.bookhive.borrowservice.dto.BookSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "book-service")
public interface BookServiceClient {

    @PutMapping("/api/books/{id}/decrement")
    void decrementCopy(@PathVariable("id") Long bookId);

    @PutMapping("/api/books/{id}/increment")
    void incrementCopy(@PathVariable("id") Long bookId);

    @GetMapping("/api/books/{id}")
    BookSummary getBook(@PathVariable("id") Long bookId);
}