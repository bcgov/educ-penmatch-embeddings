package com.example.penmatch;

import com.example.penmatch.service.EmbeddingBackfillService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PenmatchApplication implements CommandLineRunner {

    private final EmbeddingBackfillService backfillService;

    public PenmatchApplication(EmbeddingBackfillService backfillService) {
        this.backfillService = backfillService;
    }

    public static void main(String[] args) {
        SpringApplication.run(PenmatchApplication.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("==== STARTING STUDENT EMBEDDINGS BACKFILL JOB ====");
        backfillService.backfillAllStudents();
        System.out.println("==== EMBEDDINGS BACKFILL JOB COMPLETED ====");
        // Optional: exit app when done
        // System.exit(0);
    }
}
