package com.example.backendspring.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;







@Entity
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    String firstname;
    String lastname;
    String email;
    String password;

    @Enumerated(EnumType.STRING)
    Role role;

    @ElementCollection
    List<String> disponibilite;

    String classes;

    // Constructeur par défaut
    public User() {}

    // Constructeur complet corrigé
    public User(Long id, String firstname, String lastname, String email, String password,
                Role role, List<String> disponibilite, String classes) {
        this.id = id;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.password = password;
        this.role = role;
        this.disponibilite = disponibilite;
        this.classes = classes;
    }

    // Builder
    public static UserBuilder builder() {
        return new UserBuilder();
    }



    public static class UserBuilder {
        private Long id;
        private String firstname;
        private String lastname;
        private String email;
        private String password;
        private Role role;
        private List<String> disponibilite;
        private String classes;

        public UserBuilder id(Long id) { this.id = id; return this; }
        public UserBuilder firstname(String firstname) { this.firstname = firstname; return this; }
        public UserBuilder lastname(String lastname) { this.lastname = lastname; return this; }
        public UserBuilder email(String email) { this.email = email; return this; }
        public UserBuilder password(String password) { this.password = password; return this; }
        public UserBuilder role(Role role) { this.role = role; return this; }
        public UserBuilder disponibilite(List<String> disponibilite) { this.disponibilite = disponibilite; return this; }
        public UserBuilder classes(String classes) { this.classes = classes; return this; }

        public User build() {
            return new User(id, firstname, lastname, email, password, role, disponibilite, classes);
        }
    }

    // UserDetails methods
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getUsername() { return email; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }

    // Getters et setters explicites pour les nouveaux champs
    public List<String> getDisponibilite() { return disponibilite; }
    public void setDisponibilite(List<String> disponibilite) { this.disponibilite = disponibilite; }

    public String getClasses() {
        return classes;
    }

    public void setClasses(String classes) {
        this.classes = classes;
    }

}



