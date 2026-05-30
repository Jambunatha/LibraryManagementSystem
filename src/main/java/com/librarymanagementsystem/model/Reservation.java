package com.librarymanagementsystem.model;

import java.time.LocalDateTime;

public class Reservation {

    private final String isbn;
    private final String patronId;
    private final LocalDateTime reservationDate;

    public Reservation(String isbn, String patronId, LocalDateTime reservationDate) {
        this.isbn = isbn;
        this.patronId = patronId;
        this.reservationDate = reservationDate;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getPatronId() {
        return patronId;
    }

    public LocalDateTime getReservationDate() {
        return reservationDate;
    }
}
