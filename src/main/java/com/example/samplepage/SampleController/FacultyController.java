package com.example.samplepage.SampleController;

import com.example.samplepage.model.Assignment;
import com.example.samplepage.model.Query;
import com.example.samplepage.model.UserLogin;
import com.example.samplepage.service.AssignmentService;
import com.example.samplepage.service.FileStorageService;
import com.example.samplepage.service.QueryService;
import com.example.samplepage.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/faculty")
public class FacultyController {

    @Autowired private AssignmentService assignmentService;
    @Autowired private QueryService queryService;
    @Autowired private UserService userService;
    @Autowired private FileStorageService fileStorageService;

    // -------------------- Upload Assignment --------------------
    @PostMapping("/assignments")
    public ResponseEntity<?> uploadAssignment(
            @RequestParam("title") String title,
            @RequestParam("file") MultipartFile file,
            @RequestParam("facultyUsername") String username) {

        try {
            Optional<UserLogin> faculty = userService.getByUsername(username);
            if(faculty.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Collections.singletonMap("message","Faculty not found"));
            }

            String storedFileName = fileStorageService.storeFile(file);

            Assignment assignment = new Assignment();
            assignment.setTitle(title);
            assignment.setFilename(storedFileName);
            assignment.setUploadDate(LocalDateTime.now());
            assignment.setFaculty(faculty.get());

            assignmentService.save(assignment);
            return ResponseEntity.ok(assignment);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    // -------------------- Get All Assignments --------------------
    @GetMapping("/assignments")
    public List<Assignment> allAssignments() {
        return assignmentService.findAll();
    }

    // -------------------- Download Assignment --------------------
    @GetMapping("/assignments/download/{id}")
    public ResponseEntity<Resource> downloadAssignment(@PathVariable Long id) {
        Assignment assignment = assignmentService.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        Resource resource = fileStorageService.loadFileAsResource(assignment.getFilename());
        String filename = resource.getFilename();
        String contentType = "application/octet-stream";
        if(filename.endsWith(".pdf")) contentType = "application/pdf";
        else if(filename.endsWith(".docx")) contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        else if(filename.endsWith(".doc")) contentType = "application/msword";
        else if(filename.endsWith(".jpg") || filename.endsWith(".jpeg")) contentType = "image/jpeg";
        else if(filename.endsWith(".png")) contentType = "image/png";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    // -------------------- Get Queries --------------------
    @GetMapping("/queries")
    public List<Query> getAllQueries() {
        return queryService.findAll();
    }

    // -------------------- Respond to Query --------------------
    @PostMapping("/queries/{id}/response")
    public ResponseEntity<?> respondToQuery(@PathVariable Long id, @RequestBody Map<String,String> payload) {
        Optional<Query> queryOptional = queryService.findById(id);
        if(queryOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap("message","Query not found"));
        }
        Query query = queryOptional.get();
        query.setResponse(payload.get("response"));
        query.setRespondedDate(LocalDateTime.now());
        Query saved = queryService.save(query);
        return ResponseEntity.ok(saved);
    }
}
