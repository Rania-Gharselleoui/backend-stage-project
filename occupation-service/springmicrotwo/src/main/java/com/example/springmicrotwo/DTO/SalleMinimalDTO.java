package com.example.springmicrotwo.DTO;

import com.example.springmicrotwo.entities.TypeSalle;
import com.fasterxml.jackson.annotation.JsonProperty;

public record SalleMinimalDTO(
        Long id,
         String name,
        Integer capacity,
        TypeSalle typeSalle
) {}

