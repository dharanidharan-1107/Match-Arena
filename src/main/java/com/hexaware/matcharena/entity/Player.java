package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Entity representing a Player in the Match Arena system.
 * Enforces encapsulation, field validation, and player-level domain rules
 * without any database access.
 */
public class Player implements Validatable {

    public static final int MIN_SKILL_RATING = 0;
    public static final int MAX_SKILL_RATING = 5000;
    public static final int DEFAULT_SKILL_RATING = 1000;
    public static final Set<String> VALID_STATUSES = Set.of("ONLINE", "OFFLINE", "IN_MATCH", "BANNED");

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_.-]{3,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private int playerId;
    private String username;
    private String email;
    private String region = "GLOBAL";
    private int skillRating = DEFAULT_SKILL_RATING;
    private int wins = 0;
    private int losses = 0;
    private String status = "ONLINE"; // ONLINE, OFFLINE, IN_MATCH, BANNED
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // No-arg constructor
    public Player() {
        this.region = "GLOBAL";
        this.skillRating = DEFAULT_SKILL_RATING;
        this.wins = 0;
        this.losses = 0;
        this.status = "ONLINE";
    }

    // 9-arg constructor (backwards compatible)
    public Player(int playerId, String username, String email, int skillRating,
                  int wins, int losses, String status,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(playerId, username, email, "GLOBAL", skillRating, wins, losses, status, createdAt, updatedAt);
    }

    // Full parameterised constructor delegating to setters for validation
    public Player(int playerId, String username, String email, String region,
                  int skillRating, int wins, int losses, String status,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        setPlayerId(playerId);
        setUsername(username);
        setEmail(email);
        setRegion(region);
        setSkillRating(skillRating);
        setWins(wins);
        setLosses(losses);
        setStatus(status);
        setCreatedAt(createdAt);
        setUpdatedAt(updatedAt);
    }

    // Domain behaviour methods
    public boolean isEligibleToQueue() {
        return "ONLINE".equals(status);
    }

    public void recordWin(int ratingGain) {
        if (ratingGain < 0) {
            throw new IllegalArgumentException("Rating gain cannot be negative: " + ratingGain);
        }
        this.wins++;
        this.skillRating = Math.min(MAX_SKILL_RATING, this.skillRating + ratingGain);
        this.updatedAt = LocalDateTime.now();
    }

    public void recordLoss(int ratingLoss) {
        if (ratingLoss < 0) {
            throw new IllegalArgumentException("Rating loss cannot be negative: " + ratingLoss);
        }
        this.losses++;
        this.skillRating = Math.max(MIN_SKILL_RATING, this.skillRating - ratingLoss);
        this.updatedAt = LocalDateTime.now();
    }

    public double getWinRate() {
        int totalMatches = wins + losses;
        if (totalMatches == 0) {
            return 0.0;
        }
        return Math.round((wins * 10000.0) / totalMatches) / 100.0;
    }

    @Override
    public void validate() {
        setPlayerId(this.playerId);
        setUsername(this.username);
        setEmail(this.email);
        setRegion(this.region);
        setSkillRating(this.skillRating);
        setWins(this.wins);
        setLosses(this.losses);
        setStatus(this.status);
    }

    // Getters and Setters
    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        if (playerId < 0) {
            throw new IllegalArgumentException("Player ID cannot be negative: " + playerId);
        }
        this.playerId = playerId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || !USERNAME_PATTERN.matcher(username.trim()).matches()) {
            throw new IllegalArgumentException(
                    "Username must be 3-50 characters (letters, digits, '_', '.', '-'): " + username);
        }
        this.username = username.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().length() > 100 || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Invalid email address: " + email);
        }
        this.email = email.trim();
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        if (region == null || region.trim().isEmpty() || region.trim().length() > 20) {
            throw new IllegalArgumentException("Region must be a non-empty string up to 20 characters: " + region);
        }
        this.region = region.trim().toUpperCase();
    }

    public int getSkillRating() {
        return skillRating;
    }

    public void setSkillRating(int skillRating) {
        if (skillRating < MIN_SKILL_RATING || skillRating > MAX_SKILL_RATING) {
            throw new IllegalArgumentException(
                    "Skill rating must be between " + MIN_SKILL_RATING + " and " + MAX_SKILL_RATING + ": " + skillRating);
        }
        this.skillRating = skillRating;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        if (wins < 0) {
            throw new IllegalArgumentException("Wins cannot be negative: " + wins);
        }
        this.wins = wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        if (losses < 0) {
            throw new IllegalArgumentException("Losses cannot be negative: " + losses);
        }
        this.losses = losses;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null) {
            throw new IllegalArgumentException("Player status cannot be null");
        }
        String normalized = status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException(
                    "Invalid player status '" + status + "'. Allowed: " + VALID_STATUSES);
        }
        this.status = normalized;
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
        if (updatedAt != null && createdAt != null && updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("updatedAt cannot be before createdAt");
        }
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Player{" +
                "playerId=" + playerId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", region='" + region + '\'' +
                ", skillRating=" + skillRating +
                ", wins=" + wins +
                ", losses=" + losses +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
