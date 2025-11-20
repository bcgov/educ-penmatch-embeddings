package com.example.penmatch.repository;

import com.example.penmatch.model.Student;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.UUID;

public interface StudentRepository extends PagingAndSortingRepository<Student, UUID> {}

