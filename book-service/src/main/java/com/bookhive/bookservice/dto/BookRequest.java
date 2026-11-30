package com.bookhive.bookservice.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookRequest {
    @NotBlank
    @Size(max = 200)
    private String title;
    @NotBlank
    @Size(max = 150)
    private String author;
    @Size(max = 100)
    private String type;
    @Size(max = 100)
    private String category;
    @Size(max = 1000)
    private String cover;
    @Size(max = 30)
    private String isbn;
    @Size(max = 150)
    private String publisher;
    private Integer year;
    @Size(max = 10000)
    private String description;
    @NotNull
    @PositiveOrZero
    private Integer totalCopies;
    @NotNull
    @PositiveOrZero
    private Integer availableCopies;

    @AssertTrue(message = "Available copies cannot exceed total copies")
    public boolean isInventoryConsistent() {
        return totalCopies == null || availableCopies == null || availableCopies <= totalCopies;
    }

    // Explicit getters and setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCover() { return cover; }
    public void setCover(String cover) { this.cover = cover; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getTotalCopies() { return totalCopies; }
    public void setTotalCopies(Integer totalCopies) { this.totalCopies = totalCopies; }

    public Integer getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(Integer availableCopies) { this.availableCopies = availableCopies; }
}
