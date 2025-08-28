package com.example.backendspring.service;

import com.example.backendspring.entities.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService {
    UserDetailsService userDetailsService(); // Garder seulement cette méthode

    User findById(Long id);
}
