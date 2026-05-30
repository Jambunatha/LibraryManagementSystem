package com.librarymanagementsystem.service;

import com.librarymanagementsystem.enums.BookStatus;
import com.librarymanagementsystem.exception.LibraryException;
import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class BookService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public void addBook(Book book) {
        if (bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new LibraryException("Book with ISBN " + book.getIsbn() + " already exists.");
        }
        bookRepository.save(book);
        LOGGER.info("Book with ISBN {} added successfully.", book.getIsbn());
    }

    public void updateBook(Book book) {
        if (bookRepository.findByIsbn(book.getIsbn()).isEmpty()) {
            throw new LibraryException("Book with ISBN " + book.getIsbn() + " not found.");
        }
        bookRepository.save(book);
        LOGGER.info("Book with ISBN {} updated successfully.", book.getIsbn());
    }

    public void removeBook(String isbn) {
        if (bookRepository.findByIsbn(isbn).isEmpty()) {
            throw new LibraryException("Book with ISBN " + isbn + " not found.");
        }
        bookRepository.deleteByIsbn(isbn);
        LOGGER.info("Book with ISBN {} removed successfully.", isbn);
    }

    public Book getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new LibraryException("Book not found: " + isbn));
    }

    public List<Book> searchByTitle(String title) {
        return bookRepository.findAll().stream()
                .filter(book -> containsIgnoreCase(book.getTitle(), title))
                .collect(Collectors.toList());
    }

    public List<Book> searchByAuthor(String author) {
        return bookRepository.findAll().stream()
                .filter(book -> containsIgnoreCase(book.getAuthor(), author))
                .collect(Collectors.toList());
    }

    public List<Book> searchByIsbn(String isbn) {
        return bookRepository.findAll().stream()
                .filter(book -> containsIgnoreCase(book.getIsbn(), isbn))
                .collect(Collectors.toList());
    }

    public List<Book> getInventoryByStatus(BookStatus status) {
        return bookRepository.findAll().stream()
                .filter(book -> book.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    private boolean containsIgnoreCase(String source, String query) {
        return source.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
    }
}
