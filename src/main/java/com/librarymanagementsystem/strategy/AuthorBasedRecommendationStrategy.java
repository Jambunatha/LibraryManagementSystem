package com.librarymanagementsystem.strategy;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Patron;

import java.util.*;
import java.util.stream.Collectors;

public class AuthorBasedRecommendationStrategy implements RecommendationStrategy {

    @Override
    public List<Book> recommend(Patron patron, List<Book> catalog, List<Loan> history, int limit) {
        Map<String, Integer> authorCounts = new HashMap<>();
        Set<String> borrowedIsbns = history.stream().map(Loan::getIsbn).collect(Collectors.toSet());

        for (Book book : catalog) {
            if (borrowedIsbns.contains(book.getIsbn())) {
                authorCounts.merge(book.getAuthor(), 1, Integer::sum);
            }
        }
        for (String preferredAuthor : patron.getPreferredAuthors()) {
            authorCounts.merge(preferredAuthor, 2, Integer::sum);
        }

        List<Book> recommendations = new ArrayList<>(catalog);
        recommendations.removeIf(book -> borrowedIsbns.contains(book.getIsbn()));
        recommendations.sort(Comparator
                .comparingInt((Book b) -> authorCounts.getOrDefault(b.getAuthor(), 0))
                .reversed()
                .thenComparing(Book::getTitle));

        return recommendations.stream().limit(Math.max(limit, 0)).toList();
    }
}
