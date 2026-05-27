package com.example.codereviewplatform.service;

import com.example.codereviewplatform.exception.ReviewNotFoundException;
import com.example.codereviewplatform.model.CreateCommentRequest;
import com.example.codereviewplatform.model.CreateReviewSessionRequest;
import com.example.codereviewplatform.model.ReviewCommentView;
import com.example.codereviewplatform.model.ReviewSessionView;
import com.example.codereviewplatform.model.entity.ReviewCommentEntity;
import com.example.codereviewplatform.model.entity.ReviewSessionEntity;
import com.example.codereviewplatform.repository.ReviewCommentRepository;
import com.example.codereviewplatform.repository.ReviewSessionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ReviewSessionService {

    private final ReviewSessionRepository sessionRepository;
    private final ReviewCommentRepository commentRepository;

    public ReviewSessionService(ReviewSessionRepository sessionRepository, ReviewCommentRepository commentRepository) {
        this.sessionRepository = sessionRepository;
        this.commentRepository = commentRepository;
    }

    public List<ReviewSessionView> listSessions() {
        return sessionRepository.findAll().stream()
                .sorted(Comparator.comparing(ReviewSessionEntity::getCreatedAt).reversed())
                .map(this::toView)
                .toList();
    }

    public ReviewSessionView getSession(String sessionId) {
        return sessionRepository.findById(sessionId).map(this::toView).orElseThrow(() -> new ReviewNotFoundException(sessionId));
    }

    public ReviewSessionView createSession(CreateReviewSessionRequest request) {
        String sessionId = UUID.randomUUID().toString();
        ReviewSessionEntity entity = new ReviewSessionEntity(
                sessionId,
                request.title(),
                request.repository(),
                request.branch(),
                Instant.now()
        );
        // add creator as participant
        entity.setParticipants(request.creator());
        sessionRepository.save(entity);
        return toView(entity);
    }

    public ReviewSessionView joinSession(String sessionId, String userName) {
        ReviewSessionEntity entity = sessionRepository.findById(sessionId).orElseThrow(() -> new ReviewNotFoundException(sessionId));
        addParticipant(entity, userName);
        sessionRepository.save(entity);
        return toView(entity);
    }

    public ReviewSessionView leaveSession(String sessionId, String userName) {
        ReviewSessionEntity entity = sessionRepository.findById(sessionId).orElseThrow(() -> new ReviewNotFoundException(sessionId));
        removeParticipant(entity, userName);
        sessionRepository.save(entity);
        return toView(entity);
    }

    public ReviewCommentView addComment(String sessionId, CreateCommentRequest request) {
        ReviewSessionEntity session = sessionRepository.findById(sessionId).orElseThrow(() -> new ReviewNotFoundException(sessionId));
        addParticipant(session, request.userName());
        sessionRepository.save(session);

        ReviewCommentEntity comment = new ReviewCommentEntity(
                UUID.randomUUID().toString(),
                sessionId,
                request.userName(),
                request.filePath(),
                request.lineNumber(),
                request.body(),
                Instant.now()
        );
        commentRepository.save(comment);
        return new ReviewCommentView(comment.getId(), comment.getSessionId(), comment.getUserName(), comment.getFilePath(), comment.getLineNumber(), comment.getBody(), comment.getCreatedAt());
    }

    private void addParticipant(ReviewSessionEntity entity, String userName) {
        if (userName == null || userName.isBlank()) return;
        String existing = entity.getParticipants();
        List<String> parts = existing == null || existing.isBlank() ? List.of() : List.of(existing.split(","));
        if (parts.stream().noneMatch(p -> p.equals(userName))) {
            String joined = String.join(",", concat(parts, userName));
            entity.setParticipants(joined);
        }
    }

    private void removeParticipant(ReviewSessionEntity entity, String userName) {
        if (userName == null || userName.isBlank()) return;
        String existing = entity.getParticipants();
        if (existing == null || existing.isBlank()) return;
        List<String> parts = List.of(existing.split(","));
        List<String> filtered = parts.stream().filter(p -> !p.equals(userName)).collect(Collectors.toList());
        entity.setParticipants(String.join(",", filtered));
    }

    private String[] concat(List<String> parts, String add) {
        String[] arr = new String[parts.size() + 1];
        for (int i = 0; i < parts.size(); i++) arr[i] = parts.get(i);
        arr[parts.size()] = add;
        return arr;
    }

    private ReviewSessionView toView(ReviewSessionEntity entity) {
        List<String> participants = entity.getParticipants() == null || entity.getParticipants().isBlank()
                ? List.of()
                : List.of(entity.getParticipants().split(","));
        List<ReviewCommentView> comments = commentRepository.findBySessionIdOrderByCreatedAtAsc(entity.getId()).stream()
                .map(c -> new ReviewCommentView(c.getId(), c.getSessionId(), c.getUserName(), c.getFilePath(), c.getLineNumber(), c.getBody(), c.getCreatedAt()))
                .toList();
        return new ReviewSessionView(entity.getId(), entity.getTitle(), entity.getRepository(), entity.getBranch(), entity.getCreatedAt(), participants, comments);
    }
}
