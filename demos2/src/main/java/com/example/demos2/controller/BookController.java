package com.example.demos2.controller;

import com.example.demos2.Model.Author;
import com.example.demos2.Model.Book;
import com.example.demos2.Service.BookService;
import com.example.demos2.dto.BookDTO;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
//import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/books")
public class BookController {

    private static final Logger logger = LoggerFactory.getLogger(BookController.class);

    @Autowired
    private BookService bookService;

    private BookDTO convertToDTO(Book book) {
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor().getName());
        return dto;
    }

    private Book convertToEntity(BookDTO dto) {
        Book book = new Book();
        book.setId(dto.getId());
        book.setTitle(dto.getTitle());

        Author author = new Author();
        author.setName(dto.getAuthor());
        book.setAuthor(author);

        return book;
    }

    // ✅ Pagination GET endpoint
   @GetMapping
public CompletableFuture<Page<BookDTO>> getAllBooks(@PageableDefault(size = 5, sort = "id") Pageable pageable) {
    logger.info("Fetching all books with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());

    return bookService.getAllBooks(pageable)
            .thenApply(booksPage -> booksPage.map(this::convertToDTO));
}

    // Query param-based search
    @GetMapping("/search")
    public List<BookDTO> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author) {

        logger.info("Searching books with title='{}' and author='{}'", title, author);
        return bookService.findBooksByParams(title, author).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public BookDTO getBookTitleOrDefault(@PathVariable Long id) {
        logger.info("Fetching book title for ID: {}", id);
        return bookService.getBookById(id)
            .map(this::convertToDTO)
            .orElseThrow(() -> new RuntimeException("Book not found for this id"));
}
    @GetMapping("/explicit/{id}")
   public String getBookExplicit(@PathVariable Long id) {
        BookDTO bookDTO = bookService.getBookById(id)
        .map(this::convertToDTO)
        .orElseThrow(() -> new RuntimeException("Book not found"));

    // Explicit serialization
    return SerializationUtil.serialize(bookDTO);
            }
    @PostMapping
    public BookDTO createBook(@Valid @RequestBody BookDTO bookDTO) {
        logger.info("Creating book with title: {}", bookDTO.getTitle());
        Book book = convertToEntity(bookDTO);
        Book savedBook = bookService.createBook(book);
        return convertToDTO(savedBook);
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable Long id) {
        logger.info("Deleting book with ID: {}", id);
        bookService.deleteBook(id);
}
}
