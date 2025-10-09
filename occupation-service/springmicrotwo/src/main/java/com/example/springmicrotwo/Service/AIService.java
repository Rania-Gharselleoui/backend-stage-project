package com.example.springmicrotwo.Service;


import com.example.springmicrotwo.DTO.OccupationResponse;
import com.example.springmicrotwo.DTO.SalleMinimalDTO;
import com.example.springmicrotwo.DTO.StudentDTO;
import com.example.springmicrotwo.UserClient;
import com.example.springmicrotwo.entities.Occupation;
import com.example.springmicrotwo.entities.Salle;
import com.example.springmicrotwo.entities.TypeOccupation;
import com.example.springmicrotwo.repositories.OccupationRepository;
import com.example.springmicrotwo.repositories.SalleRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AIService {

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Autowired
    private OccupationRepository occupationRepository;

    @Autowired
    private SalleRepository salleRepository;

    @Autowired
    private UserClient userClient;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final boolean USE_FAKE_AI = false; // true pour tests sans Gemini

    @Transactional
    public OccupationResponse generateOccupationWithAI(String name,
                                                       Long salleId,
                                                       LocalDateTime dateDebut,
                                                       LocalDateTime dateFin) {
        try {
            Salle salle = salleRepository.findById(salleId)
                    .orElseThrow(() -> new RuntimeException("Salle introuvable"));

            // 1) Extraire la classe depuis le name localement
            String classe = extractClassFromName(name);
            if (classe == null) {
                throw new RuntimeException("Impossible de détecter la classe depuis le name.");
            }

            // 2) Appeler Gemini uniquement pour obtenir le type
            String typeStr;
            if (USE_FAKE_AI) {
                typeStr = "COURS";
                log.info("Mode MOCK AI activé — type factice : {}", typeStr);
            } else {
                String prompt = "Analyse ce texte : \"" + name + "\". "
                        + "Répond strictement par le type d'occupation : COURS, EXAMEN, SOUTENANCE ou EVENEMENT. Ne rien ajouter d'autre.";

                Map<String, Object> textPart = Map.of("text", prompt);
                Map<String, Object> content = Map.of("parts", List.of(textPart));
                Map<String, Object> generationConfig = Map.of("temperature", 0.2, "maxOutputTokens", 256);
                Map<String, Object> payload = Map.of("contents", List.of(content), "generationConfig", generationConfig);

                String body = objectMapper.writeValueAsString(payload);
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + apiKey;
                HttpEntity<String> entity = new HttpEntity<>(body, headers);
                ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
                JsonNode root = objectMapper.readTree(response.getBody());
                String aiText = extractTextFromGeminiResponse(root);
                log.info("Réponse brute de Gemini: {}", aiText);

                typeStr = aiText != null ? aiText.trim().toUpperCase() : "COURS";
                if (!List.of("COURS", "EXAMEN", "SOUTENANCE", "EVENEMENT").contains(typeStr)) {
                    log.warn("Type inconnu '{}' — fallback à COURS", typeStr);
                    typeStr = "COURS";
                }
            }

            TypeOccupation typeOccupation = TypeOccupation.valueOf(typeStr);

            // 3) Créer l'occupation
            Occupation occupation = new Occupation();
            occupation.setName(name);
            occupation.setSalle(salle);
            occupation.setDateDebut(dateDebut);
            occupation.setDateFin(dateFin);
            occupation.setTypeOccupation(typeOccupation);

            // 4) Récupérer les étudiants selon la classe extraite
            List<StudentDTO> students = fetchStudentsTryBothCases(classe);
            for (StudentDTO s : students) {
                occupation.getStudentIds().add(s.id());
                occupation.getStudentEmails().add(s.email());
            }

            Occupation saved = occupationRepository.save(occupation);

            // 5) Construire et retourner le DTO
            return new OccupationResponse(
                    saved.getId(),
                    saved.getName(),
                    new SalleMinimalDTO(
                            salle.getIdsalle(),
                            salle.getName(),
                            salle.getCapacity(),
                            salle.getTypeSalle()
                    ),
                    students,
                    new ArrayList<>(),
                    saved.getDateDebut(),
                    saved.getDateFin(),
                    saved.getTypeOccupation()
            );

        } catch (Exception e) {
            log.error("Erreur generateOccupationWithAI", e);
            throw new RuntimeException("Erreur lors de la génération AI de l'occupation : " + e.getMessage(), e);
        }
    }

    private String extractTextFromGeminiResponse(JsonNode root) {
        if (root == null) return null;
        JsonNode candidates = root.path("candidates");
        if (candidates.isArray() && candidates.size() > 0) {
            JsonNode first = candidates.get(0);
            JsonNode parts = first.at("/content/parts");
            if (parts.isArray() && parts.size() > 0) {
                String text = parts.get(0).path("text").asText(null);
                if (text != null && !text.isBlank()) return text;
            }
            String contentString = first.path("content").asText(null);
            if (contentString != null && !contentString.isBlank()) return contentString;
        }
        return root.toString();
    }

    private List<StudentDTO> fetchStudentsTryBothCases(String classe) {
        try {
            List<StudentDTO> list = userClient.getStudentsByClasse(classe);
            if (list != null && !list.isEmpty()) return list;
        } catch (Exception e) {
            log.warn("Erreur fetch students '{}'", classe, e);
        }
        try {
            List<StudentDTO> listLower = userClient.getStudentsByClasse(classe.toLowerCase());
            if (listLower != null && !listLower.isEmpty()) return listLower;
        } catch (Exception e) {
            log.warn("Erreur fetch students lower '{}'", classe.toLowerCase(), e);
        }
        return Collections.emptyList();
    }

    private String extractClassFromName(String name) {
        if (name == null) return null;
        String s = name.replaceAll("[,;:()\\[\\]]", " ");

        // Ex: 3B12, 4A1, 5C2
        Pattern p1 = Pattern.compile("(?i)\\b(\\d{1,2}[A-Za-z]{1,2}\\d{0,2})\\b");
        Matcher m1 = p1.matcher(s);
        if (m1.find()) return m1.group(1).toUpperCase();

        // Ex: 4eme, 3ème
        Pattern p2 = Pattern.compile("(?i)\\b(\\d{1,2}\\s*(?:eme|ème|ere))\\b");
        Matcher m2 = p2.matcher(s.replaceAll("\\s+", ""));
        if (m2.find()) return m2.group(1).toUpperCase();

        // fallback : dernier token contenant des chiffres
        String[] tokens = s.split("\\s+");
        for (int i = tokens.length - 1; i >= 0; i--) {
            if (tokens[i].matches(".*\\d.*")) return tokens[i].toUpperCase();
        }
        return null;
    }

    @Transactional
    public OccupationResponse assignSalleAutomaticallyWithAI(Long occupationId) {
        try {
            Occupation occupation = occupationRepository.findById(occupationId)
                    .orElseThrow(() -> new RuntimeException("Occupation introuvable"));

            // 1) Récupérer toutes les salles
            List<Salle> salles = salleRepository.findAll();

            // 2) Construire le prompt pour Gemini → demander STRICTEMENT un idsalle
            String sallesList = salles.stream()
                    .map(s -> s.getIdsalle() + ":" + s.getName())
                    .collect(Collectors.joining(", "));

            String prompt = "J'ai une occupation du " + occupation.getDateDebut() + " au " + occupation.getDateFin()
                    + ". Parmi ces salles disponibles : " + sallesList
                    + ". Donne-moi uniquement l'identifiant numérique (idsalle) de la salle la plus adaptée."
                    + " Réponds uniquement par un entier, sans texte supplémentaire.";

            // 3) Appel Gemini
            String salleIdStr;
            if (USE_FAKE_AI) {
                salleIdStr = String.valueOf(salles.get(0).getIdsalle()); // test sans AI
            } else {
                Map<String, Object> textPart = Map.of("text", prompt);
                Map<String, Object> content = Map.of("parts", List.of(textPart));
                Map<String, Object> generationConfig = Map.of("temperature", 0.2, "maxOutputTokens", 16);
                Map<String, Object> payload = Map.of("contents", List.of(content), "generationConfig", generationConfig);

                String body = objectMapper.writeValueAsString(payload);
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + apiKey;
                HttpEntity<String> entity = new HttpEntity<>(body, headers);
                ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
                JsonNode root = objectMapper.readTree(response.getBody());
                salleIdStr = extractTextFromGeminiResponse(root).trim();
            }

            // 4) Convertir en Long (sécurisé)
            Long salleId;
            try {
                salleId = Long.parseLong(salleIdStr.replaceAll("[^0-9]", "")); // si AI rajoute du texte
            } catch (NumberFormatException e) {
                throw new RuntimeException("Réponse AI invalide, attendu un identifiant numérique : " + salleIdStr);
            }

            // 5) Trouver la salle par ID
            Salle salleLibre = salleRepository.findById(salleId)
                    .orElseThrow(() -> new RuntimeException("Salle choisie par AI introuvable (id=" + salleId + ")"));

            // 6) Vérifier qu’elle est vraiment libre
            boolean libre = occupationRepository
                    .findBySalleAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                            salleLibre,
                            occupation.getDateFin(),
                            occupation.getDateDebut())
                    .isEmpty();

            if (!libre) {
                // Si la salle proposée est occupée → fallback : première salle libre
                salleLibre = salles.stream()
                        .filter(s -> occupationRepository
                                .findBySalleAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                                        s,
                                        occupation.getDateFin(),
                                        occupation.getDateDebut())
                                .isEmpty())
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("Aucune salle disponible pour cette période"));
            }

            // 7) Affecter la salle et sauvegarder
            occupation.setSalle(salleLibre);
            occupationRepository.save(occupation);

            // 8) Retourner la réponse
            return new OccupationResponse(
                    occupation.getId(),
                    occupation.getName(),
                    new SalleMinimalDTO(
                            salleLibre.getIdsalle(),
                            salleLibre.getName(),
                            salleLibre.getCapacity(),
                            salleLibre.getTypeSalle()
                    ),
                    userClient.getStudentsByIds(occupation.getStudentIds()),
                    userClient.getTeachersByIds(occupation.getTeacherIds()),
                    occupation.getDateDebut(),
                    occupation.getDateFin(),
                    occupation.getTypeOccupation()
            );

        } catch (Exception e) {
            log.error("Erreur assignSalleAutomaticallyWithAI", e);
            throw new RuntimeException("Erreur lors de l'affectation AI de la salle : " + e.getMessage(), e);
        }
    }










    /// //////////////////////////////////////

    @Transactional
    public List<OccupationResponse> assignSallesAutomaticallyForAllWithoutSalle() {
        List<Occupation> occupationsSansSalle = occupationRepository.findBySalleIsNull();
        List<Salle> salles = salleRepository.findAll();
        List<OccupationResponse> responses = new ArrayList<>();

        for (Occupation occupation : occupationsSansSalle) {
            try {
                // 1) Construire le prompt pour Gemini
                String prompt = "J'ai une occupation du " + occupation.getDateDebut() + " au " + occupation.getDateFin()
                        + ". Parmi ces salles : "
                        + salles.stream().map(Salle::getName).collect(Collectors.joining(", "))
                        + ". Laquelle est la plus adaptée pour accueillir cette occupation ?"
                        + " Répond uniquement par le nom de la salle.";

                String salleChoisie;
                if (USE_FAKE_AI) {
                    salleChoisie = salles.get(0).getName(); // test sans AI
                } else {
                    Map<String, Object> textPart = Map.of("text", prompt);
                    Map<String, Object> content = Map.of("parts", List.of(textPart));
                    Map<String, Object> generationConfig = Map.of("temperature", 0.2, "maxOutputTokens", 64);
                    Map<String, Object> payload = Map.of("contents", List.of(content), "generationConfig", generationConfig);

                    String body = objectMapper.writeValueAsString(payload);
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);

                    String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + apiKey;
                    HttpEntity<String> entity = new HttpEntity<>(body, headers);
                    ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
                    JsonNode root = objectMapper.readTree(response.getBody());
                    salleChoisie = extractTextFromGeminiResponse(root).trim();

                    log.info("Gemini a proposé la salle : " + salleChoisie);
                }

                // 2) Essayer de trouver la salle choisie
                Salle salleLibre = salles.stream()
                        .filter(s -> salleChoisie.toLowerCase().contains(s.getName().toLowerCase()))
                        .findFirst()
                        .orElse(null);

                // 3) Si l'IA ne propose rien ou salle non trouvée, prendre la première salle libre
                if (salleLibre == null) {
                    salleLibre = salles.stream()
                            .filter(s -> occupationRepository
                                    .findBySalleAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                                            s,
                                            occupation.getDateFin(),
                                            occupation.getDateDebut())
                                    .isEmpty())
                            .findFirst()
                            .orElse(null);
                }

                // 4) Affecter la salle si disponible
                if (salleLibre != null) {
                    occupation.setSalle(salleLibre);
                    occupationRepository.save(occupation);
                } else {
                    log.warn("Aucune salle libre pour l'occupation " + occupation.getId());
                }

                // 5) Construire la réponse
                responses.add(new OccupationResponse(
                        occupation.getId(),
                        occupation.getName(),
                        salleLibre != null ? new SalleMinimalDTO(
                                salleLibre.getIdsalle(),
                                salleLibre.getName(),
                                salleLibre.getCapacity(),
                                salleLibre.getTypeSalle()
                        ) : null,
                        userClient.getStudentsByIds(occupation.getStudentIds()),
                        userClient.getTeachersByIds(occupation.getTeacherIds()),
                        occupation.getDateDebut(),
                        occupation.getDateFin(),
                        occupation.getTypeOccupation()
                ));

            } catch (Exception e) {
                log.error("Erreur lors de l'affectation AI de la salle pour occupation " + occupation.getId(), e);
            }
        }

        return responses;
    }





}
