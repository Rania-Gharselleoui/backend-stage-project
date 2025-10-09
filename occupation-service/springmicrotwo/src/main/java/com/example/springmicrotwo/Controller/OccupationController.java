package com.example.springmicrotwo.Controller;

import com.example.springmicrotwo.DTO.OccupationCreateRequest;
import com.example.springmicrotwo.DTO.OccupationDTO;
import com.example.springmicrotwo.DTO.OccupationResponse;
import com.example.springmicrotwo.Service.AIService;
import com.example.springmicrotwo.Service.OccupationServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/occupations")
@RequiredArgsConstructor
public class OccupationController {
    @Autowired

    private OccupationServiceImpl occupationService;
    @Autowired
    private AIService aiService;

    // Créer une occupation
    @PostMapping("/crateoccupation")
    public ResponseEntity<OccupationResponse> createOccupation(@RequestBody OccupationCreateRequest request) {
        OccupationResponse response = occupationService.createOccupation(request);
        return ResponseEntity.ok(response);
    }

    // Récupérer toutes les occupations
    @GetMapping("/getalloccupation")
    public ResponseEntity<List<OccupationDTO>> getAllOccupations() {
        return ResponseEntity.ok(occupationService.getAllOccupations());
    }

    // Récupérer une occupation par ID
    @GetMapping("/{id}")
    public ResponseEntity<OccupationDTO> getOccupationById(@PathVariable Long id) {
        return ResponseEntity.ok(occupationService.getOccupationById(id));
    }

    // Supprimer une occupation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOccupation(@PathVariable Long id) {
        occupationService.deleteOccupation(id);
        return ResponseEntity.noContent().build();
    }


    @PostMapping("/assign-salles")
    public ResponseEntity<String> assignSallesAutomatically() {
        occupationService.assignSallesAutomatically();
        return ResponseEntity.ok("Affectation automatique des salles terminée !");
    }

    @PostMapping("/assign-salle/{id}")
    public ResponseEntity<String> assignSalleToOccupation(@PathVariable("id") Long occupationId) {
        occupationService.assignSalleToOccupation(occupationId);
        return ResponseEntity.ok("Salle affectée automatiquement à l'occupation ID : " + occupationId);
    }


    // ✅ Modification d'une occupation
    @PutMapping("/{id}")
    public ResponseEntity<OccupationResponse> updateOccupation(
            @PathVariable Long id,
            @RequestBody OccupationCreateRequest request
    ) {
        OccupationResponse updated = occupationService.updateOccupation(id, request);
        return ResponseEntity.ok(updated);
    }







    // ✅ Endpoint pour affecter automatiquement une salle à une occupation existante
    @PostMapping("/{id}/assign-salle-ai")
    public ResponseEntity<OccupationResponse> assignSalleAutomatically(@PathVariable Long id) {
        OccupationResponse response = aiService.assignSalleAutomaticallyWithAI(id);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/assign-salles-ai")
    public ResponseEntity<List<OccupationResponse>> assignSallesAutomaticallyForAllWithoutSalle() {
        List<OccupationResponse> responses = aiService.assignSallesAutomaticallyForAllWithoutSalle();
        return ResponseEntity.ok(responses);
    }




}
