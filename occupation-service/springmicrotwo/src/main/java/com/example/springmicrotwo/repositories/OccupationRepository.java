package com.example.springmicrotwo.repositories;

import com.example.springmicrotwo.entities.Occupation;
import com.example.springmicrotwo.entities.Salle;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface OccupationRepository extends JpaRepository<Occupation, Long> {

    // Vérifier un chevauchement de réservation pour une salle donnée
    @Query("""
        select case when count(o) > 0 then true else false end
        from Occupation o
        where o.salle.idsalle = :salleId
          and o.dateDebut < :dateFin
          and o.dateFin   > :dateDebut
    """)
    boolean existsOverlap(Long salleId, LocalDateTime dateDebut, LocalDateTime dateFin);


    // Récupérer les occupations d’une salle par ordre chronologique
    List<Occupation> findBySalleIdsalleOrderByDateDebutAsc(Long idsalle);

    @Query("SELECT o FROM Occupation o WHERE o.dateDebut >= :start AND o.dateFin <= :end")
    List<Occupation> findByDateRange(@Param("start") LocalDateTime start,
                                     @Param("end") LocalDateTime end);
    ;


    List<Occupation> findBySalleAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Salle salle,
            LocalDateTime dateFin,
            LocalDateTime dateDebut
    );


    List<Occupation> findBySalleIsNull();
}