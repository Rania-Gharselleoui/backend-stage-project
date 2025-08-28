package com.example.springmicrotwo.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)



public class Salle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long idsalle;
    String bloc;

    @Column(name = "name")

    String name;
    Integer capacity;
    @Column(length = 20)
    @Enumerated(EnumType.STRING)
    TypeSalle typeSalle;
    // Getter et Setter pour idsalle
    public long getIdsalle() {
        return idsalle;
    }

    public void setIdsalle(long idsalle) {
        this.idsalle = idsalle;
    }

    // Getter et Setter pour bloc
    public String getBloc() {
        return bloc;
    }

    public void setBloc(String bloc) {
        this.bloc = bloc;
    }

    // Getter et Setter pour nomsalle
    public String  getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Getter et Setter pour capacity
    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    // Getter et Setter pour typeSalle
    public TypeSalle getTypeSalle() {
        return typeSalle;
    }

    public void setTypeSalle(TypeSalle typeSalle) {
        this.typeSalle = typeSalle;
    }



}
