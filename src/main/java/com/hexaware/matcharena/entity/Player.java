package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;

/**
 * Entity representing a Player in the Match Arena system.
 */
public class Player {

    private int playerId;
    private String username;
    private String email;
    private int skillRating = 1000;
    private int wins = 0;
    private int losses = 0;
    private String status; // ONLINE, OFFLINE, IN_MATCH
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // No-arg constructor
    public Player() {
        this.skillRating = 1000;
        this.wins = 0;
        this.losses = 0;
    }

    // All-args constructor
    public Player(int playerId, String username, String email, int skillRating,
                  int wins, int losses, String status,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.playerId = playerId;
        this.username = username;
        this.email = email;
        this.skillRating = skillRating;
        this.wins = wins;
        this.losses = losses;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getSkillRating() {
        return skillRating;
    }

    public void setSkillRating(int skillRating) {
        this.skillRating = skillRating;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Player{" +
                "playerId=" + playerId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", skillRating=" + skillRating +
                ", wins=" + wins +
                ", losses=" + losses +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
