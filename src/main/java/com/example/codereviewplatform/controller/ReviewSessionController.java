package com.example.codereviewplatform.controller;

import com.example.codereviewplatform.model.CreateCommentRequest;
import com.example.codereviewplatform.model.CreateReviewSessionRequest;
import com.example.codereviewplatform.model.JoinSessionRequest;
import com.example.codereviewplatform.model.ReviewCommentView;
import com.example.codereviewplatform.model.ReviewSessionView;
import com.example.codereviewplatform.service.ReviewSessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class ReviewSessionController {

    private final ReviewSessionService reviewSessionService;

    public ReviewSessionController(ReviewSessionService reviewSessionService) {
        this.reviewSessionService = reviewSessionService;
    }

    @GetMapping
    public List<ReviewSessionView> listSessions() {
        return reviewSessionService.listSessions();
    }

    @GetMapping("/{sessionId}")
    public ReviewSessionView getSession(@PathVariable String sessionId) {
        return reviewSessionService.getSession(sessionId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewSessionView createSession(@Valid @RequestBody CreateReviewSessionRequest request) {
        return reviewSessionService.createSession(request);
    }

    @PostMapping("/{sessionId}/join")
    public ReviewSessionView joinSession(@PathVariable String sessionId, @Valid @RequestBody JoinSessionRequest request, jakarta.servlet.http.HttpSession httpSession) {
        String userName = request.userName();
        if ((userName == null || userName.isBlank()) && httpSession != null) {
            Object fromSession = httpSession.getAttribute("user");
            if (fromSession instanceof String s) userName = s;
        }
        return reviewSessionService.joinSession(sessionId, userName);
    }

    @PostMapping("/{sessionId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewCommentView addComment(@PathVariable String sessionId, @Valid @RequestBody CreateCommentRequest request) {
        return reviewSessionService.addComment(sessionId, request);
    }
}
