# Library Management System

Java implementation of a Library Management System that demonstrates OOP, SOLID principles, and multiple design patterns.

## Features

- Book management: add, update, remove, and search by title, author, ISBN.
- Patron management: add and update patrons, and view borrowing history.
- Lending process: checkout and return books.
- Inventory management: track available, borrowed, reserved, and in-transit books.
- Multi-branch support: add branches and transfer books.
- Reservation system: queue reservations and notify patrons when books become available.
- Recommendation system: strategy-based recommendations using borrowing history and preferences.

## Design Patterns Used

- Observer Pattern:
  - `BookAvailabilityNotifier` (subject) notifies observers when a book is returned.
  - `ReservationService` (observer) reacts by assigning next reservation and notifying patron.
- Factory Pattern:
  - `NotificationFactory` creates notification channels (`CONSOLE`, `LOGGING`).
- Strategy Pattern:
  - `RecommendationService` delegates recommendation logic to interchangeable strategies.

## SOLID Highlights

- Single Responsibility: each service handles one business domain.
- Open/Closed: recommendation and notification behavior can be extended without modifying core services.
- Liskov Substitution: repository/service abstractions can be swapped with other implementations.
- Interface Segregation: focused repository interfaces.
- Dependency Inversion: services depend on interfaces instead of concrete classes.

## Logging

- Logging framework: SLF4J API with Logback backend.
- Configuration file: `src/main/resources/logback.xml`.
- Service and notification logs use parameterized SLF4J logging.

## Package Structure

```
src/main/java/com/librarymanagementsystem
|-- LibraryApplication.java
|-- enums
|   |-- BookStatus.java
|   `-- NotificationType.java
|-- exception
|   `-- LibraryException.java
|-- factory
|   `-- NotificationFactory.java
|-- model
|   |-- Book.java
|   |-- Branch.java
|   |-- Loan.java
|   |-- Patron.java
|   `-- Reservation.java
|-- notification
|   |-- ConsoleNotificationChannel.java
|   |-- LoggingNotificationChannel.java
|   `-- NotificationChannel.java
|-- observer
|   |-- BookAvailabilityNotifier.java
|   |-- BookAvailabilityObserver.java
|   `-- BookAvailabilitySubject.java
|-- repository
|   |-- BookRepository.java
|   |-- BranchRepository.java
|   |-- LoanRepository.java
|   |-- PatronRepository.java
|   |-- ReservationRepository.java
|   `-- impl
|       |-- InMemoryBookRepository.java
|       |-- InMemoryBranchRepository.java
|       |-- InMemoryLoanRepository.java
|       |-- InMemoryPatronRepository.java
|       `-- InMemoryReservationRepository.java
|-- service
|   |-- BookService.java
|   |-- BranchService.java
|   |-- LendingService.java
|   |-- PatronService.java
|   |-- RecommendationService.java
|   `-- ReservationService.java
`-- strategy
    |-- AuthorBasedRecommendationStrategy.java
    |-- RecentYearRecommendationStrategy.java
    `-- RecommendationStrategy.java
```

## Class Diagram

```mermaid
classDiagram
    class Book {
      -String title
      -String author
      -String isbn
      -int publicationYear
      -String genre
      -String branchId
      -BookStatus status
    }

    class Patron {
      -String patronId
      -String name
      -String email
      -List~String~ borrowingHistory
      -Set~String~ preferredAuthors
    }

    class Loan {
      -String loanId
      -String isbn
      -String patronId
      -LocalDate checkoutDate
      -LocalDate dueDate
      -LocalDate returnDate
    }

    class Branch {
      -String branchId
      -String name
      -String address
      -Set~String~ bookIsbns
    }

    class Reservation {
      -String isbn
      -String patronId
      -LocalDateTime reservationDate
    }

    class BookService
    class PatronService
    class LendingService
    class BranchService
    class ReservationService
    class RecommendationService

    class BookRepository
    class PatronRepository
    class LoanRepository
    class BranchRepository
    class ReservationRepository

    class RecommendationStrategy
    class AuthorBasedRecommendationStrategy
    class RecentYearRecommendationStrategy

    class BookAvailabilitySubject
    class BookAvailabilityObserver
    class BookAvailabilityNotifier

    class NotificationChannel
    class NotificationFactory

    BookService --> BookRepository
    PatronService --> PatronRepository
    PatronService --> LoanRepository
    LendingService --> BookRepository
    LendingService --> PatronRepository
    LendingService --> LoanRepository
    LendingService --> ReservationService
    LendingService --> BookAvailabilitySubject
    BranchService --> BranchRepository
    BranchService --> BookRepository
    ReservationService --> ReservationRepository
    ReservationService --> BookRepository
    ReservationService --> PatronRepository
    ReservationService ..|> BookAvailabilityObserver
    BookAvailabilityNotifier ..|> BookAvailabilitySubject
    BookAvailabilityNotifier --> BookAvailabilityObserver
    RecommendationService --> RecommendationStrategy
    AuthorBasedRecommendationStrategy ..|> RecommendationStrategy
    RecentYearRecommendationStrategy ..|> RecommendationStrategy
    NotificationFactory --> NotificationChannel

    Loan --> Book : references ISBN
    Loan --> Patron : references patronId
    Reservation --> Book : references ISBN
    Reservation --> Patron : references patronId
    Book --> Branch : assigned to
```