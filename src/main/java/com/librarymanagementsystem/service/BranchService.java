package com.librarymanagementsystem.service;

import com.librarymanagementsystem.enums.BookStatus;
import com.librarymanagementsystem.exception.LibraryException;
import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Branch;
import com.librarymanagementsystem.repository.BookRepository;
import com.librarymanagementsystem.repository.BranchRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BranchService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BranchService.class);
    private final BranchRepository branchRepository;
    private final BookRepository bookRepository;

    public BranchService(BranchRepository branchRepository, BookRepository bookRepository) {
        this.branchRepository = branchRepository;
        this.bookRepository = bookRepository;
    }

    public void addBranch(Branch branch) {
        if (branchRepository.findById(branch.getBranchId()).isPresent()) {
            throw new LibraryException("Branch already exists: " + branch.getBranchId());
        }
        branchRepository.save(branch);
        LOGGER.info("Branch added: {}", branch.getBranchId());
    }

    public void addBookToBranch(String isbn, String branchId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new LibraryException("Book not found: " + isbn));
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new LibraryException("Branch not found: " + branchId));

        book.setBranchId(branchId);
        branch.addBook(isbn);
        bookRepository.save(book);
        branchRepository.save(branch);
        LOGGER.info("Book {} assigned to branch {}", isbn, branchId);
    }

    public void transferBook(String isbn, String fromBranchId, String toBranchId) {
        if (fromBranchId.equalsIgnoreCase(toBranchId)) {
            throw new LibraryException("Source and destination branches must be different.");
        }
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new LibraryException("Book not found: " + isbn));
        Branch fromBranch = branchRepository.findById(fromBranchId)
                .orElseThrow(() -> new LibraryException("Source branch not found: " + fromBranchId));
        Branch toBranch = branchRepository.findById(toBranchId)
                .orElseThrow(() -> new LibraryException("Destination branch not found: " + toBranchId));

        if (!fromBranch.getBookIsbns().contains(isbn)) {
            throw new LibraryException("Book is not present in source branch: " + isbn);
        }
        if (book.getStatus() == BookStatus.CHECKED_OUT) {
            throw new LibraryException("Cannot transfer a checked-out book: " + isbn);
        }

        book.setStatus(BookStatus.IN_TRANSIT);
        fromBranch.removeBook(isbn);
        toBranch.addBook(isbn);
        book.setBranchId(toBranchId);
        book.setStatus(BookStatus.AVAILABLE);

        bookRepository.save(book);
        branchRepository.save(fromBranch);
        branchRepository.save(toBranch);
        LOGGER.info("Transferred book {} from {} to {}", isbn, fromBranchId, toBranchId);
    }
}
