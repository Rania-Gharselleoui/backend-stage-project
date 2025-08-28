package com.example.springmicrotwo.DTO;

import com.example.springmicrotwo.entities.TypeOccupation;

import java.time.LocalDateTime;



public record OccupationResponse(
        Long id,
        String name,
        SalleMinimalDTO salle,
        StudentDTO student,
        TeacherDTO teacher,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        TypeOccupation typeOccupation

) {}


