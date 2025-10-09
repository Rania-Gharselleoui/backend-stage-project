package com.example.springmicrotwo.DTO;

import java.time.LocalDateTime;

public class OccupationRequestDTO {
    private String name;
    private Long salleId;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;

    // getters et setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getSalleId() { return salleId; }
    public void setSalleId(Long salleId) { this.salleId = salleId; }

    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }

    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
}