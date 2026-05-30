package com.librarymanagementsystem.observer;

import java.util.ArrayList;
import java.util.List;

public class BookAvailabilityNotifier implements BookAvailabilitySubject {

    private final List<BookAvailabilityObserver> observers = new ArrayList<>();

    @Override
    public void registerObserver(BookAvailabilityObserver observer) {
        observers.add(observer);
    }

    @Override
    public void unregisterObserver(BookAvailabilityObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyBookAvailable(String isbn) {
        for (BookAvailabilityObserver observer : observers) {
            observer.onBookAvailable(isbn);
        }
    }
}
