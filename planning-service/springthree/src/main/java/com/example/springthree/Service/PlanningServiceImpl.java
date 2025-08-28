package com.example.springthree.Service;

import com.example.springthree.DTO.OccupationDTO;
import com.example.springthree.DTO.PlanningResponseDTO;
import com.example.springthree.OccupationClient;
import com.example.springthree.Repository.PlanningRepository;
import com.example.springthree.entities.Planning;
import com.example.springthree.entities.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanningServiceImpl {

    @Autowired
    private PlanningRepository planningRepository;

    @Autowired
    private OccupationClient occupationClient;

    public PlanningResponseDTO createPlanning(LocalDate dateDebut, LocalDate dateFin) {
        // 1. Créer le planning vide
        Planning planning = new Planning();
        planning.setDateDebut(dateDebut);
        planning.setDateFin(dateFin);
        planning.setStatusPlaning(Status.ENCOURS);

        // 2. Récupérer les occupations depuis le microservice Occupation
        // Utilisation directe de LocalDateTime au lieu de String
        List<OccupationDTO> occupations = occupationClient.getOccupationsByDateRange(
                dateDebut.atStartOfDay(),            // dateDebut à 00:00
                dateFin.atTime(23, 59, 59)           // dateFin à 23:59:59
        );

        // 3. Vérifier conflits (exemple : salle occupée)
        for (int i = 0; i < occupations.size(); i++) {
            for (int j = i + 1; j < occupations.size(); j++) {
                if (occupations.get(i).salleId().equals(occupations.get(j).salleId())
                        && occupations.get(i).dateDebut().isBefore(occupations.get(j).dateFin())
                        && occupations.get(j).dateDebut().isBefore(occupations.get(i).dateFin())) {
                    throw new RuntimeException("Conflit : salle déjà occupée !");
                }
            }
        }
        // 🔹 Sauvegarder les IDs des occupations
        planning.setOccupationIds(
                occupations.stream().map(OccupationDTO::id).toList()
        );

        // 4. Sauvegarder le planning
        Planning saved = planningRepository.save(planning);

        // 5. Mapper vers DTO de réponse
        PlanningResponseDTO response = new PlanningResponseDTO();
        response.setId(saved.getId());
        response.setDateDebut(saved.getDateDebut());
        response.setDateFin(saved.getDateFin());
        response.setStatusPlanning(saved.getStatusPlaning());
        response.setOccupations(occupations);
        response.setOccupationIds(saved.getOccupationIds());



        return response;
    }
}


