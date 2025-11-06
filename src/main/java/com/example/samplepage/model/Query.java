package com.example.samplepage.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_query")  // match your DB table name
public class Query {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "queries", "password", "otherSensitiveFields"})
    private UserLogin student;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;

    private LocalDateTime askedDate;

    @Column(columnDefinition = "TEXT")
    private String response;

    private LocalDateTime respondedDate;

    // Constructor
    public Query() {
        this.askedDate = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserLogin getStudent() {
        return student;
    }

    public void setStudent(UserLogin student) {
        this.student = student;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public LocalDateTime getAskedDate() {
        return askedDate;
    }

    public void setAskedDate(LocalDateTime askedDate) {
        this.askedDate = askedDate;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public LocalDateTime getRespondedDate() {
        return respondedDate;
    }

    public void setRespondedDate(LocalDateTime respondedDate) {
        this.respondedDate = respondedDate;
    }
}
