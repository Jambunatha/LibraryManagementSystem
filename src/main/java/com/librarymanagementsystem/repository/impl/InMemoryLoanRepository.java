package com.librarymanagementsystem.repository.impl;

import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.repository.LoanRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryLoanRepository implements LoanRepository {

    private final Map<String, Loan> loans = new ConcurrentHashMap<>();

    @Override
    public void save(Loan loan) {
        loans.put(loan.getLoanId(), loan);
    }

    @Override
    public Optional<Loan> findById(String loanId) {
        return Optional.ofNullable(loans.get(loanId));
    }

    @Override
    public Optional<Loan> findActiveByIsbn(String isbn) {
        return loans.values().stream()
                .filter(loan -> loan.getIsbn().equals(isbn) && loan.isActive())
                .findFirst();
    }

    @Override
    public List<Loan> findByPatronId(String patronId) {
        return loans.values().stream()
                .filter(loan -> loan.getPatronId().equals(patronId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Loan> findAll() {
        return new ArrayList<>(loans.values());
    }
}
