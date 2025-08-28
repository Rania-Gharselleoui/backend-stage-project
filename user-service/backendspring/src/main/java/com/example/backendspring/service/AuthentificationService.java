package com.example.backendspring.service;

import com.example.backendspring.dto.JwtAuthentificationResponse;
import com.example.backendspring.dto.SignUpRequest;
import com.example.backendspring.dto.SigninRequest;
import com.example.backendspring.entities.User;

public interface AuthentificationService {
    User createUser(SignUpRequest request);
    JwtAuthentificationResponse signin(SigninRequest signinRequest);

}
