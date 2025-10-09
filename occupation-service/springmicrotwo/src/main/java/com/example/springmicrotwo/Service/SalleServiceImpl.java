package com.example.springmicrotwo.Service;

import com.example.springmicrotwo.entities.Salle;
import com.example.springmicrotwo.repositories.SalleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
@Service

public class SalleServiceImpl implements SalleService {
    @Autowired
    private SalleRepository salleRepository;
    public Salle addSalle(Salle salle) {
        return salleRepository.save(salle);
    }

    // Récupérer toutes les salles
    @Override
    public List<Salle> getAllSalles() {
        return salleRepository.findAll();
    }

    // Récupérer une salle par ID (optionnel)
    @Override
    public Salle getSalleById(Long id) {
        return salleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salle introuvable"));
    }




    public List<Salle> getSallesDisponibles(LocalDateTime dateDebut, LocalDateTime dateFin) {
        return salleRepository.findSallesDisponibles(dateDebut, dateFin);
    }



}
