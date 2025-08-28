package com.example.springmicrotwo.DTO;

import com.example.springmicrotwo.entities.TypeOccupation;

import java.time.LocalDateTime;


public record OccupationCreateRequest(
        Long salleId,
        Long teacherId,
        Long studentId,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        TypeOccupation typeOccupation,
        String title,
        String description
) {}
