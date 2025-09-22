package com.example.demos2.ControllerTest;

import com.example.demos2.Model.Author;
import com.example.demos2.Model.Book;
import com.example.demos2.Service.BookService;
import com.example.demos2.controller.BookController;
import com.example.demos2.dto.BookDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;

class BookControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController bookController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(bookController).build();
    }

    private Book getSampleBook() {
        Author author = new Author();
        author.setId(1L);
        author.setName("Author1");

        Book book = new Book();
        book.setId(1L);
        book.setTitle("Book1");
        book.setAuthor(author);
        return book;
    }

    @Test
    void testGetAllBooks() throws Exception {
        Book book = getSampleBook();
        Page<Book> page = new PageImpl<>(Collections.singletonList(book), PageRequest.of(0, 5), 1);

        when(bookService.getAllBooks(any())).thenReturn(CompletableFuture.completedFuture(page));

        mockMvc.perform(get("/books")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Book1"))
                .andExpect(jsonPath("$.content[0].author").value("Author1"));

        verify(bookService, times(1)).getAllBooks(any());
    }

    @Test
    void testSearchBooks() throws Exception {
        Book book = getSampleBook();
        when(bookService.findBooksByParams("Book1", "Author1")).thenReturn(Collections.singletonList(book));

        mockMvc.perform(get("/books/search")
                        .param("title", "Book1")
                        .param("author", "Author1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Book1"))
                .andExpect(jsonPath("$[0].author").value("Author1"));

        verify(bookService, times(1)).findBooksByParams("Book1", "Author1");
    }

    @Test
    void testGetBookTitleOrDefault_Found() throws Exception {
        Book book = getSampleBook();
        when(bookService.getBookById(1L)).thenReturn(Optional.of(book));

        mockMvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Book1"));

        verify(bookService, times(1)).getBookById(1L);
    }

    @Test
    void testGetBookTitleOrDefault_NotFound() throws Exception {
        when(bookService.getBookById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/books/99"))
                .andExpect(status().isOk())
                .andExpect(content().string("Book not found for this id"));

        verify(bookService, times(1)).getBookById(99L);
    }

    @Test
    void testCreateBook() throws Exception {
        Book book = getSampleBook();
        BookDTO dto = new BookDTO();
        dto.setId(1L);
        dto.setTitle("Book1");
        dto.setAuthor("Author1");

        when(bookService.createBook(any(Book.class))).thenReturn(book);

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Book1"))
                .andExpect(jsonPath("$.author").value("Author1"));

        verify(bookService, times(1)).createBook(any(Book.class));
    }

    @Test
    void testDeleteBook() throws Exception {
        doNothing().when(bookService).deleteBook(1L);

        mockMvc.perform(delete("/books/1"))
                .andExpect(status().isOk());

        verify(bookService, times(1)).deleteBook(1L);
}
}
