package com.example.springmicrotwo.DTO;

import com.example.springmicrotwo.entities.TypeOccupation;

import java.time.LocalDateTime;
import java.util.List;


public record OccupationResponse(
        Long id,
        String name,
        SalleMinimalDTO salle,
        List<StudentDTO> students,
        List<TeacherDTO> teachers,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        TypeOccupation typeOccupation

) {}


