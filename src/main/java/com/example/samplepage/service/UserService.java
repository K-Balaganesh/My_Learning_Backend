package com.example.samplepage.service;

import com.example.samplepage.model.UserLogin;
import com.example.samplepage.repository.UserLoginRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserLoginRepository userLoginRepository;

    public boolean exists(String username) {
        return userLoginRepository.existsByUsername(username);
    }

    public void save(UserLogin user) {
        userLoginRepository.save(user);
    }

    public UserLogin findByUsernameAndPassword(String username, String password) {
        return userLoginRepository.findByUsernameAndPassword(username, password).orElse(null);
    }

    public Optional<UserLogin> getById(Long id) {
        return userLoginRepository.findById(id);
    }
    
    public Optional<UserLogin> getByUsername(String username) {
        return userLoginRepository.findByUsername(username);
    }
}
