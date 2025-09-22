package com.example.demos2.Service;

import com.example.demos2.Model.Author;
import com.example.demos2.Model.Book;
import com.example.demos2.Repository.AuthorRepository;
import com.example.demos2.Repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;


@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;
    @Async
    public CompletableFuture<Page<Book>> getAllBooks(Pageable pageable) {
        Page<Book> result = bookRepository.findAll(pageable);
        return CompletableFuture.completedFuture(result);
    }


    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    @Autowired
private AuthorRepository authorRepository;

public Book createBook(Book book) {
    Author author = book.getAuthor();

    if (author == null || author.getName() == null || author.getName().trim().isEmpty()) {
        throw new IllegalArgumentException("Author name is required");
    }
    Optional<Author> existingAuthor = authorRepository.findByNameIgnoreCase(author.getName());

    if (existingAuthor.isPresent()) {
        book.setAuthor(existingAuthor.get());
    } else {
        Author savedAuthor = authorRepository.save(author);
        book.setAuthor(savedAuthor);
    }

    return bookRepository.save(book);
    }
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    // Used by query param search in controller
    public List<Book> findBooksByParams(String title, String author) {
        if (title != null && author != null) {
            return bookRepository.findByTitleContainingIgnoreCaseAndAuthor_NameContainingIgnoreCase(title, author);
        } else if (title != null) {
            return bookRepository.findByTitleContainingIgnoreCase(title);
        } else if (author != null) {
            return bookRepository.findByAuthor_NameContainingIgnoreCase(author);
        } else {
            return bookRepository.findAll();
        }
    }

    public void setBookRepository(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
}
}