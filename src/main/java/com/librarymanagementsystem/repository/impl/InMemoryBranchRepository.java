package com.librarymanagementsystem.repository.impl;

import com.librarymanagementsystem.model.Branch;
import com.librarymanagementsystem.repository.BranchRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryBranchRepository implements BranchRepository {

    private final Map<String, Branch> branches = new ConcurrentHashMap<>();

    @Override
    public void save(Branch branch) {
        branches.put(branch.getBranchId(), branch);
    }

    @Override
    public Optional<Branch> findById(String branchId) {
        return Optional.ofNullable(branches.get(branchId));
    }

    @Override
    public List<Branch> findAll() {
        return new ArrayList<>(branches.values());
    }
}
