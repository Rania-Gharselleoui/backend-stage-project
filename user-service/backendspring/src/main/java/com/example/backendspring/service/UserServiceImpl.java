package com.example.backendspring.service;

import com.example.backendspring.dto.StudentDTO;
import com.example.backendspring.dto.TeacherDTO;
import com.example.backendspring.entities.Role;
import com.example.backendspring.entities.User;
import com.example.backendspring.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService, UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    // Pour Spring Security
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }

    @Override
    public UserDetailsService userDetailsService() {
        return null;
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id " + id));
    }

    // Récupérer un étudiant minimal
    public StudentDTO getStudentById(Long id) {
        User student = findById(id);
        return new StudentDTO(
                student.getId(),
                student.getEmail(),
                student.getClasses() != null ? student.getClasses() : ""
        );
    }

    // Récupérer un enseignant minimal
    public TeacherDTO getTeacherById(Long id) {
        User teacher = findById(id);
        // Toujours renvoyer une List<String>, jamais null
        List<String> dispo = teacher.getDisponibilite() != null ? teacher.getDisponibilite() : new ArrayList<>();

        return new TeacherDTO(
                teacher.getId(),
                teacher.getEmail(),
                teacher.getClasses() != null ? teacher.getClasses() : "",
                dispo
        );
    }
    // ✅ Récupérer tous les étudiants
    public List<StudentDTO> getAllStudents() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.ETUDIANT) // filtrage par rôle
                .map(student -> new StudentDTO(
                        student.getId(),
                        student.getEmail(),
                        student.getClasses()
                ))
                .toList();
    }

    // ✅ Récupérer tous les enseignants
    public List<TeacherDTO> getAllTeachers() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.ENSEIGNANT) // filtrage par rôle
                .map(teacher -> new TeacherDTO(
                        teacher.getId(),
                        teacher.getEmail(),
                        teacher.getClasses(),
                        teacher.getDisponibilite()
                ))
                .toList();
    }



    // Méthode pour récupérer tous les étudiants d’une classe
    public List<StudentDTO> getStudentsByClasse(String classe) {
        return userRepository.findByRoleAndClasses(Role.ETUDIANT, classe)
                .stream()
                .map(user -> new StudentDTO(user.getId(), user.getEmail(), user.getClasses()))
                .collect(Collectors.toList());
    }

}
