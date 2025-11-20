package com.example.penmatch.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "student", schema = "api_pen_match_v2")
public class Student {

    @Id
    @Column(name = "student_id", columnDefinition = "uuid")
    private UUID studentId;

    @Column(name = "pen", length = 9, nullable = false)
    private String pen;

    @Column(name = "legal_first_name")
    private String legalFirstName;

    @Column(name = "legal_middle_names")
    private String legalMiddleNames;

    @Column(name = "legal_last_name", nullable = false)
    private String legalLastName;

    @Column(name = "dob", nullable = false)
    private LocalDate dob;

    @Column(name = "sex_code")
    private String sexCode;

    @Column(name = "usual_first_name")
    private String usualFirstName;

    @Column(name = "usual_middle_names")
    private String usualMiddleNames;

    @Column(name = "usual_last_name")
    private String usualLastName;

    @Column(name = "email")
    private String email;

    @Column(name = "deceased_date")
    private LocalDate deceasedDate;

    @Column(name = "postal_code")
    private String postalCode;

    @Column(name = "local_id")
    private String localId;

    @Column(name = "grade_code")
    private String gradeCode;

    @Column(name = "mincode")
    private String mincode;

    @Column(name = "memo")
    private String memo;

    @Column(name = "grade_year")
    private String gradeYear;

    @Column(name = "demog_code", nullable = false)
    private String demogCode;

    @Column(name = "status_code", nullable = false)
    private String statusCode;

    @Column(name = "true_student_id")
    private UUID trueStudentId;

    @Column(name = "document_type_code")
    private String documentTypeCode;

    @Column(name = "date_of_confirmation")
    private OffsetDateTime dateOfConfirmation;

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
