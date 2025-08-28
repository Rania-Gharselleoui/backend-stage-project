package com.example.springmicrotwo.Service;

import com.example.springmicrotwo.DTO.*;
import com.example.springmicrotwo.UserClient;
import com.example.springmicrotwo.entities.Occupation;
import com.example.springmicrotwo.entities.Salle;
import com.example.springmicrotwo.repositories.OccupationRepository;
import com.example.springmicrotwo.repositories.SalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service

public class OccupationServiceImpl  implements  OccupationService {
    @Autowired

    private  OccupationRepository occupationRepository;
    @Autowired
    private  SalleRepository salleRepository;
    @Autowired
    private  UserClient userClient;

    public OccupationResponse createOccupation(OccupationCreateRequest request) {
        // 1. Vérifier et récupérer la salle
        Salle salle = salleRepository.findById(request.salleId())
                .orElseThrow(() -> new RuntimeException("Salle introuvable"));

        // 2. Créer l'entité Occupation
        Occupation occupation = new Occupation();
        occupation.setSalle(salle);
        occupation.setTeacherId(request.teacherId());
        occupation.setStudentId(request.studentId());
        occupation.setDateDebut(request.dateDebut());
        occupation.setDateFin(request.dateFin());
        occupation.setTypeOccupation(request.typeOccupation());
        occupation.setName(request.title());

        // 3. Récupérer les emails depuis le microservice User avant de sauvegarder
        StudentDTO student = (request.studentId() != null) ? userClient.getStudent(request.studentId()) : null;
        TeacherDTO teacher = userClient.getTeacher(request.teacherId());

        if (student != null) {
            occupation.setStudentEmail(student.email()); // attention ici
        }
        if (teacher != null) {
            occupation.setTeacherEmail(teacher.email());
        }
        // 4. Sauvegarder l'occupation avec les emails
        Occupation saved = occupationRepository.save(occupation);

        // 5. Retourner la réponse complète
        return new OccupationResponse(
                saved.getId(),
                saved.getName(),
                new SalleMinimalDTO(salle.getIdsalle(), salle.getName(), salle.getCapacity(), salle.getTypeSalle()),
                student,
                teacher,
                saved.getDateDebut(),
                saved.getDateFin(),
                saved.getTypeOccupation()
        );
    }

    public  OccupationResponse mapToResponse(Occupation occupation) {
        Salle salle = occupation.getSalle();
        StudentDTO student = (occupation.getStudentId() != null) ? userClient.getStudent(occupation.getStudentId()) : null;
        TeacherDTO teacher = userClient.getTeacher(occupation.getTeacherId());

        return new OccupationResponse(
                occupation.getId(),
                occupation.getName(),
                new SalleMinimalDTO(salle.getIdsalle(), salle.getName(), salle.getCapacity(), salle.getTypeSalle()),
                student,
                teacher,
                occupation.getDateDebut(),
                occupation.getDateFin(),
                occupation.getTypeOccupation()
        );
    }



    public List<OccupationResponse> getAllOccupations() {
        return occupationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    public OccupationResponse getOccupationById(Long id) {
        Occupation occupation = occupationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Occupation not found with id " + id));
        return mapToResponse(occupation);
    }


    public void deleteOccupation(Long id) {
        Occupation occupation = occupationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Occupation not found with id " + id));
        occupationRepository.delete(occupation);
    }




    public List<OccupationDTO> findByDateRange(LocalDateTime dateDebut, LocalDateTime dateFin) {
        List<Occupation> occupations = occupationRepository.findByDateRange(dateDebut, dateFin);
        return occupations.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }


    // Mapper Occupation -> OccupationDTO
    private OccupationDTO mapToDTO(Occupation occupation) {
        return new OccupationDTO(
                occupation.getId(),
                occupation.getName(),
                occupation.getDateDebut(),
                occupation.getDateFin(),
                occupation.getTypeOccupation().name(),
                occupation.getTeacherId(),
                occupation.getTeacherEmail(),
                occupation.getStudentId(),
                occupation.getStudentEmail(),
                occupation.getSalle().getIdsalle()
        );
    }







}

