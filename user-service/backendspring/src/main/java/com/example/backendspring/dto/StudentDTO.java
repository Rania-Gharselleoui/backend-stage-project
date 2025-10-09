package com.example.backendspring.dto;

// Pour l'étudiant : id, email et classe uniquement
public record StudentDTO(
        Long id,
        String email,
        String classe
) {}