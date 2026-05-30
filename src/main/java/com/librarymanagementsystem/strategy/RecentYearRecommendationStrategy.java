package com.librarymanagementsystem.strategy;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Patron;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class RecentYearRecommendationStrategy implements RecommendationStrategy {
    @Override
    public List<Book> recommend(Patron patron, List<Book> catalog, List<Loan> history, int limit) {
        Set<String> borrowedIsbns = history.stream().map(Loan::getIsbn).collect(Collectors.toSet());
        return catalog.stream()
                .filter(book -> !borrowedIsbns.contains(book.getIsbn()))
                .sorted(Comparator.comparingInt(Book::getPublicationYear).reversed())
                .limit(Math.max(limit, 0))
                .toList();
    }
}
