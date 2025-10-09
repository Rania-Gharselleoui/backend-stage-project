package com.example.springmicrotwo.Service;

import com.example.springmicrotwo.entities.Salle;

import java.time.LocalDateTime;
import java.util.List;

public interface SalleService {
    Salle addSalle(Salle salle);
    public Salle getSalleById(Long id);
    public List<Salle> getAllSalles();
    List<Salle> getSallesDisponibles(LocalDateTime dateDebut, LocalDateTime dateFin);


}
