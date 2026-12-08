package com.hexaware.matcharena.entity;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Entity representing an entry in the Matchmaking Queue.
 * Encapsulates queue state transitions, wait-time calculation, and validation rules.
 */
public class MatchmakingQueue implements Validatable {

    public static final Set<String> VALID_STATUSES = Set.of("WAITING", "MATCHED", "CANCELLED", "EXPIRED");
    public static final Set<String> VALID_MODES = Set.of("RANKED", "CASUAL");

    private int queueId;
    private int playerId;
    private String region = "GLOBAL";
    private int skillRating = Player.DEFAULT_SKILL_RATING;
    private LocalDateTime queueStartTime;
    private String status = "WAITING"; // WAITING, MATCHED, CANCELLED, EXPIRED
    private String preferredMode = "RANKED"; // RANKED, CASUAL

    // No-arg constructor
    public MatchmakingQueue() {
        this.region = "GLOBAL";
        this.skillRating = Player.DEFAULT_SKILL_RATING;
        this.status = "WAITING";
        this.preferredMode = "RANKED";
    }

    // 6-arg constructor (backwards compatible)
    public MatchmakingQueue(int queueId, int playerId, int skillRating,
                            LocalDateTime queueStartTime, String status, String preferredMode) {
        this(queueId, playerId, "GLOBAL", skillRating, queueStartTime, status, preferredMode);
    }

    // Full parameterised constructor delegating to setters
    public MatchmakingQueue(int queueId, int playerId, String region, int skillRating,
                            LocalDateTime queueStartTime, String status, String preferredMode) {
        setQueueId(queueId);
        setPlayerId(playerId);
        setRegion(region);
        setSkillRating(skillRating);
        setQueueStartTime(queueStartTime);
        setStatus(status);
        setPreferredMode(preferredMode);
    }

    // Domain behaviour methods
    public long getWaitSeconds(LocalDateTime now) {
        if (queueStartTime == null || now == null) {
            return 0L;
        }
        return Math.max(0L, Duration.between(queueStartTime, now).getSeconds());
    }

    public boolean isWaiting() {
        return "WAITING".equals(status);
    }

    public void markMatched() {
        if (!isWaiting()) {
            throw new IllegalStateException("Only WAITING queue entries can be matched. Current status: " + status);
        }
        this.status = "MATCHED";
    }

    public void cancel() {
        if (!isWaiting()) {
            throw new IllegalStateException("Only WAITING queue entries can be cancelled. Current status: " + status);
        }
        this.status = "CANCELLED";
    }

    @Override
    public void validate() {
        setQueueId(this.queueId);
        setPlayerId(this.playerId);
        setRegion(this.region);
        setSkillRating(this.skillRating);
        if (this.queueStartTime == null) {
            throw new IllegalArgumentException("queueStartTime cannot be null");
        }
        setStatus(this.status);
        setPreferredMode(this.preferredMode);
    }

    // Getters and Setters
    public int getQueueId() {
        return queueId;
    }

    public void setQueueId(int queueId) {
        if (queueId < 0) {
            throw new IllegalArgumentException("Queue ID cannot be negative: " + queueId);
        }
        this.queueId = queueId;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        if (playerId <= 0) {
            throw new IllegalArgumentException("Player ID must be positive: " + playerId);
        }
        this.playerId = playerId;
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
        if (skillRating < Player.MIN_SKILL_RATING || skillRating > Player.MAX_SKILL_RATING) {
            throw new IllegalArgumentException(
                    "Skill rating must be between " + Player.MIN_SKILL_RATING + " and " + Player.MAX_SKILL_RATING + ": " + skillRating);
        }
        this.skillRating = skillRating;
    }

    public LocalDateTime getQueueStartTime() {
        return queueStartTime;
    }

    public void setQueueStartTime(LocalDateTime queueStartTime) {
        this.queueStartTime = queueStartTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null) {
            throw new IllegalArgumentException("Queue status cannot be null");
        }
        String normalized = status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Invalid queue status '" + status + "'. Allowed: " + VALID_STATUSES);
        }
        this.status = normalized;
    }

    public String getPreferredMode() {
        return preferredMode;
    }

    public void setPreferredMode(String preferredMode) {
        if (preferredMode == null) {
            throw new IllegalArgumentException("Preferred mode cannot be null");
        }
        String normalized = preferredMode.trim().toUpperCase();
        if (!VALID_MODES.contains(normalized)) {
            throw new IllegalArgumentException("Invalid preferred mode '" + preferredMode + "'. Allowed: " + VALID_MODES);
        }
        this.preferredMode = normalized;
    }

    @Override
    public String toString() {
        return "MatchmakingQueue{" +
                "queueId=" + queueId +
                ", playerId=" + playerId +
                ", region='" + region + '\'' +
                ", skillRating=" + skillRating +
                ", queueStartTime=" + queueStartTime +
                ", status='" + status + '\'' +
                ", preferredMode='" + preferredMode + '\'' +
                '}';
    }
}
