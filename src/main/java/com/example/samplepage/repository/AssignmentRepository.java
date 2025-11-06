package com.example.samplepage.repository;

import com.example.samplepage.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    // no extra methods needed, JpaRepository already provides findById, findAll, save, delete...
}
