package com.example.springmicrotwo.Service;

import com.example.springmicrotwo.DTO.*;
import com.example.springmicrotwo.UserClient;
import com.example.springmicrotwo.entities.Occupation;
import com.example.springmicrotwo.entities.Salle;
import com.example.springmicrotwo.entities.TypeOccupation;
import com.example.springmicrotwo.repositories.OccupationRepository;
import com.example.springmicrotwo.repositories.SalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OccupationServiceImpl implements OccupationService {

    @Autowired
    private OccupationRepository occupationRepository;

    @Autowired
    private SalleRepository salleRepository;

    @Autowired
    private UserClient userClient;

    public OccupationResponse createOccupation(OccupationCreateRequest request) {
        // 1. Créer l’entité Occupation
        Occupation occupation = new Occupation();
        occupation.setName(request.name());
        occupation.setDateDebut(request.dateDebut());
        occupation.setDateFin(request.dateFin());
        occupation.setTypeOccupation(request.typeOccupation());

        // ⚡ Ne pas forcer la salle
        if (request.salleId() != null) {
            Salle salle = salleRepository.findById(request.salleId())
                    .orElseThrow(() -> new RuntimeException("Salle introuvable"));
            occupation.setSalle(salle);
        } else {
            occupation.setSalle(null); // salle vide au départ
        }

        // 2. Récupérer les enseignants
        if (request.teacherIds() != null) {
            List<TeacherDTO> fetchedTeachers = userClient.getTeachersByIds(request.teacherIds());
            for (TeacherDTO teacher : fetchedTeachers) {
                if (teacher != null) {
                    occupation.getTeacherIds().add(teacher.id());
                    occupation.getTeacherEmails().add(teacher.email());
                }
            }
        }

        // 3. Récupérer les étudiants
        if (request.studentIds() != null) {
            List<StudentDTO> fetchedStudents = userClient.getStudentsByIds(request.studentIds());
            for (StudentDTO student : fetchedStudents) {
                if (student != null) {
                    occupation.getStudentIds().add(student.id());
                    occupation.getStudentEmails().add(student.email());
                }
            }
        }

        // 4. Sauvegarder
        Occupation saved = occupationRepository.save(occupation);

        // 5. Construire la réponse (⚡ salle peut être null)
        SalleMinimalDTO salleDTO = null;
        if (saved.getSalle() != null) {
            salleDTO = new SalleMinimalDTO(
                    saved.getSalle().getIdsalle(),
                    saved.getSalle().getName(),
                    saved.getSalle().getCapacity(),
                    saved.getSalle().getTypeSalle()
            );
        }

        return new OccupationResponse(
                saved.getId(),
                saved.getName(),
                salleDTO,
                userClient.getStudentsByIds(saved.getStudentIds()),
                userClient.getTeachersByIds(saved.getTeacherIds()),
                saved.getDateDebut(),
                saved.getDateFin(),
                saved.getTypeOccupation()
        );
    }












    /// //////////
    private Salle findAvailableSalle(LocalDateTime dateDebut, LocalDateTime dateFin) {
        // 1. Récupérer toutes les salles
        List<Salle> salles = salleRepository.findAll();

        // 2. Vérifier pour chaque salle si elle est libre
        for (Salle salle : salles) {
            boolean salleLibre = occupationRepository.findBySalleAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                    salle, dateFin, dateDebut
            ).isEmpty();

            if (salleLibre) {
                return salle; // première salle libre trouvée
            }
        }

        // 3. Si aucune salle n’est libre
        throw new RuntimeException("Aucune salle disponible pour cette période");
    }



    /// //
    public void assignSallesAutomatically() {
        // 1. Récupérer toutes les occupations
        List<Occupation> toutesOccupations = occupationRepository.findAll();

        // 2. Récupérer toutes les salles
        List<Salle> salles = salleRepository.findAll();

        // 3. Parcourir les occupations sans salle
        List<Occupation> occupationsSansSalle = toutesOccupations.stream()
                .filter(o -> o.getSalle() == null)
                .toList();

        for (Occupation occupation : occupationsSansSalle) {
            boolean salleAffectee = false;

            for (Salle salle : salles) {
                // Vérifier si la salle est libre pour cette période
                boolean libre = toutesOccupations.stream()
                        .filter(o -> o.getSalle() != null && o.getSalle().getIdsalle() == salle.getIdsalle())
                        .noneMatch(o ->
                                occupation.getDateDebut().isBefore(o.getDateFin()) &&
                                        occupation.getDateFin().isAfter(o.getDateDebut())
                        );

                if (libre) {
                    // Affecter la salle et sauvegarder
                    occupation.setSalle(salle);
                    occupationRepository.save(occupation);
                    salleAffectee = true;
                    System.out.println("Salle " + salle.getName() + " affectée à l'occupation : " + occupation.getName());
                    break;
                }
            }

            if (!salleAffectee) {
                System.out.println("Aucune salle disponible pour l'occupation : " + occupation.getName());
            }
        }
    }

    /// ////////////
    public void assignSalleToOccupation(Long occupationId) {
        // 1. Récupérer l'occupation par ID
        Occupation occupation = occupationRepository.findById(occupationId)
                .orElseThrow(() -> new RuntimeException("Occupation introuvable avec ID : " + occupationId));

        // 2. Vérifier si l'occupation n'a pas déjà une salle
        if (occupation.getSalle() != null) {
            throw new RuntimeException("Cette occupation a déjà une salle affectée.");
        }

        // 3. Trouver une salle libre pour cette période
        Salle salleLibre = findAvailableSalle(occupation.getDateDebut(), occupation.getDateFin());

        // 4. Affecter la salle et sauvegarder
        occupation.setSalle(salleLibre);
        occupationRepository.save(occupation);

        System.out.println("Salle " + salleLibre.getName() + " affectée à l'occupation : " + occupation.getName());
    }




    /// //////////////////////////////////
    public OccupationResponse updateOccupation(Long id, OccupationCreateRequest request) {
        // 1️⃣ Récupérer l’occupation existante
        Occupation occupation = occupationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Occupation introuvable"));

        // 2️⃣ Vérifier et récupérer les salles libres pour la période demandée
        List<Salle> sallesDisponibles = salleRepository.findSallesDisponibles(
                request.dateDebut(),
                request.dateFin()
        );

        Salle salle = null;
        if (request.salleId() != null) {
            // Vérifier que la salle choisie est libre
            salle = sallesDisponibles.stream()
                    .filter(s -> s.getIdsalle() == request.salleId())  // ⚡ utilise == pour long
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Salle non disponible pour cette période"));

            occupation.setSalle(salle);
        } else {
            occupation.setSalle(null); // si aucune salle n’est choisie
        }

        // 3️⃣ Mettre à jour les champs simples
        occupation.setName(request.name());
        occupation.setDateDebut(request.dateDebut());
        occupation.setDateFin(request.dateFin());
        occupation.setTypeOccupation(request.typeOccupation());

        // 4️⃣ Mettre à jour les enseignants
        occupation.getTeacherIds().clear();
        occupation.getTeacherEmails().clear();
        if (request.teacherIds() != null) {
            List<TeacherDTO> teachers = userClient.getTeachersByIds(request.teacherIds());
            for (TeacherDTO teacher : teachers) {
                occupation.getTeacherIds().add(teacher.id());
                occupation.getTeacherEmails().add(teacher.email());
            }
        }

        // 5️⃣ Mettre à jour les étudiants
        occupation.getStudentIds().clear();
        occupation.getStudentEmails().clear();
        if (request.studentIds() != null) {
            List<StudentDTO> students = userClient.getStudentsByIds(request.studentIds());
            for (StudentDTO student : students) {
                occupation.getStudentIds().add(student.id());
                occupation.getStudentEmails().add(student.email());
            }
        }

        // 6️⃣ Sauvegarder l’occupation
        Occupation saved = occupationRepository.save(occupation);

        // 7️⃣ Construire la réponse
        return new OccupationResponse(
                saved.getId(),
                saved.getName(),
                salle != null ? new SalleMinimalDTO(
                        salle.getIdsalle(),
                        salle.getName(),
                        salle.getCapacity(),
                        salle.getTypeSalle()
                ) : null,
                userClient.getStudentsByIds(saved.getStudentIds()),
                userClient.getTeachersByIds(saved.getTeacherIds()),
                saved.getDateDebut(),
                saved.getDateFin(),
                saved.getTypeOccupation()
        );
    }















































































    ///////////////////////////////////// Récupérer toutes les occupations
    public List<OccupationDTO> getAllOccupations() {
        return occupationRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    ///////////////////////// Récupérer occupation par ID
    public OccupationDTO getOccupationById(Long id) {
        Occupation occupation = occupationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Occupation not found with id " + id));
        return mapToDTO(occupation);
    }



    /////////////////////////////////// Recherche par plage de dates
    public List<OccupationDTO> findByDateRange(LocalDateTime dateDebut, LocalDateTime dateFin) {
        List<Occupation> occupations = occupationRepository.findByDateRange(dateDebut, dateFin);
        return occupations.stream()
                .map(this::mapToDTO)  // utilise le mapper corrigé
                .collect(Collectors.toList());
    }

    public List<OccupationDTO> findByIds(List<Long> ids) {
        return occupationRepository.findAllById(ids)
                .stream()
                .map(this::mapToDTO)  // utilise directement le mapToDTO corrigé
                .toList();
    }


    private OccupationDTO mapToDTO(Occupation occupation) {
        return new OccupationDTO(
                occupation.getId(),
                occupation.getName(),
                occupation.getDateDebut(),
                occupation.getDateFin(),
                occupation.getTypeOccupation().name(),
                occupation.getTeacherIds(),
                occupation.getTeacherEmails(),
                occupation.getStudentIds(),
                occupation.getStudentEmails(),
                occupation.getSalle() != null
                        ? new SalleMinimalDTO(
                        occupation.getSalle().getIdsalle(),
                        occupation.getSalle().getName(),
                        occupation.getSalle().getCapacity(),
                        occupation.getSalle().getTypeSalle()
                )
                        : null
        );
    }





    ////////////////////////////////////// Supprimer une occupation
    public void deleteOccupation(Long id) {
        Occupation occupation = occupationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Occupation not found with id " + id));
        occupationRepository.delete(occupation);
    }








}




