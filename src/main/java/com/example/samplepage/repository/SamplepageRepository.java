package com.example.samplepage.repository;

import com.example.samplepage.model.Samplepage;
import com.example.samplepage.model.UserLogin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SamplepageRepository extends JpaRepository<Samplepage, Long> {
    Optional<Samplepage> findByEmail(String email);
    Optional<Samplepage> findByUser(UserLogin user); //  For username-based lookup
}
