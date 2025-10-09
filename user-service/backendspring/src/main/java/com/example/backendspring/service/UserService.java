package com.example.backendspring.service;

import com.example.backendspring.dto.StudentDTO;
import com.example.backendspring.dto.TeacherDTO;
import com.example.backendspring.entities.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface UserService {
    UserDetailsService userDetailsService(); // Garder seulement cette méthode

    User findById(Long id);

    StudentDTO getStudentById(Long id);
    TeacherDTO getTeacherById(Long id);
    List<TeacherDTO> getAllTeachers();
    List<StudentDTO> getAllStudents();
    List<StudentDTO> getStudentsByClasse(String classe);


}
