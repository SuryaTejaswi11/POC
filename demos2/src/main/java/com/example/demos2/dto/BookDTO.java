package com.example.demos2.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@JsonSerialize(using = BookDTOSerializer.class)
public class BookDTO {

    private Long id;
    
    @NotNull(message = "Title must not be null")
    @Size(min = 2, message = "Title must have at least 2 characters")
    private String title;

    @NotNull(message = "Author must not be null")
    @Size(min = 2, message = "Author must have at least 2 characters")
    private String author;

    // Getters and setters
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }

    public void setAuthor(String author) { this.author=author;}
}
