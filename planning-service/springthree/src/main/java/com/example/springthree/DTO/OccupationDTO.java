package com.example.springthree.DTO;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;


public record OccupationDTO(
        Long id,
        String name,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        String typeOccupation,
        List<Long> teacherIds,
        List<String> teacherEmails,
        List<Long> studentIds,
        List<String> studentEmails,
        SalleMinimalDTO salle   // ⚡ remplacer salleId par la salle complète
) {}

