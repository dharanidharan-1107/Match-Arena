package com.hexaware.matcharena.entity;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Entity representing a Match in the Match Arena system.
 * Enforces match lifecycle transitions and time-order invariants.
 */
public class Match implements Validatable {

    public static final Set<String> VALID_MATCH_TYPES = Set.of("RANKED", "CASUAL");
    public static final Set<String> VALID_STATUSES = Set.of("PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED");

    private int matchId;
    private String matchType = "RANKED"; // RANKED, CASUAL
    private String region = "GLOBAL";
    private String status = "PENDING"; // PENDING, IN_PROGRESS, COMPLETED, CANCELLED
    private LocalDateTime startTime;
    private LocalDateTime endTime; // Nullable
    private LocalDateTime createdAt;

    // No-arg constructor
    public Match() {
        this.matchType = "RANKED";
        this.region = "GLOBAL";
        this.status = "PENDING";
    }

    // 6-arg constructor (backwards compatible)
    public Match(int matchId, String matchType, String status,
                 LocalDateTime startTime, LocalDateTime endTime, LocalDateTime createdAt) {
        this(matchId, matchType, "GLOBAL", status, startTime, endTime, createdAt);
    }

    // Full parameterised constructor delegating to setters
    public Match(int matchId, String matchType, String region, String status,
                 LocalDateTime startTime, LocalDateTime endTime, LocalDateTime createdAt) {
        setMatchId(matchId);
        setMatchType(matchType);
        setRegion(region);
        setStatus(status);
        setStartTime(startTime);
        setEndTime(endTime);
        setCreatedAt(createdAt);
    }

    // Domain behaviour methods
    public void startMatch() {
        if (!"PENDING".equals(status)) {
            throw new IllegalStateException("Only PENDING matches can be started. Current status: " + status);
        }
        if (this.startTime == null) {
            this.startTime = LocalDateTime.now();
        }
        this.status = "IN_PROGRESS";
    }

    public void completeMatch(LocalDateTime completedAt) {
        if (!"IN_PROGRESS".equals(status)) {
            throw new IllegalStateException("Only IN_PROGRESS matches can be completed. Current status: " + status);
        }
        LocalDateTime resolvedEnd = (completedAt != null) ? completedAt : LocalDateTime.now();
        setEndTime(resolvedEnd);
        this.status = "COMPLETED";
    }

    public void cancelMatch() {
        if ("COMPLETED".equals(status)) {
            throw new IllegalStateException("Cannot cancel an already COMPLETED match");
        }
        this.status = "CANCELLED";
    }

    public long getDurationSeconds() {
        if (startTime == null || endTime == null) {
            return 0L;
        }
        return Math.max(0L, Duration.between(startTime, endTime).getSeconds());
    }

    @Override
    public void validate() {
        setMatchId(this.matchId);
        setMatchType(this.matchType);
        setRegion(this.region);
        setStatus(this.status);
        setStartTime(this.startTime);
        setEndTime(this.endTime);
    }

    // Getters and Setters
    public int getMatchId() {
        return matchId;
    }

    public void setMatchId(int matchId) {
        if (matchId < 0) {
            throw new IllegalArgumentException("Match ID cannot be negative: " + matchId);
        }
        this.matchId = matchId;
    }

    public String getMatchType() {
        return matchType;
    }

    public void setMatchType(String matchType) {
        if (matchType == null) {
            throw new IllegalArgumentException("Match type cannot be null");
        }
        String normalized = matchType.trim().toUpperCase();
        if (!VALID_MATCH_TYPES.contains(normalized)) {
            throw new IllegalArgumentException("Invalid match type '" + matchType + "'. Allowed: " + VALID_MATCH_TYPES);
        }
        this.matchType = normalized;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null) {
            throw new IllegalArgumentException("Match status cannot be null");
        }
        String normalized = status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Invalid match status '" + status + "'. Allowed: " + VALID_STATUSES);
        }
        this.status = normalized;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        if (startTime != null && endTime != null && endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("startTime cannot be after endTime");
        }
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        if (endTime != null && startTime != null && endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("endTime cannot be before startTime");
        }
        this.endTime = endTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Match{" +
                "matchId=" + matchId +
                ", matchType='" + matchType + '\'' +
                ", region='" + region + '\'' +
                ", status='" + status + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", createdAt=" + createdAt +
                '}';
    }
}
