package com.example.springmicrotwo.repositories;

import com.example.springmicrotwo.entities.Salle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SalleRepository extends JpaRepository<Salle, Long> {
    Optional<Salle> findByNameIgnoreCase(String name);





    @Query("SELECT s FROM Salle s WHERE s NOT IN (" +
            "SELECT o.salle FROM Occupation o " +
            "WHERE o.salle IS NOT NULL " +
            "AND o.dateDebut < :dateFin " +
            "AND o.dateFin > :dateDebut)")
    List<Salle> findSallesDisponibles(LocalDateTime dateDebut, LocalDateTime dateFin);

}