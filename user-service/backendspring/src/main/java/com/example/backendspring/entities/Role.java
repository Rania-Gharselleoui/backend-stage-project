package com.example.backendspring.entities;

import org.springframework.security.core.GrantedAuthority;

public enum Role implements GrantedAuthority {
    ENSEIGNANT,
    ADMIN,
    ETUDIANT;

    @Override
    public String getAuthority() {
        return "ROLE_" + name();
    }
}