package com.example.springmicrotwo.repositories;

import com.example.springmicrotwo.entities.Salle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SalleRepository extends JpaRepository<Salle, Long> {
    Optional<Salle> findByNameIgnoreCase(String name);
}