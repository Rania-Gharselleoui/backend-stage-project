package com.example.springmicrotwo.Controller;

import com.example.springmicrotwo.Service.SalleService;
import com.example.springmicrotwo.entities.Salle;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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



}
