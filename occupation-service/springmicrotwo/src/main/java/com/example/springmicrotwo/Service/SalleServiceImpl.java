package com.example.springmicrotwo.Service;

import com.example.springmicrotwo.entities.Salle;
import com.example.springmicrotwo.repositories.SalleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service

public class SalleServiceImpl implements SalleService {
    @Autowired
    private SalleRepository salleRepository;
    public Salle addSalle(Salle salle) {
        return salleRepository.save(salle);
    }



}
