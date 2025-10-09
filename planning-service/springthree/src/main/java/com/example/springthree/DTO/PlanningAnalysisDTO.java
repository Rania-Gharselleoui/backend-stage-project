package com.example.springthree.DTO;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

public class PlanningAnalysisDTO {

    private PlanningDetail planning;
    private Statistiques statistiques;
    private Alertes alertes;

    public PlanningAnalysisDTO() {
        this.planning = new PlanningDetail();
        this.statistiques = new Statistiques();
        this.alertes = new Alertes();
    }

    // ===== Getters & Setters =====
    public PlanningDetail getPlanning() {
        return planning;
    }

    public void setPlanning(PlanningDetail planning) {
        this.planning = planning;
    }

    public Statistiques getStatistiques() {
        return statistiques;
    }

    public void setStatistiques(Statistiques statistiques) {
        this.statistiques = statistiques;
    }

    public Alertes getAlertes() {
        return alertes;
    }

    public void setAlertes(Alertes alertes) {
        this.alertes = alertes;
    }

    // ===== Inner Classes =====
    public static class PlanningDetail {
        private List<String> conflits = new ArrayList<>();
        private List<String> suggestions = new ArrayList<>();
        private String suggestionFinale;

        public List<String> getConflits() {
            return conflits;
        }

        public void setConflits(List<String> conflits) {
            this.conflits = conflits;
        }

        public List<String> getSuggestions() {
            return suggestions;
        }

        public void setSuggestions(List<String> suggestions) {
            this.suggestions = suggestions;
        }

        public String getSuggestionFinale() {
            return suggestionFinale;
        }

        public void setSuggestionFinale(String suggestionFinale) {
            this.suggestionFinale = suggestionFinale;
        }
    }

    public static class Statistiques {
        private int totalCours;
        private int totalExamens;
        private double tauxOccupationSalles;

        public int getTotalCours() {
            return totalCours;
        }

        public void setTotalCours(int totalCours) {
            this.totalCours = totalCours;
        }

        public int getTotalExamens() {
            return totalExamens;
        }

        public void setTotalExamens(int totalExamens) {
            this.totalExamens = totalExamens;
        }

        public double getTauxOccupationSalles() {
            return tauxOccupationSalles;
        }

        public void setTauxOccupationSalles(double tauxOccupationSalles) {
            this.tauxOccupationSalles = tauxOccupationSalles;
        }
    }

    public static class Alertes {
        private List<String> anomalies = new ArrayList<>();
        private List<String> userWarnings = new ArrayList<>();
        private List<String> recommendations = new ArrayList<>();

        public List<String> getAnomalies() {
            return anomalies;
        }

        public void setAnomalies(List<String> anomalies) {
            this.anomalies = anomalies;
        }

        public List<String> getUserWarnings() {
            return userWarnings;
        }

        public void setUserWarnings(List<String> userWarnings) {
            this.userWarnings = userWarnings;
        }

        public List<String> getRecommendations() {
            return recommendations;
        }

        public void setRecommendations(List<String> recommendations) {
            this.recommendations = recommendations;
        }
    }
}