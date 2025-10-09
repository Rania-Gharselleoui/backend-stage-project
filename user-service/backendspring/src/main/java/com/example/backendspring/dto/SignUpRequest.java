package com.example.backendspring.dto;

import com.example.backendspring.entities.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignUpRequest {

   private String lastname;
   private String firstname;
   private String email;
   private String password;

   // Champs spécifiques selon le rôle
   private List<String> disponibilite;   // pour enseignant
   private List<String> classes;         // enseignant = plusieurs, étudiant = une seule

   private Role role;

   // Getters et setters explicites si besoin (avec Lombok @Data c'est optionnel)
   public String getLastname() { return lastname; }
   public void setLastname(String lastname) { this.lastname = lastname; }

   public String getFirstname() { return firstname; }
   public void setFirstname(String firstname) { this.firstname = firstname; }

   public String getEmail() { return email; }
   public void setEmail(String email) { this.email = email; }

   public String getPassword() { return password; }
   public void setPassword(String password) { this.password = password; }

   public List<String> getDisponibilite() { return disponibilite; }
   public void setDisponibilite(List<String> disponibilite) { this.disponibilite = disponibilite; }

   public List<String> getClasses() { return classes; }
   public void setClasses(List<String> classes) { this.classes = classes; }

   public Role getRole() { return role; }
   public void setRole(Role role) { this.role = role; }
}


