package com.librarymanagementsystem.service;

import com.librarymanagementsystem.exception.LibraryException;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Patron;
import com.librarymanagementsystem.repository.LoanRepository;
import com.librarymanagementsystem.repository.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class PatronService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PatronService.class);

    private final PatronRepository patronRepository;
    private final LoanRepository loanRepository;

    public PatronService(PatronRepository patronRepository, LoanRepository loanRepository) {
        this.patronRepository = patronRepository;
        this.loanRepository = loanRepository;
    }

    public void addPatron(Patron patron) {
        if (patronRepository.findById(patron.getPatronId()).isPresent()) {
            throw new LibraryException("Patron already exists: " + patron.getPatronId());
        }
        patronRepository.save(patron);
        LOGGER.info("Patron added: {}", patron.getPatronId());
    }

    public void updatePatron(Patron patron) {
        if (patronRepository.findById(patron.getPatronId()).isEmpty()) {
            throw new LibraryException("Patron not found: " + patron.getPatronId());
        }
        patronRepository.save(patron);
        LOGGER.info("Patron updated: {}", patron.getPatronId());
    }

    public Patron getPatronById(String patronId) {
        return patronRepository.findById(patronId)
                .orElseThrow(() -> new LibraryException("Patron not found: " + patronId));
    }

    public List<Loan> getBorrowingHistory(String patronId) {
        getPatronById(patronId);
        return loanRepository.findByPatronId(patronId);
    }

    public List<Patron> getAllPatrons() {
        return patronRepository.findAll();
    }
}
