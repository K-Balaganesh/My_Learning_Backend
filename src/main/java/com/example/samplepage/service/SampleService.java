package com.example.samplepage.service;

import com.example.samplepage.model.Samplepage;
import com.example.samplepage.model.UserLogin;
import com.example.samplepage.repository.SamplepageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SampleService {
    @Autowired
    private SamplepageRepository repo;

    // ✅ Get all students
    public List<Samplepage> getAllSamples() {
        return repo.findAll();
    }

    // ✅ Get by ID
    public Optional<Samplepage> getById(Long id) {
        return repo.findById(id);
    }

    // ✅ Save or update
    public Samplepage save(Samplepage s) {
        return repo.save(s);
    }

    // ✅ Delete by ID
    public void delete(Long id) {
        repo.deleteById(id);
    }

    // ✅ Get by email (optional helper)
    public Optional<Samplepage> getByEmail(String email) {
        return repo.findByEmail(email);
    }

    // ✅ Get by user (to prevent duplicate registration)
    public Optional<Samplepage> getByUser(UserLogin user) {
        return repo.findByUser(user);
    }
}
