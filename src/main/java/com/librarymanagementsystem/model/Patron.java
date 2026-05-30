package com.librarymanagementsystem.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Patron {
    private final String patronId;
    private String name;
    private String email;
    private final List<String> borrowedHistory;
    private final Set<String> preferredAuthors;

    public Patron(String patronId, String name, String email) {
        this.patronId = patronId;
        this.name = name;
        this.email = email;
        this.borrowedHistory = new ArrayList<>();
        this.preferredAuthors = new HashSet<>();
    }

    public String getPatronId() {
        return patronId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<String> getBorrowedHistory() {
        return List.copyOf(borrowedHistory);
    }

    public void addBorrowedBook(String isbn) {
        borrowedHistory.add(isbn);
    }

    public Set<String> getPreferredAuthors() {
        return Set.copyOf(preferredAuthors);
    }

    public void addPreferredAuthor(String author) {
        preferredAuthors.add(author);
    }
}
