package com.example.springmicrotwo.Controller;

import com.example.springmicrotwo.Service.SalleService;
import com.example.springmicrotwo.entities.Salle;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/salles")
@RequiredArgsConstructor

public class SalleController {
    @Autowired
    private SalleService salleService;
    @PostMapping("/addsalle")
    public Salle addSalle(@RequestBody Salle salle) {

        return salleService.addSalle(salle);
    }


    @GetMapping("/allsalle")
    public List<Salle> getAllSalles() {
        return salleService.getAllSalles();
    }

    // Récupérer une salle par son ID
    @GetMapping("/{id}")
    public Salle getSalleById(@PathVariable Long id) {
        return salleService.getSalleById(id);
    }


    // ✅ Récupérer les salles disponibles pour une période
    @GetMapping("/disponibles")
    public ResponseEntity<List<Salle>> getSallesDisponibles(
            @RequestParam LocalDateTime dateDebut,
            @RequestParam LocalDateTime dateFin
    ) {
        List<Salle> sallesDisponibles = salleService.getSallesDisponibles(dateDebut, dateFin);
        return ResponseEntity.ok(sallesDisponibles);
    }




}
