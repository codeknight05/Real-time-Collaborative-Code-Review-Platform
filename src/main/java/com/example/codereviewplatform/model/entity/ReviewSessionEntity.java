package com.example.codereviewplatform.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "review_sessions")
public class ReviewSessionEntity {

    @Id
    private String id;

    private String title;
    private String repository;
    private String branch;

    @Column(name = "created_at")
    private Instant createdAt;

    /**
     * Participants stored as a comma-separated list for simplicity.
     */
    @Column(length = 2000)
    private String participants;

    public ReviewSessionEntity() {}

    public ReviewSessionEntity(String id, String title, String repository, String branch, Instant createdAt) {
        this.id = id;
        this.title = title;
        this.repository = repository;
        this.branch = branch;
        this.createdAt = createdAt;
        this.participants = "";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getRepository() { return repository; }
    public void setRepository(String repository) { this.repository = repository; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public String getParticipants() { return participants; }
    public void setParticipants(String participants) { this.participants = participants; }
}
