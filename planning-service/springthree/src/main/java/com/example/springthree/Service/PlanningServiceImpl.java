package com.example.springthree.Service;

import com.example.springthree.DTO.OccupationDTO;
import com.example.springthree.DTO.PlanningAnalysisDTO;
import com.example.springthree.DTO.PlanningResponseDTO;
import com.example.springthree.DTO.SalleMinimalDTO;
import com.example.springthree.OccupationClient;
import com.example.springthree.Repository.PlanningRepository;
import com.example.springthree.entities.Planning;
import com.example.springthree.entities.Status;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlanningServiceImpl implements  PlanningService {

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
        List<OccupationDTO> occupations = occupationClient.getOccupationsByDateRange(
                dateDebut.atStartOfDay(),          // dateDebut à 00:00
                dateFin.atTime(23, 59, 59)        // dateFin à 23:59:59
        );

        // 3. Vérifier les conflits (salle déjà occupée)
        for (int i = 0; i < occupations.size(); i++) {
            for (int j = i + 1; j < occupations.size(); j++) {
                OccupationDTO occ1 = occupations.get(i);
                OccupationDTO occ2 = occupations.get(j);

                if (occ1.salle() != null && occ2.salle() != null &&
                        occ1.salle().id().equals(occ2.salle().id()) &&
                        occ1.dateDebut().isBefore(occ2.dateFin()) &&
                        occ2.dateDebut().isBefore(occ1.dateFin())) {

                    throw new RuntimeException("Conflit : salle déjà occupée !");
                }
            }
        }

        // 4. Sauvegarder les IDs des occupations
        planning.setOccupationIds(
                occupations.stream().map(OccupationDTO::id).toList()
        );

        // 5. Sauvegarder le planning
        Planning saved = planningRepository.save(planning);

        // 6. Mapper vers DTO de réponse
        PlanningResponseDTO response = new PlanningResponseDTO();
        response.setId(saved.getId());
        response.setDateDebut(saved.getDateDebut());
        response.setDateFin(saved.getDateFin());
        response.setStatusPlanning(saved.getStatusPlaning());
        response.setOccupations(occupations);   // ⚡ contient maintenant la salle complète avec name et capacity
        response.setOccupationIds(saved.getOccupationIds());

        return response;
    }








    private PlanningResponseDTO mapToDTO(Planning planning) {
        PlanningResponseDTO dto = new PlanningResponseDTO();
        dto.setId(planning.getId());
        dto.setDateDebut(planning.getDateDebut());
        dto.setDateFin(planning.getDateFin());
        dto.setStatusPlanning(planning.getStatusPlaning());
        dto.setOccupationIds(planning.getOccupationIds());

        // Récupérer les occupations via Feign
        List<OccupationDTO> occupations = new ArrayList<>();
        if (!planning.getOccupationIds().isEmpty()) {
            try {
                occupations = occupationClient.getOccupationsByIds(planning.getOccupationIds())
                        .stream()
                        .map(o -> new OccupationDTO(
                                o.id(),
                                o.name(),
                                o.dateDebut(),
                                o.dateFin(),
                                o.typeOccupation(),
                                o.teacherIds(),
                                o.teacherEmails(),
                                o.studentIds(),
                                o.studentEmails(),
                                new SalleMinimalDTO(
                                        o.salle().id(),       // ✅ record accessor
                                        o.salle().name(),
                                        o.salle().capacity()
                                        // ⚡ bien mettre le typeSalle
                                )
                        ))
                        .toList();  // ✅ IMPORTANT
            } catch (FeignException e) {
                System.err.println("Erreur fetch occupations: " + e.getMessage());
            }
        }

        dto.setOccupations(occupations);
        return dto;
    }

    public List<PlanningResponseDTO> getAllPlannings() {
        List<Planning> plannings = planningRepository.findAll();
        return plannings.stream()
                .map(this::mapToDTO)
                .toList();
    }

    public PlanningResponseDTO getPlanningById(Long id) {
        Planning planning = planningRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Planning non trouvé"));
        return mapToDTO(planning);
    }



    // 🔹 Modifier un planning existant avec vérification de conflit de dates
    public PlanningResponseDTO updatePlanning(Long id, LocalDate dateDebut, LocalDate dateFin, Status status) {
        Planning planning = planningRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Planning non trouvé"));

        // 🔹 Vérification de conflit de dates pour toutes les occupations du planning
        List<OccupationDTO> currentOccupations = planning.getOccupationIds().isEmpty() ? new ArrayList<>() :
                occupationClient.getOccupationsByIds(planning.getOccupationIds());

        List<Planning> otherPlannings = planningRepository.findAll().stream()
                .filter(p -> !p.getId().equals(id))
                .toList();

        for (OccupationDTO occ : currentOccupations) {
            for (Planning otherPlanning : otherPlannings) {
                if (otherPlanning.getOccupationIds().isEmpty()) continue;

                List<OccupationDTO> otherOccupations = occupationClient.getOccupationsByIds(otherPlanning.getOccupationIds());

                for (OccupationDTO o : otherOccupations) {
                    if (o.salle() != null && occ.salle() != null &&
                            o.salle().id() != null && occ.salle().id() != null &&
                            o.salle().id().equals(occ.salle().id()) &&
                            occ.dateDebut().isBefore(o.dateFin()) &&
                            o.dateDebut().isBefore(occ.dateFin())) {

                        throw new RuntimeException(
                                "Conflit : la salle " + occ.salle().name() + " est déjà occupée dans ce créneau."
                        );
                    }
                }

            }
        }

        // 🔹 Mettre à jour les champs
        planning.setDateDebut(dateDebut);
        planning.setDateFin(dateFin);
        planning.setStatusPlaning(status);

        // 🔹 Sauvegarder les modifications
        Planning saved = planningRepository.save(planning);

        // 🔹 Mapper vers DTO
        PlanningResponseDTO dto = new PlanningResponseDTO();
        dto.setId(saved.getId());
        dto.setDateDebut(saved.getDateDebut());
        dto.setDateFin(saved.getDateFin());
        dto.setStatusPlanning(saved.getStatusPlaning());
        dto.setOccupationIds(saved.getOccupationIds());

        // 🔹 Récupérer les occupations via Feign
        List<OccupationDTO> occupations = saved.getOccupationIds().isEmpty() ? new ArrayList<>() :
                occupationClient.getOccupationsByIds(saved.getOccupationIds());
        dto.setOccupations(occupations);

        return dto;
    }


    // 🔹 Supprimer un planning par ID
    public void deletePlanning(Long id) {
        Planning planning = planningRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Planning non trouvé"));

        planningRepository.delete(planning);
    }












    /// ////////////////

    public PlanningAnalysisDTO analysePlanningPourGemini(PlanningResponseDTO planningDto) {
        PlanningAnalysisDTO analysis = new PlanningAnalysisDTO();
        List<OccupationDTO> occupations = planningDto.getOccupations();

        // ===== 1️⃣ Conflits et suggestions =====
        // ===== 1️⃣ Vérifier les conflits et créer des suggestions =====
        List<String> conflits = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();

        if (occupations != null) {
            for (int i = 0; i < occupations.size(); i++) {
                for (int j = i + 1; j < occupations.size(); j++) {
                    OccupationDTO occ1 = occupations.get(i);
                    OccupationDTO occ2 = occupations.get(j);

                    // ⚡ Conflit de salle
                    if (occ1.salle() != null && occ2.salle() != null &&
                            occ1.salle().id().equals(occ2.salle().id()) &&
                            occ1.dateDebut().isBefore(occ2.dateFin()) &&
                            occ2.dateDebut().isBefore(occ1.dateFin())) {

                        conflits.add(String.format(
                                "Conflit de salle '%s' entre '%s' et '%s'",
                                occ1.salle().name(), occ1.name(), occ2.name()
                        ));
                    }

                    // ⚡ Conflit de chevauchement de type d'occupation (Cours, Examen, Soutenance)
                    if (occ1.typeOccupation() != null && occ2.typeOccupation() != null &&
                            occ1.typeOccupation().equalsIgnoreCase(occ2.typeOccupation()) &&
                            occ1.dateDebut().isBefore(occ2.dateFin()) &&
                            occ2.dateDebut().isBefore(occ1.dateFin())) {

                        conflits.add(String.format(
                                "Conflit de type '%s' entre '%s' et '%s'",
                                occ1.typeOccupation(), occ1.name(), occ2.name()
                        ));
                    }
                }
            }

            // Suggestion si beaucoup d'occupations
            if (occupations.size() > 5) {
                suggestions.add("Le planning contient beaucoup d'occupations, envisager de répartir sur plusieurs jours.");
            }
        }

        analysis.getPlanning().setConflits(conflits);
        analysis.getPlanning().setSuggestions(suggestions);
        analysis.getPlanning().setSuggestionFinale(
                suggestions.isEmpty() ? null : String.join("; ", suggestions)
        );

        // ===== 2️⃣ Statistiques =====
        int totalCours = (int) occupations.stream()
                .filter(o -> "COURS".equalsIgnoreCase(o.typeOccupation()))
                .count();
        int totalExamens = (int) occupations.stream()
                .filter(o -> "EXAMEN".equalsIgnoreCase(o.typeOccupation()))
                .count();
        double tauxOccupationSalles = occupations.isEmpty() ? 0 :
                (double) totalCours / occupations.size() * 100;

        analysis.getStatistiques().setTotalCours(totalCours);
        analysis.getStatistiques().setTotalExamens(totalExamens);
        analysis.getStatistiques().setTauxOccupationSalles(tauxOccupationSalles);

        // ===== 3️⃣ Alertes et recommandations =====
        List<String> anomalies = new ArrayList<>();
        List<String> userWarnings = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();

        // Alertes sur occupation
        if (tauxOccupationSalles > 80) {
            anomalies.add("Taux d'occupation des salles > 80%");
            recommendations.add("Répartir les cours sur d'autres salles ou créneaux.");
        }
        if (occupations.size() > 10) {
            userWarnings.add("Planning très chargé, risque de fatigue pour les enseignants et étudiants.");
            recommendations.add("Envisager de réduire le nombre de cours par jour.");
        }

        // Alertes sur examens tôt le matin ou en conflit
        for (OccupationDTO occ : occupations) {
            if ("EXAMEN".equalsIgnoreCase(occ.typeOccupation()) && occ.dateDebut().getHour() < 8) {
                anomalies.add("Examen planifié avant 8h : " + occ.name());
                recommendations.add("Décaler l'examen après 8h.");
            }
        }

        analysis.getAlertes().setAnomalies(anomalies);
        analysis.getAlertes().setUserWarnings(userWarnings);
        analysis.getAlertes().setRecommendations(recommendations);

        return analysis;
    }




}


