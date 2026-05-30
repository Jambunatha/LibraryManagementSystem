package com.librarymanagementsystem.service;

import com.librarymanagementsystem.enums.BookStatus;
import com.librarymanagementsystem.exception.LibraryException;
import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Patron;
import com.librarymanagementsystem.observer.BookAvailabilitySubject;
import com.librarymanagementsystem.repository.BookRepository;
import com.librarymanagementsystem.repository.LoanRepository;
import com.librarymanagementsystem.repository.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.UUID;

public class LendingService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LendingService.class);
    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final LoanRepository loanRepository;
    private final ReservationService reservationService;
    private final BookAvailabilitySubject availabilitySubject;

    public LendingService(BookRepository bookRepository,
                          PatronRepository patronRepository,
                          LoanRepository loanRepository,
                          ReservationService reservationService,
                          BookAvailabilitySubject availabilitySubject) {
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.loanRepository = loanRepository;
        this.reservationService = reservationService;
        this.availabilitySubject = availabilitySubject;
    }

    public Loan checkoutBook(String isbn, String patronId, int loanDays) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new LibraryException("Book not found: " + isbn));
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new LibraryException("Patron not found: " + patronId));

        if (book.getStatus() == BookStatus.CHECKED_OUT) {
            throw new LibraryException("Book is currently checked out: " + isbn);
        }
        if (book.getStatus() == BookStatus.RESERVED) {
            reservationService.validateReservationForCheckout(isbn, patronId);
        }

        LocalDate checkoutDate = LocalDate.now();
        LocalDate dueDate = checkoutDate.plusDays(Math.max(loanDays, 1));
        Loan loan = new Loan(UUID.randomUUID().toString(), isbn, patronId, checkoutDate, dueDate);

        book.setStatus(BookStatus.CHECKED_OUT);
        patron.addBorrowedBook(isbn);

        loanRepository.save(loan);
        bookRepository.save(book);
        patronRepository.save(patron);

        LOGGER.info("Checked out ISBN {} to patron {}", isbn, patronId);
        return loan;
    }

    public void returnBook(String isbn) {
        Loan loan = loanRepository.findActiveByIsbn(isbn)
                .orElseThrow(() -> new LibraryException("No active loan found for ISBN: " + isbn));
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new LibraryException("Book not found: " + isbn));

        loan.returnBook(LocalDate.now());
        loanRepository.save(loan);

        book.setStatus(BookStatus.AVAILABLE);
        bookRepository.save(book);

        availabilitySubject.notifyBookAvailable(isbn);
        LOGGER.info("Book returned: {}", isbn);
    }
}
