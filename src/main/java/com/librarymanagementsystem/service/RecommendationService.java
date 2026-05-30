package com.librarymanagementsystem.service;

import com.librarymanagementsystem.exception.LibraryException;
import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Patron;
import com.librarymanagementsystem.repository.BookRepository;
import com.librarymanagementsystem.repository.LoanRepository;
import com.librarymanagementsystem.repository.PatronRepository;
import com.librarymanagementsystem.strategy.RecommendationStrategy;

import java.util.List;

public class RecommendationService {

    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final LoanRepository loanRepository;
    private RecommendationStrategy recommendationStrategy;

    public RecommendationService(BookRepository bookRepository,
                                 PatronRepository patronRepository,
                                 LoanRepository loanRepository,
                                 RecommendationStrategy recommendationStrategy) {
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.loanRepository = loanRepository;
        this.recommendationStrategy = recommendationStrategy;
    }

    public void setRecommendationStrategy(RecommendationStrategy recommendationStrategy) {
        this.recommendationStrategy = recommendationStrategy;
    }

    public List<Book> recommendForPatron(String patronId, int limit) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new LibraryException("Patron not found: " + patronId));
        List<Loan> history = loanRepository.findByPatronId(patronId);
        List<Book> catalog = bookRepository.findAll();
        return recommendationStrategy.recommend(patron, catalog, history, limit);
    }
}
