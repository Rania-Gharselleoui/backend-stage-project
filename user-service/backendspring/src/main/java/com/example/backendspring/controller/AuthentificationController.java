package com.example.backendspring.controller;

import com.example.backendspring.dto.JwtAuthentificationResponse;
import com.example.backendspring.dto.SignUpRequest;
import com.example.backendspring.dto.SigninRequest;
import com.example.backendspring.entities.User;
import com.example.backendspring.service.AuthentificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api/v1/auth")
public class AuthentificationController {
    @Autowired
    private AuthentificationService authentificationService;

    @PostMapping("/signup")
    public ResponseEntity<User> signup(@RequestBody SignUpRequest request) {
        User createdUser = authentificationService.createUser(request);
        return ResponseEntity.ok(createdUser);
    }

    @PostMapping("/signin")
    public ResponseEntity<JwtAuthentificationResponse> signin(@RequestBody SigninRequest request) {
        JwtAuthentificationResponse response = authentificationService.signin(request);
        return ResponseEntity.ok(response);
    }
}