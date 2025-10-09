package com.example.springthree.Controller;

import com.example.springthree.DTO.PlanningResponseDTO;
import com.example.springthree.Service.PlanningServiceImpl;
import com.example.springthree.entities.Status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/plannings")
public class PlanningController {

    private final PlanningServiceImpl planningService;

    public PlanningController(PlanningServiceImpl planningService) {
        this.planningService = planningService;
    }

    @PostMapping("/createplaning")
    public ResponseEntity<PlanningResponseDTO> createPlanning(
            @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam("dateFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {

        PlanningResponseDTO response = planningService.createPlanning(dateDebut, dateFin);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/allplaning")
    public ResponseEntity<List<PlanningResponseDTO>> getAllPlannings() {
        return ResponseEntity.ok(planningService.getAllPlannings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlanningResponseDTO> getPlanningById(@PathVariable Long id) {
        return ResponseEntity.ok(planningService.getPlanningById(id));
    }
    @PutMapping("/update/{id}")
    public PlanningResponseDTO updatePlanning(
            @PathVariable Long id,
            @RequestParam LocalDate dateDebut,
            @RequestParam LocalDate dateFin,
            @RequestParam String status) {

        Status enumStatus;
        try {
            enumStatus = Status.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Status invalide. Les valeurs possibles sont : ENCOURS, VALIDEE, ANNULEE");
        }

        return planningService.updatePlanning(id, dateDebut, dateFin, enumStatus);
    }
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deletePlanning(@PathVariable Long id) {
        planningService.deletePlanning(id);
        return ResponseEntity.ok("Planning supprimé avec succès !");
    }





}