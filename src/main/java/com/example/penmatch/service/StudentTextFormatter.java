package com.example.penmatch.service;

import com.example.penmatch.model.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentTextFormatter {

    public String toText(Student s) {

        StringBuilder sb = new StringBuilder();

        sb.append("PEN ").append(s.getPen()).append(". ");

        if (s.getLegalFirstName() != null) sb.append(s.getLegalFirstName()).append(" ");
        if (s.getLegalMiddleNames() != null) sb.append(s.getLegalMiddleNames()).append(" ");
        if (s.getLegalLastName() != null) sb.append(s.getLegalLastName()).append(". ");

        sb.append("Born ").append(s.getDob()).append(". ");

        if (s.getLocalId() != null) sb.append("Local ID ").append(s.getLocalId()).append(". ");

        if (s.getPostalCode() != null) sb.append("Postal code ").append(s.getPostalCode()).append(". ");

        if (s.getMincode() != null) sb.append("Mincode ").append(s.getMincode()).append(". ");

        return sb.toString().trim();
    }
}
