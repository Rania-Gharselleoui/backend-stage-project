package com.example.springthree.DTO;

import com.example.springthree.entities.Status;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data

public class PlanningResponseDTO {
    private Long id;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Status StatusPlanning;
    private List<Long> occupationIds;
    private List<OccupationDTO> occupations;


}
