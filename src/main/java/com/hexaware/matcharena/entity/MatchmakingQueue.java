package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;

/**
 * Entity representing an entry in the Matchmaking Queue.
 */
public class MatchmakingQueue {

    private int queueId;
    private int playerId;
    private int skillRating;
    private LocalDateTime queueStartTime;
    private String status; // WAITING, MATCHED, CANCELLED
    private String preferredMode; // RANKED, CASUAL

    // No-arg constructor
    public MatchmakingQueue() {
    }

    // All-args constructor
    public MatchmakingQueue(int queueId, int playerId, int skillRating,
                            LocalDateTime queueStartTime, String status, String preferredMode) {
        this.queueId = queueId;
        this.playerId = playerId;
        this.skillRating = skillRating;
        this.queueStartTime = queueStartTime;
        this.status = status;
        this.preferredMode = preferredMode;
    }

    // Getters and Setters
    public int getQueueId() {
        return queueId;
    }

    public void setQueueId(int queueId) {
        this.queueId = queueId;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public int getSkillRating() {
        return skillRating;
    }

    public void setSkillRating(int skillRating) {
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
        this.status = status;
    }

    public String getPreferredMode() {
        return preferredMode;
    }

    public void setPreferredMode(String preferredMode) {
        this.preferredMode = preferredMode;
    }

    @Override
    public String toString() {
        return "MatchmakingQueue{" +
                "queueId=" + queueId +
                ", playerId=" + playerId +
                ", skillRating=" + skillRating +
                ", queueStartTime=" + queueStartTime +
                ", status='" + status + '\'' +
                ", preferredMode='" + preferredMode + '\'' +
                '}';
    }
}
