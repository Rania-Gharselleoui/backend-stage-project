package com.example.springthree.Controller;

import com.example.springthree.DTO.PlanningResponseDTO;
import com.example.springthree.Service.PlanningServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
@RestController
@RequestMapping("/api/plannings")
public class PlanningController {

    private final PlanningServiceImpl planningService;

    public PlanningController(PlanningServiceImpl planningService) {
        this.planningService = planningService;
    }

    @PostMapping("/create")
    public ResponseEntity<PlanningResponseDTO> createPlanning(
            @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam("dateFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {

        PlanningResponseDTO response = planningService.createPlanning(dateDebut, dateFin);
        return ResponseEntity.ok(response);
    }
}