package com.example.samplepage.SampleController;

import com.example.samplepage.dto.AuthResponse;
import com.example.samplepage.model.UserLogin;
import com.example.samplepage.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<Map<String, String>> signup(@RequestBody UserLogin user) {
        if (user.getUsername() == null || user.getPassword() == null || user.getRole() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "All fields are required"));
        }

        if (userService.exists(user.getUsername())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username already taken"));
        }

        userService.save(user);
        return ResponseEntity.ok(Map.of("message", "Signup successful"));
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> signin(@RequestBody UserLogin user) {
        UserLogin matched = userService.findByUsernameAndPassword(user.getUsername(), user.getPassword());
        if (matched == null) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }

        return ResponseEntity.ok(new AuthResponse(matched.getId(), matched.getUsername(), matched.getRole()));
    }
}
