package com.librarymanagementsystem.repository;

import com.librarymanagementsystem.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {

    void save(Book book);

    void deleteByIsbn(String isbn);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findAll();
}
