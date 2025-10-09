package com.example.springthree.Controller;

import com.example.springthree.DTO.PlanningAnalysisDTO;
import com.example.springthree.DTO.PlanningResponseDTO;
import com.example.springthree.Service.GeminiPlanningService;
import com.example.springthree.Service.PlanningService;
import com.example.springthree.Service.PlanningServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/gemini")
public class GeminiController {

    private final GeminiPlanningService geminiPlanningService;
    private final PlanningServiceImpl planningServiceImpl; // Injection directe de l'impl

    // ✅ Constructor injection (meilleure pratique)
    public GeminiController(GeminiPlanningService geminiPlanningService,
                            PlanningServiceImpl planningServiceImpl) {
        this.geminiPlanningService = geminiPlanningService;
        this.planningServiceImpl = planningServiceImpl;
    }

    // --- Analyse via Gemini ---
    @GetMapping("/analyse/{planningId}")
    public ResponseEntity<PlanningAnalysisDTO> analyserPlanning(@PathVariable Long planningId) {
        PlanningAnalysisDTO analysis = geminiPlanningService.analysePlanningViaGemini(planningId);
        return ResponseEntity.ok(analysis);
    }

    // --- Analyse locale (sans Gemini) ---
    @GetMapping("/analyse-local/{planningId}")
    public ResponseEntity<PlanningAnalysisDTO> analyserPlanningLocal(@PathVariable Long planningId) {
        PlanningResponseDTO planningDTO = planningServiceImpl.getPlanningById(planningId);
        PlanningAnalysisDTO analysis = planningServiceImpl.analysePlanningPourGemini(planningDTO);
        return ResponseEntity.ok(analysis);
    }
}
