package com.example.springthree.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)

public class Planning {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    LocalDate dateDebut;
     LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    Status statusPlaning;




    @ElementCollection
    @CollectionTable(
            name = "planning_occupation_ids",  // table de jointure
            joinColumns = @JoinColumn(name = "planning_id") // FK vers Planning
    )
    @Column(name = "occupation_id")
    @OnDelete(action = OnDeleteAction.CASCADE) // 🔥 supprime automatiquement les lignes liées
    List<Long> occupationIds = new ArrayList<>();

    // === Getters ===
    public Long getId() {
        return id;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public Status getStatusPlaning() {
        return statusPlaning;
    }

    public List<Long> getOccupationIds() {
        return occupationIds;
    }

    // === Setters ===
    public void setId(Long id) {
        this.id = id;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public void setStatusPlaning(Status statusPlaning) {
        this.statusPlaning = statusPlaning;
    }

    public void setOccupationIds(List<Long> occupationIds) {
        this.occupationIds = occupationIds;
    }






}
