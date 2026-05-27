package com.example.codereviewplatform.websocket;

import com.example.codereviewplatform.model.CreateCommentRequest;
import com.example.codereviewplatform.model.ReviewCommentView;
import com.example.codereviewplatform.model.ReviewSessionView;
import com.example.codereviewplatform.model.WebSocketClientMessage;
import com.example.codereviewplatform.model.WebSocketServerMessage;
import com.example.codereviewplatform.service.ReviewSessionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CodeReviewWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final ReviewSessionService reviewSessionService;
    private final Map<String, Set<WebSocketSession>> sessionsByReview = new ConcurrentHashMap<>();
    private final Map<String, String> reviewByConnection = new ConcurrentHashMap<>();
    private final Map<String, String> userByConnection = new ConcurrentHashMap<>();

    public CodeReviewWebSocketHandler(ObjectMapper objectMapper, ReviewSessionService reviewSessionService) {
        this.objectMapper = objectMapper;
        this.reviewSessionService = reviewSessionService;
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String connectionId = session.getId();
        String reviewId = reviewByConnection.remove(connectionId);
        String userName = userByConnection.remove(connectionId);
        if (reviewId != null && userName != null) {
            reviewSessionService.leaveSession(reviewId, userName);
            broadcast(reviewId, new WebSocketServerMessage("session", "participant-left", reviewSessionService.getSession(reviewId), null));
        }
        if (reviewId != null) {
            removeClient(reviewId, session);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        WebSocketClientMessage clientMessage = objectMapper.readValue(message.getPayload(), WebSocketClientMessage.class);
        String reviewId = clientMessage.sessionId();
        if (reviewId == null || reviewId.isBlank()) {
            send(session, new WebSocketServerMessage("error", "sessionId is required", null, null));
            return;
        }

        switch (clientMessage.type()) {
            case "join" -> handleJoin(session, clientMessage);
            case "comment" -> handleComment(session, clientMessage);
            case "leave" -> handleLeave(session, clientMessage);
            default -> send(session, new WebSocketServerMessage("error", "Unsupported message type", null, null));
        }
    }

    private void handleJoin(WebSocketSession connection, WebSocketClientMessage message) throws IOException {
        ReviewSessionView view = reviewSessionService.joinSession(message.sessionId(), message.userName());
        bindConnection(connection, message.sessionId(), message.userName());
        sessionsByReview.computeIfAbsent(message.sessionId(), ignored -> ConcurrentHashMap.newKeySet()).add(connection);
        broadcast(message.sessionId(), new WebSocketServerMessage("session", message.userName() + " joined", view, null));
    }

    private void handleComment(WebSocketSession connection, WebSocketClientMessage message) throws IOException {
        ReviewCommentView comment = reviewSessionService.addComment(
                message.sessionId(),
                new CreateCommentRequest(
                        message.userName(),
                        message.filePath(),
                        message.lineNumber() == null ? 1 : message.lineNumber(),
                        message.body()
                )
        );
        ReviewSessionView view = reviewSessionService.getSession(message.sessionId());
        bindConnection(connection, message.sessionId(), message.userName());
        sessionsByReview.computeIfAbsent(message.sessionId(), ignored -> ConcurrentHashMap.newKeySet()).add(connection);
        broadcast(message.sessionId(), new WebSocketServerMessage("comment", "new-comment", view, comment));
    }

    private void handleLeave(WebSocketSession connection, WebSocketClientMessage message) throws IOException {
        ReviewSessionView view = reviewSessionService.leaveSession(message.sessionId(), message.userName());
        reviewByConnection.remove(connection.getId());
        userByConnection.remove(connection.getId());
        removeClient(message.sessionId(), connection);
        broadcast(message.sessionId(), new WebSocketServerMessage("session", message.userName() + " left", view, null));
    }

    private void bindConnection(WebSocketSession connection, String reviewId, String userName) {
        reviewByConnection.put(connection.getId(), reviewId);
        userByConnection.put(connection.getId(), userName);
    }

    private void removeClient(String reviewId, WebSocketSession connection) {
        sessionsByReview.computeIfPresent(reviewId, (ignored, clients) -> {
            clients.remove(connection);
            return clients.isEmpty() ? null : clients;
        });
    }

    private void broadcast(String reviewId, WebSocketServerMessage payload) throws IOException {
        for (WebSocketSession client : sessionsByReview.getOrDefault(reviewId, Set.of())) {
            if (client.isOpen()) {
                send(client, payload);
            }
        }
    }

    private void send(WebSocketSession session, WebSocketServerMessage payload) throws IOException {
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(payload)));
    }
}
