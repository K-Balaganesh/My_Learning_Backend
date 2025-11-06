package com.example.samplepage.SampleController;

import com.example.samplepage.model.Samplepage;
import com.example.samplepage.model.UserLogin;
import com.example.samplepage.service.FileStorageService;
import com.example.samplepage.service.SampleService;
import com.example.samplepage.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/samplepage")
public class SampleController {

    @Autowired
    private SampleService sampleService;

    @Autowired
    private UserService userService;

    @Autowired
    private FileStorageService fileStorageService;

    // -------------------- Get All Students --------------------
    @GetMapping
    public ResponseEntity<List<Samplepage>> getAll() {
        return ResponseEntity.ok(sampleService.getAllSamples());
    }

    // -------------------- Check if Student Already Registered --------------------
    @GetMapping("/by-username")
    public ResponseEntity<Samplepage> getByUsername(@RequestParam String username) {
        Optional<UserLogin> userOpt = userService.getByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Optional<Samplepage> studentOpt = sampleService.getByUser(userOpt.get());
        return studentOpt.map(ResponseEntity::ok)
                         .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // -------------------- Register Student (with optional file) --------------------
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createStudent(
            @RequestParam("name") String name,
            @RequestParam("age") int age,
            @RequestParam("gender") String gender,
            @RequestParam("no") String no,
            @RequestParam("username") String username,
            @RequestParam("email") String email,
            @RequestParam("course") String course,
            @RequestParam("paymentmethod") String paymentmethod,
            @RequestParam("session") String session,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) {
        try {
            Optional<UserLogin> userOptional = userService.getByUsername(username);
            if (userOptional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Collections.singletonMap("message", "User not found"));
            }

            UserLogin user = userOptional.get();

            if (sampleService.getByUser(user).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Collections.singletonMap("message", "Already registered."));
            }

            Samplepage sample = new Samplepage();
            sample.setName(name);
            sample.setAge(age);
            sample.setGender(gender);
            sample.setNo(no);
            sample.setEmail(email);
            sample.setCourse(course);
            sample.setPaymentmethod(paymentmethod);
            sample.setSession(session);
            sample.setUser(user);

            if (file != null && !file.isEmpty()) {
                String storedFile = fileStorageService.storeFile(file);
                sample.setFilename(storedFile);
            }

            return ResponseEntity.ok(sampleService.save(sample));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("message", "Registration failed: " + e.getMessage()));
        }
    }

    // -------------------- Update Student (Faculty Only) --------------------
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(
            @PathVariable Long id,
            @RequestBody Map<String, String> updates
    ) {
        Optional<Samplepage> optional = sampleService.getById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap("message", "Student not found"));
        }

        Samplepage existing = optional.get();

        updates.forEach((key, value) -> {
            switch (key) {
                case "name":
                    existing.setName(value);
                    break;
                case "email":
                    existing.setEmail(value);
                    break;
                case "course":
                    existing.setCourse(value);
                    break;
                case "session":
                    existing.setSession(value);
                    break;
            }
        });

        sampleService.save(existing);
        return ResponseEntity.ok(existing);
    }

    // -------------------- Delete Student --------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        Optional<Samplepage> existing = sampleService.getById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap("message", "Student not found"));
        }

        sampleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // -------------------- Download Student Document --------------------
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {
        Samplepage sample = sampleService.getById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (sample.getFilename() == null) {
            throw new RuntimeException("No document uploaded");
        }

        Resource resource = fileStorageService.loadFileAsResource(sample.getFilename());

        String filename = resource.getFilename();
        String contentType = "application/octet-stream";

        if (filename != null) {
            filename = filename.replaceAll("\\s+", "_");
            if (filename.endsWith(".pdf")) contentType = "application/pdf";
            else if (filename.endsWith(".docx"))
                contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            else if (filename.endsWith(".doc"))
                contentType = "application/msword";
            else if (filename.endsWith(".xlsx"))
                contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            else if (filename.endsWith(".xls"))
                contentType = "application/vnd.ms-excel";
            else if (filename.endsWith(".jpg") || filename.endsWith(".jpeg"))
                contentType = "image/jpeg";
            else if (filename.endsWith(".png"))
                contentType = "image/png";
            else if (filename.endsWith(".txt"))
                contentType = "text/plain";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }
}
