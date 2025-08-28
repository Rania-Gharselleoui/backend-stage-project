package com.example.springmicrotwo;

import com.example.springmicrotwo.DTO.StudentDTO;
import com.example.springmicrotwo.DTO.TeacherDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "user-service",
        url = "${ms1.url}"
)
public interface UserClient {
    // Appel des endpoints internes sans JWT
    @GetMapping("/api/internal/users/{id}")
    StudentDTO getStudent(@PathVariable("id") Long id);

    @GetMapping("/api/internal/users/{id}")
    TeacherDTO getTeacher(@PathVariable("id") Long id);
}
