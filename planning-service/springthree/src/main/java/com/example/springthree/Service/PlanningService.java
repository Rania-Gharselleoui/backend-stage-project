package com.example.springthree.Service;

import com.example.springthree.DTO.PlanningAnalysisDTO;
import com.example.springthree.DTO.PlanningResponseDTO;
import com.example.springthree.entities.Status;

import java.time.LocalDate;
import java.util.List;

public interface PlanningService {
    PlanningResponseDTO createPlanning(LocalDate dateDebut, LocalDate dateFin);
    PlanningResponseDTO getPlanningById(Long id);
    List<PlanningResponseDTO> getAllPlannings();
    PlanningResponseDTO updatePlanning(Long id, LocalDate dateDebut, LocalDate dateFin, Status status);
    void deletePlanning(Long id);
    PlanningAnalysisDTO analysePlanningPourGemini(PlanningResponseDTO planningDto);


}
