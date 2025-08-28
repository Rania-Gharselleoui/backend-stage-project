package com.example.backendspring.service;

import com.example.backendspring.entities.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Map;

public interface JWTService {


    boolean isTokenValid(String token, UserDetails userDetails);

    String extractUsername(String token);

    String generateToken(UserDetails userDetails);

    boolean validateToken(String token , UserDetails userDetails);

    String generateRefreshToken(Map< String , Object> extraClaims , UserDetails userDetails);

}
