package com.example.demos2.BookServiceTest;

import com.example.demos2.Model.Author;
import com.example.demos2.Model.Book;
import com.example.demos2.Repository.AuthorRepository;
import com.example.demos2.Repository.BookRepository;
import com.example.demos2.Service.BookService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.*;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookService bookService;

    private Book book;
    private Author author;

    @BeforeEach
    void setup() {
        author = new Author();
        author.setId(1L);
        author.setName("Author1");

        book = new Book();
        book.setId(1L);
        book.setTitle("Book1");
        book.setAuthor(author);
    }

    @Test
    void testGetAllBooks() throws Exception {
        Page<Book> page = new PageImpl<>(Collections.singletonList(book), PageRequest.of(0, 5), 1);

        when(bookRepository.findAll(any(PageRequest.class))).thenReturn(page);

        CompletableFuture<Page<Book>> future = bookService.getAllBooks(PageRequest.of(0, 5));
        Page<Book> result = future.get();

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Book1");

        verify(bookRepository, times(1)).findAll(any(PageRequest.class));
    }

    @Test
    void testGetBookById_Found() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        Optional<Book> result = bookService.getBookById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Book1");

        verify(bookRepository, times(1)).findById(1L);
    }

    @Test
    void testGetBookById_NotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Book> result = bookService.getBookById(99L);

        assertThat(result).isEmpty();

        verify(bookRepository, times(1)).findById(99L);
    }

    @Test
    void testCreateBook_NewAuthor() {
        when(authorRepository.findByNameIgnoreCase("Author1")).thenReturn(Optional.empty());
        when(authorRepository.save(any(Author.class))).thenReturn(author);
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        Book result = bookService.createBook(book);

        assertThat(result.getAuthor().getName()).isEqualTo("Author1");
        verify(authorRepository, times(1)).save(any(Author.class));
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void testCreateBook_ExistingAuthor() {
        when(authorRepository.findByNameIgnoreCase("Author1")).thenReturn(Optional.of(author));
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        Book result = bookService.createBook(book);

        assertThat(result.getAuthor().getName()).isEqualTo("Author1");
        verify(authorRepository, never()).save(any(Author.class));
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void testCreateBook_AuthorMissing_ThrowsException() {
        Book badBook = new Book();
        badBook.setTitle("BadBook");
        badBook.setAuthor(new Author()); // no name

        assertThatThrownBy(() -> bookService.createBook(badBook))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Author name is required");
    }

    @Test
    void testDeleteBook() {
        doNothing().when(bookRepository).deleteById(1L);

        bookService.deleteBook(1L);

        verify(bookRepository, times(1)).deleteById(1L);
    }

    @Test
    void testFindBooksByParams_BothTitleAndAuthor() {
        when(bookRepository.findByTitleContainingIgnoreCaseAndAuthor_NameContainingIgnoreCase("Book1", "Author1"))
                .thenReturn(Collections.singletonList(book));

        List<Book> result = bookService.findBooksByParams("Book1", "Author1");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Book1");
    }

    @Test
    void testFindBooksByParams_TitleOnly() {
        when(bookRepository.findByTitleContainingIgnoreCase("Book1"))
                .thenReturn(Collections.singletonList(book));

        List<Book> result = bookService.findBooksByParams("Book1", null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Book1");
    }

    @Test
    void testFindBooksByParams_AuthorOnly() {
        when(bookRepository.findByAuthor_NameContainingIgnoreCase("Author1"))
                .thenReturn(Collections.singletonList(book));

        List<Book> result = bookService.findBooksByParams(null, "Author1");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAuthor().getName()).isEqualTo("Author1");
    }

    @Test
    void testFindBooksByParams_NoParams() {
        when(bookRepository.findAll()).thenReturn(Collections.singletonList(book));

        List<Book> result = bookService.findBooksByParams(null, null);

        assertThat(result).hasSize(1);
}
}
