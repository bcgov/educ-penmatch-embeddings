package com.example.penmatch.repository;

import com.example.penmatch.model.StudentEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StudentEmbeddingRepository extends JpaRepository<StudentEmbedding, UUID> {}
