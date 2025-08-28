package com.example.backendspring.service;

import com.example.backendspring.dto.JwtAuthentificationResponse;
import com.example.backendspring.dto.SignUpRequest;
import com.example.backendspring.dto.SigninRequest;
import com.example.backendspring.entities.Role;
import com.example.backendspring.entities.User;
import com.example.backendspring.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.antlr.v4.runtime.Token;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service

public class AuthentificationServiceImpl implements AuthentificationService {
    @Autowired

    private  UserRepository userRepository;
    @Autowired
    private  PasswordEncoder passwordEncoder;
    @Autowired
    private  AuthenticationManager authenticationManager;
    @Autowired
    private  JWTService jwtService;
    @Override

    public User createUser(SignUpRequest request) {
        Role role;

        if (request.isAdmin()) {
            role = Role.ADMIN;
        } else if (request.isEnseignant()) {
            role = Role.ENSEIGNANT;
        } else {
            role = Role.ETUDIANT;
        }

        User user = new User();
        user.setFirstname(request.getFirstname());
        user.setLastname(request.getLastname());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        return userRepository.save(user);
    }


    @Override
    public JwtAuthentificationResponse signin(SigninRequest request) {
        // Authentification via Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = (User) authentication.getPrincipal();

        // Génération des tokens
        Map<String, Object> extraClaims = new HashMap<>();
        String jwtToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(extraClaims, user);

        return new JwtAuthentificationResponse(jwtToken, refreshToken);
    }
}

