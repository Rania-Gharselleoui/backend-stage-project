package com.example.springthree.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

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
    List<Long> occupationIds = new ArrayList<>();






}
