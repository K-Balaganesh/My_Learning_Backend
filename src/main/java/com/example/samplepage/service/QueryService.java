package com.example.samplepage.service;

import com.example.samplepage.model.Query;
import com.example.samplepage.repository.QueryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QueryService {

    @Autowired
    private QueryRepository repo;

    // Save or update query
    public Query save(Query q) {
        return repo.save(q);
    }

    // Find queries by student ID
    public List<Query> findByStudent(Long studentId) {
        return repo.findByStudent_Id(studentId); // Make sure this method exists in QueryRepository
    }

    // Get all queries
    public List<Query> findAll() {
        return repo.findAll();
    }

    // Get query by ID
    public Optional<Query> findById(Long id) {
        return repo.findById(id);
    }
}
