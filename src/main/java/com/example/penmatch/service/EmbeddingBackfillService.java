package com.example.penmatch.service;

import com.example.penmatch.model.Student;
import com.example.penmatch.model.StudentEmbedding;
import com.example.penmatch.repository.StudentEmbeddingRepository;
import com.example.penmatch.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class EmbeddingBackfillService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingBackfillService.class);

    private final StudentRepository studentRepository;
    private final StudentEmbeddingRepository embeddingRepository;
    private final StudentTextFormatter formatter;
    private final EmbeddingClient embeddingClient;

    private final int pageSize;
    private final int batchSize;
    private final int logEvery;
    private final String auditUser;

    public EmbeddingBackfillService(StudentRepository repo,
                                    StudentEmbeddingRepository embRepo,
                                    StudentTextFormatter formatter,
                                    EmbeddingClient embeddingClient,
                                    @Value("${backfill.page-size:500}") int pageSize,
                                    @Value("${backfill.batch-size:64}") int batchSize,
                                    @Value("${backfill.log-every:2000}") int logEvery,
                                    @Value("${backfill.audit-user:emb-backfill}") String auditUser) {

        this.studentRepository = repo;
        this.embeddingRepository = embRepo;
        this.formatter = formatter;
        this.embeddingClient = embeddingClient;
        this.pageSize = pageSize;
        this.batchSize = batchSize;
        this.logEvery = logEvery;
        this.auditUser = auditUser;
    }

    public void backfillAllStudents() {

        int page = 0;
        long processed = 0;
        long skipped = 0;

        while (true) {

            Page<Student> studentsPage = studentRepository.findAll(PageRequest.of(page, pageSize));
            if (studentsPage.isEmpty()) {
                break;
            }

            List<Student> toEmbedBatch = new ArrayList<>();
            List<String> textsBatch = new ArrayList<>();

            for (Student s : studentsPage) {

                UUID id = s.getStudentId();

                // Skip if already have embedding
                if (embeddingRepository.existsById(id)) {
                    skipped++;
                    continue;
                }

                String text = formatter.toText(s);
                if (text.isBlank()) {
                    skipped++;
                    continue;
                }

                toEmbedBatch.add(s);
                textsBatch.add(text);

                // When batch is full, send to Azure
                if (toEmbedBatch.size() >= batchSize) {
                    processed += processBatch(toEmbedBatch, textsBatch);
                    toEmbedBatch.clear();
                    textsBatch.clear();

                    if (processed % logEvery == 0) {
                        log.info("Processed {} students so far (skipped: {})", processed, skipped);
                    }
                }
            }

            // process any leftovers at end of page
            if (!toEmbedBatch.isEmpty()) {
                processed += processBatch(toEmbedBatch, textsBatch);
                toEmbedBatch.clear();
                textsBatch.clear();
            }

            page++;
            log.info("Finished page {} (total processed: {}, skipped: {})", page, processed, skipped);
        }

        log.info("Backfill complete. Total processed: {}, skipped: {}", processed, skipped);
    }

    /**
     * Call Azure OpenAI once for this batch, then persist embeddings.
     */
    private long processBatch(List<Student> students, List<String> texts) {
        try {
            List<float[]> vectors = embeddingClient.createEmbeddings(texts);
            if (vectors.size() != students.size()) {
                throw new IllegalStateException("Mismatch between inputs and embeddings: " +
                        students.size() + " students vs " + vectors.size() + " embeddings");
            }

            OffsetDateTime now = OffsetDateTime.now();
            List<StudentEmbedding> entities = new ArrayList<>();

            for (int i = 0; i < students.size(); i++) {
                Student s = students.get(i);
                float[] vector = vectors.get(i);

                StudentEmbedding emb = new StudentEmbedding();
                emb.setStudentId(s.getStudentId());
                emb.setEmbedding(vector);
                emb.setStatusCode("A");
                emb.setCreateUser(auditUser);
                emb.setUpdateUser(auditUser);
                emb.setCreateDate(now);
                emb.setUpdateDate(now);

                entities.add(emb);
            }

            embeddingRepository.saveAll(entities);
            return students.size();

        } catch (Exception ex) {
            log.error("Failed to create embeddings for batch of size {}: {}", students.size(), ex.getMessage(), ex);
            // You could add retry logic or DLQ semantics here
            return 0;
        }
    }
}
