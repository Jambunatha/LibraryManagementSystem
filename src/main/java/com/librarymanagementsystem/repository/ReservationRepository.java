package com.librarymanagementsystem.repository;

import com.librarymanagementsystem.model.Reservation;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository {

    void add(Reservation reservation);

    Optional<Reservation> peekFirst(String isbn);

    Optional<Reservation> pollFirst(String isbn);

    List<Reservation> findByPatronId(String patronId);
}
