package com.example.penmatch.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "student_embeddings", schema = "api_pen_match_v2")
public class StudentEmbedding {

    @Id
    @Column(name = "student_id", columnDefinition = "uuid")
    private UUID studentId; // PRIMARY KEY

    @Column(name = "embedding", columnDefinition = "vector(1536)", nullable = false)
    private float[] embedding;

    @Column(name = "status_code", nullable = false)
    private String statusCode;

    // audit fields
    @Column(name = "create_user", nullable = false)
    private String createUser;

    @Column(name = "create_date", nullable = false)
    private OffsetDateTime createDate;

    @Column(name = "update_user", nullable = false)
    private String updateUser;

    @Column(name = "update_date", nullable = false)
    private OffsetDateTime updateDate;

    // getters & setters
}
