package com.example.springthree.Service;


import com.example.springthree.DTO.OccupationDTO;
import com.example.springthree.DTO.PlanningAnalysisDTO;
import com.example.springthree.DTO.PlanningResponseDTO;
import com.example.springthree.OccupationClient;
import com.example.springthree.Repository.PlanningRepository;
import com.example.springthree.entities.Planning;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;


import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
@Service
public class GeminiPlanningService {

    @Autowired
    private PlanningService planningService;

    @Autowired
    private ObjectMapper objectMapper;

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${gemini.api.key}")
    private String apiKey;

    public PlanningAnalysisDTO analysePlanningViaGemini(Long planningId) {
        try {
            // 1️⃣ Récupérer le planning complet avec occupations enrichies
            PlanningResponseDTO planningDTO = planningService.getPlanningById(planningId);

            // 2️⃣ Analyse locale (fallback + aide pour Gemini)
            PlanningAnalysisDTO localAnalysis = planningService.analysePlanningPourGemini(planningDTO);
            System.out.println("Analyse locale (PlanningService) : " + objectMapper.writeValueAsString(localAnalysis));

            // 3️⃣ Construire un prompt amélioré pour Gemini
            String prompt = """
                Analyse le planning suivant et retourne UNIQUEMENT du JSON strict
                respectant le modèle ci-dessous, sans texte additionnel.

                Modèle attendu :
                {
                  "planning": {
                    "conflits": ["..."],
                    "suggestions": ["..."],
                    "suggestionFinale": "..."
                  },
                  "statistiques": {
                    "totalCours": 0,
                    "totalExamens": 0,
                    "tauxOccupationSalles": 0.0
                  },
                  "alertes": {
                    "anomalies": ["..."],
                    "userWarnings": ["..."],
                    "recommendations": ["..."]
                  }
                }

                Analyse de planning (types d’occupation : COURS, EXAMEN, SOUTENANCE, EVENEMENT) :
                - Détecte les conflits de salle et de type d’occupation
                - Donne des suggestions pour améliorer le planning
                - Fournit alertes et recommandations utiles pour enseignants et étudiants

                Résultats locaux :
                """ + objectMapper.writeValueAsString(localAnalysis) + """

                Données brutes du planning :
                """ + objectMapper.writeValueAsString(planningDTO);

            // 4️⃣ Préparer la requête JSON pour Gemini
            var part = new HashMap<String, Object>();
            part.put("text", prompt);
            var content = new HashMap<String, Object>();
            content.put("parts", Collections.singletonList(part));
            var body = new HashMap<String, Object>();
            body.put("contents", Collections.singletonList(content));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + apiKey;

            ResponseEntity<String> response;
            try {
                response = restTemplate.postForEntity(url, request, String.class);
            } catch (HttpClientErrorException e) {
                String msg = "Erreur HTTP lors de l'appel à Gemini : " + e.getStatusCode()
                        + " - " + e.getResponseBodyAsString();
                throw new RuntimeException(msg, e);
            }

            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isBlank()) {
                System.out.println("⚠️ Réponse vide de Gemini → fallback analyse locale");
                return localAnalysis;
            }

            // 5️⃣ Extraire et nettoyer le JSON renvoyé par Gemini
            String candidateText = extractCandidateText(responseBody);
            String cleanedJson = cleanTextContainingJson(candidateText);

            // 6️⃣ Convertir en PlanningAnalysisDTO
            PlanningAnalysisDTO geminiAnalysis = objectMapper.readValue(cleanedJson, PlanningAnalysisDTO.class);

            // 7️⃣ Merge avec analyse locale pour éviter les vides
            geminiAnalysis = mergeAnalyses(localAnalysis, geminiAnalysis);

            return geminiAnalysis;

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'analyse du planning via Gemini : " + e.getMessage(), e);
        }
    }

    // ================= Helpers =================

    private String extractCandidateText(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);

        JsonNode candidates = root.path("candidates");
        if (candidates.isArray() && candidates.size() > 0) {
            JsonNode first = candidates.get(0);
            JsonNode contentNode = first.path("content");
            JsonNode parts = contentNode.path("parts");
            if (parts.isArray() && parts.size() > 0) {
                JsonNode textNode = parts.get(0).path("text");
                if (!textNode.isMissingNode() && !textNode.asText().isBlank()) {
                    return textNode.asText();
                }
            }
        }

        List<JsonNode> texts = root.findValues("text");
        if (texts != null && !texts.isEmpty()) {
            for (JsonNode tn : texts) {
                if (tn != null && !tn.asText().isBlank()) {
                    return tn.asText();
                }
            }
        }

        throw new RuntimeException("Impossible d'extraire le texte du résultat Gemini. Corps: " + responseBody);
    }

    private String cleanTextContainingJson(String text) {
        if (text == null) return text;
        String s = text.trim();

        if (s.startsWith("```")) {
            s = s.replaceAll("(?s)```[a-zA-Z]*\\n?", "");
            s = s.replaceAll("```", "");
            s = s.trim();
        }

        int firstBrace = s.indexOf('{');
        int lastBrace = s.lastIndexOf('}');
        if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            return s.substring(firstBrace, lastBrace + 1).trim();
        }

        return s;
    }

    private PlanningAnalysisDTO mergeAnalyses(PlanningAnalysisDTO local, PlanningAnalysisDTO gemini) {
        // Merge conflits
        List<String> conflits = new ArrayList<>(local.getPlanning().getConflits());
        if (gemini.getPlanning().getConflits() != null) {
            conflits.addAll(gemini.getPlanning().getConflits());
        }
        gemini.getPlanning().setConflits(conflits);

        // Merge suggestions
        List<String> suggestions = new ArrayList<>(local.getPlanning().getSuggestions());
        if (gemini.getPlanning().getSuggestions() != null) {
            suggestions.addAll(gemini.getPlanning().getSuggestions());
        }
        gemini.getPlanning().setSuggestions(suggestions);
        gemini.getPlanning().setSuggestionFinale(suggestions.isEmpty() ? null : String.join("; ", suggestions));

        // Merge alertes
        List<String> anomalies = new ArrayList<>(local.getAlertes().getAnomalies());
        List<String> userWarnings = new ArrayList<>(local.getAlertes().getUserWarnings());
        List<String> recommendations = new ArrayList<>(local.getAlertes().getRecommendations());

        if (gemini.getAlertes().getAnomalies() != null) anomalies.addAll(gemini.getAlertes().getAnomalies());
        if (gemini.getAlertes().getUserWarnings() != null) userWarnings.addAll(gemini.getAlertes().getUserWarnings());
        if (gemini.getAlertes().getRecommendations() != null) recommendations.addAll(gemini.getAlertes().getRecommendations());

        gemini.getAlertes().setAnomalies(anomalies);
        gemini.getAlertes().setUserWarnings(userWarnings);
        gemini.getAlertes().setRecommendations(recommendations);

        return gemini;
    }
}




