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

    // Getter et Setter pour id
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    // Getter et Setter pour dateDebut
    public LocalDate getDateDebut() {
        return dateDebut;
    }
    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    // Getter et Setter pour dateFin
    public LocalDate getDateFin() {
        return dateFin;
    }
    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    // Getter et Setter pour StatusPlanning
    public Status getStatusPlanning() {
        return StatusPlanning;
    }
    public void setStatusPlanning(Status StatusPlanning) {
        this.StatusPlanning = StatusPlanning;
    }

    // Getter et Setter pour occupationIds
    public List<Long> getOccupationIds() {
        return occupationIds;
    }
    public void setOccupationIds(List<Long> occupationIds) {
        this.occupationIds = occupationIds;
    }

    // Getter et Setter pour occupations
    public List<OccupationDTO> getOccupations() {
        return occupations;
    }
    public void setOccupations(List<OccupationDTO> occupations) {
        this.occupations = occupations;
    }


}
