package com.example.codereviewplatform.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "review_comments")
public class ReviewCommentEntity {

    @Id
    private String id;

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "line_number")
    private int lineNumber;

    @Column(length = 4000)
    private String body;

    @Column(name = "created_at")
    private Instant createdAt;

    public ReviewCommentEntity() {}

    public ReviewCommentEntity(String id, String sessionId, String userName, String filePath, int lineNumber, String body, Instant createdAt) {
        this.id = id;
        this.sessionId = sessionId;
        this.userName = userName;
        this.filePath = filePath;
        this.lineNumber = lineNumber;
        this.body = body;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
