package com.librarymanagementsystem.service;

import com.librarymanagementsystem.enums.BookStatus;
import com.librarymanagementsystem.exception.LibraryException;
import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Reservation;
import com.librarymanagementsystem.notification.NotificationChannel;
import com.librarymanagementsystem.observer.BookAvailabilityObserver;
import com.librarymanagementsystem.repository.BookRepository;
import com.librarymanagementsystem.repository.PatronRepository;
import com.librarymanagementsystem.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Optional;

public class ReservationService implements BookAvailabilityObserver {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReservationService.class);
    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final ReservationRepository reservationRepository;
    private final NotificationChannel notificationChannel;

    public ReservationService(BookRepository bookRepository,
                              PatronRepository patronRepository,
                              ReservationRepository reservationRepository,
                              NotificationChannel notificationChannel) {
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.reservationRepository = reservationRepository;
        this.notificationChannel = notificationChannel;
    }

    public void reserveBook(String isbn, String patronId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new LibraryException("Book not found: " + isbn));
        patronRepository.findById(patronId)
                .orElseThrow(() -> new LibraryException("Patron not found: " + patronId));

        if (book.getStatus() == BookStatus.AVAILABLE) {
            throw new LibraryException("Book is already available. Checkout directly instead of reserving.");
        }

        reservationRepository.add(new Reservation(isbn, patronId, LocalDateTime.now()));
        LOGGER.info("Reservation added for ISBN {} by patron {}", isbn, patronId);
    }

    public void validateReservationForCheckout(String isbn, String patronId) {
        Optional<Reservation> firstReservation = reservationRepository.peekFirst(isbn);
        if (firstReservation.isPresent() && !firstReservation.get().getPatronId().equalsIgnoreCase(patronId)) {
            throw new LibraryException("Book is reserved for another patron.");
        }
        firstReservation.ifPresent(reservation -> reservationRepository.pollFirst(isbn));
    }

    @Override
    public void onBookAvailable(String isbn) {
        Optional<Reservation> nextReservation = reservationRepository.pollFirst(isbn);
        if (nextReservation.isEmpty()) {
            return;
        }

        Reservation reservation = nextReservation.get();
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new LibraryException("Book not found: " + isbn));
        book.setStatus(BookStatus.RESERVED);
        bookRepository.save(book);

        notificationChannel.notifyPatron(reservation.getPatronId(),
                "Reserved book is now available: " + isbn);
        LOGGER.info("Book {} reserved for patron {}", isbn, reservation.getPatronId());
    }
}
