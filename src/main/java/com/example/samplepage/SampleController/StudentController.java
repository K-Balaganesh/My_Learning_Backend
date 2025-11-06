package com.example.samplepage.SampleController;

import com.example.samplepage.dto.QueryRequestDTO;
import com.example.samplepage.model.Assignment;
import com.example.samplepage.model.Query;
import com.example.samplepage.model.UserLogin;
import com.example.samplepage.service.AssignmentService;
import com.example.samplepage.service.FileStorageService;
import com.example.samplepage.service.QueryService;
import com.example.samplepage.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private QueryService queryService;

    @Autowired
    private UserService userService;

    @Autowired
    private FileStorageService fileStorageService;

    // Get all assignments
    @GetMapping("/assignments")
    public List<Assignment> getAssignments() {
        return assignmentService.findAll();
    }

    // Get queries for student
    @GetMapping("/queries")
    public List<Query> getQueries(@RequestParam Long studentId) {
        return queryService.findByStudent(studentId);
    }

    // Submit a query
    @PostMapping("/query")
    public ResponseEntity<?> submitQuery(@RequestBody QueryRequestDTO dto) {
        if (dto.getStudentId() == null || dto.getQuestion() == null || dto.getQuestion().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Missing required fields: studentId and question are required.");
        }

        Optional<UserLogin> studentOpt = userService.getById(dto.getStudentId());
        if (studentOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Student not found.");
        }

        Query query = new Query();
        query.setStudent(studentOpt.get());
        query.setQuestion(dto.getQuestion().trim());
        query.setAskedDate(LocalDateTime.now());

        Query savedQuery = queryService.save(query);
        return ResponseEntity.ok(savedQuery);
    }

    // Download assignment
    @GetMapping("/assignments/download/{filename}")
    public ResponseEntity<Resource> downloadAssignment(@PathVariable String filename) {
        Resource file = fileStorageService.loadFileAsResource(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }
}
