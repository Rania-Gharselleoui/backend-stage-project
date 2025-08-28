package com.example.springmicrotwo.DTO;

import com.example.springmicrotwo.entities.TypeSalle;

// dto/SalleMinimalDTO.java
public record SalleMinimalDTO(Long id
        , String nomsalle,
                              Integer capacity,

                              TypeSalle typeSalle) {}
