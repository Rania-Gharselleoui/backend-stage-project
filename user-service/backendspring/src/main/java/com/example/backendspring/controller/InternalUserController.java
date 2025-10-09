package com.example.backendspring.controller;

import com.example.backendspring.dto.StudentDTO;
import com.example.backendspring.dto.TeacherDTO;
import com.example.backendspring.entities.User;
import com.example.backendspring.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/internal/users")
@RequiredArgsConstructor
public class InternalUserController {

    private final UserService userService;

    @GetMapping("/students")
    public List<StudentDTO> getStudentsByIds(@RequestParam List<Long> ids) {
        return ids.stream()
                .map(userService::getStudentById) // retourne déjà un StudentDTO
                .collect(Collectors.toList());
    }

    @GetMapping("/teachers")
    public List<TeacherDTO> getTeachersByIds(@RequestParam List<Long> ids) {
        return ids.stream()
                .map(userService::getTeacherById) // retourne déjà un TeacherDTO
                .collect(Collectors.toList());
    }
    // 2️⃣ Récupération de tous les étudiants
    @GetMapping("/students/all")
    public List<StudentDTO> getAllStudents() {
        return userService.getAllStudents();
    }

    // 3️⃣ Récupération de tous les enseignants
    @GetMapping("/teachers/all")
    public List<TeacherDTO> getAllTeachers() {
        return userService.getAllTeachers();
    }
    @GetMapping("/students/byClasse")
    public List<StudentDTO> getStudentsByClasse(@RequestParam String classe) {
        return userService.getStudentsByClasse(classe);
    }

}

