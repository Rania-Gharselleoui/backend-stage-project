package com.example.backendspring.dto;


import lombok.Data;

@Data

public class JwtAuthentificationResponse {
    private String token;
    private String refreshToken;

    // Constructeur privé
   public JwtAuthentificationResponse(String token, String refreshToken) {
        this.token = token;
        this.refreshToken = refreshToken;
    }

    // Méthode builder() statique
    public static Builder builder() {
        return new Builder();
    }

    // Classe Builder interne
    public static class Builder {
        private String token;
        private String refreshToken;

        public Builder token(String token) {
            this.token = token;
            return this;
        }

        public Builder refreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
            return this;
        }

        public JwtAuthentificationResponse build() {
            return new JwtAuthentificationResponse(token, refreshToken);
        }
    }

    // Getters (les setters peuvent être supprimés si vous utilisez uniquement le Builder)
    public String getToken() {
        return token;
    }

    public String getRefreshToken() {
        return refreshToken;
    }
}
