package com.example.springmicrotwo;

import com.example.springmicrotwo.DTO.StudentDTO;
import com.example.springmicrotwo.DTO.TeacherDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "user-service",
        url = "${ms1.url}"
)
public interface UserClient {
    /// Pour plusieurs étudiants
    @GetMapping("/api/internal/users/students")
    List<StudentDTO> getStudentsByIds(@RequestParam List<Long> ids);

    // Pour plusieurs enseignants
    @GetMapping("/api/internal/users/teachers")
    List<TeacherDTO> getTeachersByIds(@RequestParam List<Long> ids);

    // Nouvelle méthode : récupérer tous les étudiants d'une classe
    @GetMapping("/api/internal/users/students/byClasse")
    List<StudentDTO> getStudentsByClasse(@RequestParam String classe);
}

