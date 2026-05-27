package com.example.codereviewplatform.repository;

import com.example.codereviewplatform.model.entity.ReviewCommentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewCommentRepository extends JpaRepository<ReviewCommentEntity, String> {
    List<ReviewCommentEntity> findBySessionIdOrderByCreatedAtAsc(String sessionId);
}
