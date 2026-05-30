package com.librarymanagementsystem.observer;

public interface BookAvailabilitySubject {

    void registerObserver(BookAvailabilityObserver observer);

    void unregisterObserver(BookAvailabilityObserver observer);

    void notifyBookAvailable(String isbn);
}
