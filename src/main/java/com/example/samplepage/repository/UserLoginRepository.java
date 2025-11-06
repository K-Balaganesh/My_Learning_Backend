package com.example.samplepage.repository;

import com.example.samplepage.model.UserLogin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserLoginRepository extends JpaRepository<UserLogin, Long> {
    boolean existsByUsername(String username);
    Optional<UserLogin> findByUsername(String username);
    Optional<UserLogin> findByUsernameAndPassword(String username, String password);
}
