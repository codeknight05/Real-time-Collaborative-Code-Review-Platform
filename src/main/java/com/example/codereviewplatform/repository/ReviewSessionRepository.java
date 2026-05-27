package com.example.codereviewplatform.repository;

import com.example.codereviewplatform.model.entity.ReviewSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewSessionRepository extends JpaRepository<ReviewSessionEntity, String> {
}
