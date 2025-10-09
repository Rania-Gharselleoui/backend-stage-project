package com.example.springmicrotwo.DTO;

import com.example.springmicrotwo.entities.TypeOccupation;

import java.time.LocalDateTime;
import java.util.List;


public record OccupationCreateRequest(
        Long salleId,
        List<Long> teacherIds,
        List<Long> studentIds,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        TypeOccupation typeOccupation,
        String name,
        String description
) {}
