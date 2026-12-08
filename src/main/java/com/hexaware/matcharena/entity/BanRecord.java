package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;

/**
 * Immutable value object representing a temporary or active player ban.
 */
public class BanRecord {

    private final int playerId;
    private final String reason;
    private final LocalDateTime bannedAt;
    private final LocalDateTime bannedUntil;

    public BanRecord(int playerId, String reason, LocalDateTime bannedAt, LocalDateTime bannedUntil) {
        if (playerId <= 0) {
            throw new IllegalArgumentException("Player ID must be positive: " + playerId);
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Ban reason cannot be blank");
        }
        if (bannedAt == null || bannedUntil == null || bannedUntil.isBefore(bannedAt)) {
            throw new IllegalArgumentException("Invalid ban window");
        }
        this.playerId = playerId;
        this.reason = reason.trim();
        this.bannedAt = bannedAt;
        this.bannedUntil = bannedUntil;
    }

    public boolean isActiveAt(LocalDateTime timestamp) {
        LocalDateTime checkTime = (timestamp != null) ? timestamp : LocalDateTime.now();
        return !checkTime.isAfter(bannedUntil);
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getBannedAt() {
        return bannedAt;
    }

    public LocalDateTime getBannedUntil() {
        return bannedUntil;
    }
}
