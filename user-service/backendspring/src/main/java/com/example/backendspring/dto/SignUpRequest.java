package com.example.backendspring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor


public class SignUpRequest {

   private String lastname;
   private String firstname;
   private String email;
   private String password;
   private boolean isEnseignant; // true pour ENSEIGNAT
   private boolean isAdmin;      // true pour ADMIN
   // Si les deux false → ETUDIANT
   public boolean isEnseignant() {
      return isEnseignant;
   }

   public boolean isAdmin() {
      return isAdmin;
   }


   public String getLastname() { return lastname; }
   public void setLastname(String lastname) { this.lastname = lastname; }

   public String getFirstname() { return firstname; }
   public void setFirstname(String firstname) { this.firstname = firstname; }

   public String getEmail() { return email; }
   public void setEmail(String email) { this.email = email; }

   public String getPassword() { return password; }
   public void setPassword(String password) { this.password = password; }
}
