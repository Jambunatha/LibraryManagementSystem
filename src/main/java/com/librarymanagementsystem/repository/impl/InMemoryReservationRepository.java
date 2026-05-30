package com.librarymanagementsystem.repository.impl;

import com.librarymanagementsystem.model.Reservation;
import com.librarymanagementsystem.repository.ReservationRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryReservationRepository implements ReservationRepository {

    private final Map<String, Deque<Reservation>> reservationByIsbn = new ConcurrentHashMap<>();

    @Override
    public void add(Reservation reservation) {
        reservationByIsbn.computeIfAbsent(reservation.getIsbn(), k -> new ArrayDeque<>())
                .addLast(reservation);
    }

    @Override
    public Optional<Reservation> peekFirst(String isbn) {
        Deque<Reservation> queue = reservationByIsbn.get(isbn);
        if (queue != null && !queue.isEmpty()) {
            return Optional.of(queue.peekFirst());
        }
        return Optional.empty();
    }

    @Override
    public Optional<Reservation> pollFirst(String isbn) {
        Deque<Reservation> queue = reservationByIsbn.get(isbn);
        if (queue == null || queue.isEmpty()) {
            return Optional.empty();
        }
        Reservation reservation = queue.pollFirst();
        if (queue.isEmpty()) {
            reservationByIsbn.remove(isbn);
        }
        return Optional.ofNullable(reservation);
    }

    @Override
    public List<Reservation> findByPatronId(String patronId) {
        List<Reservation> result = new ArrayList<>();
        for (Deque<Reservation> queue : reservationByIsbn.values()) {
            for (Reservation reservation : queue) {
                if (reservation.getPatronId().equals(patronId)) {
                    result.add(reservation);
                }
            }
        }
        return result;
    }
}
