package com.librarymanagementsystem.model;

import java.util.HashSet;
import java.util.Set;

public class Branch {
    private final String branchId;
    private String name;
    private String address;
    private final Set<String> bookIsbns;

    public Branch(String branchId, String name, String address) {
        this.branchId = branchId;
        this.name = name;
        this.address = address;
        this.bookIsbns = new HashSet<>();
    }

    public String getBranchId() {
        return branchId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Set<String> getBookIsbns() {
        return Set.copyOf(bookIsbns);
    }

    public void addBook(String isbn) {
        bookIsbns.add(isbn);
    }

    public void removeBook(String isbn) {
        bookIsbns.remove(isbn);
    }

    @Override
    public String toString() {
        return "Branch{" +
                "branchId='" + branchId + '\'' +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", bookIsbns=" + bookIsbns +
                '}';
    }
}
