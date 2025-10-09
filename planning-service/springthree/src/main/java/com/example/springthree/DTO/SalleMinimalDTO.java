package com.example.springthree.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)

public record SalleMinimalDTO(
        Long id,
        String name,
        Integer capacity

) {}