package com.example.backendspring.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

// Pour l'enseignant : id, email, classe et disponibilite
public record TeacherDTO(
        Long id,
        String email,
        String classe,
        List<String> disponibilite
) {}