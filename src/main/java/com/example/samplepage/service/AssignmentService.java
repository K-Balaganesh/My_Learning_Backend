package com.example.samplepage.service;

import com.example.samplepage.model.Assignment;
import com.example.samplepage.repository.AssignmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AssignmentService {

    @Autowired
    private AssignmentRepository repo;

    // Save or update assignment
    public Assignment save(Assignment assignment) {
        return repo.save(assignment);
    }

    // Get all assignments
    public List<Assignment> findAll() {
        return repo.findAll();
    }

    // ✅ Fix: Add findById
    public Optional<Assignment> findById(Long id) {
        return repo.findById(id);
    }

    // (Optional) Delete by ID
    public void deleteById(Long id) {
        repo.deleteById(id);
    }
}
