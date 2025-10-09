package com.example.springmicrotwo.DTO;

import java.util.List;

public record TeacherDTO(
        Long id,

        String email,

        String classe ,
        List<String> disponibilite

) {}
