package com.hexaware.matcharena.exception;

import java.time.LocalDateTime;

/**
 * Exception thrown when a currently-banned player attempts to join the matchmaking queue.
 */
public class PlayerBannedException extends Exception {

    private final int playerId;
    private final String reason;
    private final LocalDateTime bannedUntil;

    public PlayerBannedException(String message) {
        super(message);
        this.playerId = -1;
        this.reason = null;
        this.bannedUntil = null;
    }

    public PlayerBannedException(String message, Throwable cause) {
        super(message, cause);
        this.playerId = -1;
        this.reason = null;
        this.bannedUntil = null;
    }

    public PlayerBannedException(int playerId, String reason, LocalDateTime bannedUntil, String message) {
        super(message);
        this.playerId = playerId;
        this.reason = reason;
        this.bannedUntil = bannedUntil;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getBannedUntil() {
        return bannedUntil;
    }
}
