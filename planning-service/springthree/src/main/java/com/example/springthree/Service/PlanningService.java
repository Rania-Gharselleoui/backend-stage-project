package com.example.springthree.Service;

import com.example.springthree.DTO.PlanningResponseDTO;

import java.time.LocalDate;

public interface PlanningService {
    PlanningResponseDTO createPlanning(LocalDate dateDebut, LocalDate dateFin);

}
