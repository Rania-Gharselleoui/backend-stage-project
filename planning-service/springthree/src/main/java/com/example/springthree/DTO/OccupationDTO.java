package com.example.springthree.DTO;

import lombok.Data;

import java.time.LocalDateTime;


public record OccupationDTO(
        Long id,
        String name,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        String typeOccupation,
        Long teacherId,
        String teacherEmail,
        Long studentId,
        String studentEmail,
        Long salleId
) {}