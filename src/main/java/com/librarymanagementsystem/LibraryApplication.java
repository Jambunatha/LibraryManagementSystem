package com.librarymanagementsystem;

import com.librarymanagementsystem.enums.BookStatus;
import com.librarymanagementsystem.enums.NotificationType;
import com.librarymanagementsystem.factory.NotificationFactory;
import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Branch;
import com.librarymanagementsystem.model.Patron;
import com.librarymanagementsystem.notification.NotificationChannel;
import com.librarymanagementsystem.observer.BookAvailabilityNotifier;
import com.librarymanagementsystem.repository.*;
import com.librarymanagementsystem.repository.impl.*;
import com.librarymanagementsystem.service.*;
import com.librarymanagementsystem.strategy.AuthorBasedRecommendationStrategy;

public class LibraryApplication {

    public static void main(String[] args) {

        BookRepository bookRepository = new InMemoryBookRepository();
        PatronRepository patronRepository = new InMemoryPatronRepository();
        LoanRepository loanRepository = new InMemoryLoanRepository();
        BranchRepository branchRepository = new InMemoryBranchRepository();
        ReservationRepository reservationRepository = new InMemoryReservationRepository();

        NotificationChannel notificationChannel = NotificationFactory.createNotification(NotificationType.LOGGING);
        BookAvailabilityNotifier availabilityNotifier = new BookAvailabilityNotifier();

        BookService bookService = new BookService(bookRepository);
        PatronService patronService = new PatronService(patronRepository, loanRepository);
        BranchService branchService = new BranchService(branchRepository, bookRepository);
        ReservationService reservationService = new ReservationService(
                bookRepository, patronRepository, reservationRepository, notificationChannel
        );
        availabilityNotifier.registerObserver(reservationService);

        LendingService lendingService = new LendingService(
                bookRepository, patronRepository, loanRepository, reservationService, availabilityNotifier
        );
        RecommendationService recommendationService = new RecommendationService(
                bookRepository, patronRepository, loanRepository, new AuthorBasedRecommendationStrategy()
        );

        branchService.addBranch(new Branch("B1", "Central Branch", "Main Street 100"));
        branchService.addBranch(new Branch("B2", "West Branch", "West Avenue 20"));

        bookService.addBook(new Book("Clean Code", "Robert C. Martin",
                "ISBN-001", 2008, "Software", "B1"));
        bookService.addBook(new Book("Effective Java", "Joshua Bloch",
                "ISBN-002", 2018, "Software", "B1"));
        bookService.addBook(new Book("Refactoring", "Martin Fowler",
                "ISBN-003", 2018, "Software", "B1"));

        branchService.addBookToBranch("ISBN-001", "B1");
        branchService.addBookToBranch("ISBN-002", "B1");
        branchService.addBookToBranch("ISBN-003", "B1");

        Patron alice = new Patron("P1", "Alice", "alice@example.com");
        alice.addPreferredAuthor("Martin Fowler");
        patronService.addPatron(alice);
        patronService.addPatron(new Patron("P2", "Bob", "bob@example.com"));

        lendingService.checkoutBook("ISBN-001", "P1", 14);
        reservationService.reserveBook("ISBN-001", "P2");
        lendingService.returnBook("ISBN-001");
        lendingService.checkoutBook("ISBN-001", "P2", 7);

        branchService.transferBook("ISBN-003", "B1", "B2");

        System.out.println("Search by author Martin: " + bookService.searchByAuthor("Martin"));
        System.out.println("Available inventory: " + bookService.getInventoryByStatus(BookStatus.AVAILABLE));
        System.out.println("P1 borrowing history size: " + patronService.getBorrowingHistory("P1").size());
        System.out.println("Recommendations for P1: " + recommendationService.recommendForPatron("P1", 2));
    }
}
