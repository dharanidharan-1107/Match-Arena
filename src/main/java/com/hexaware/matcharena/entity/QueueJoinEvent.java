package com.hexaware.matcharena.entity;

/**
 * Event published by a QueueJoinProducer into the bounded matchmaking intake queue.
 */
public class QueueJoinEvent {

    private final int playerId;
    private final String region;
    private final long producedNanoTime;

    public QueueJoinEvent(int playerId, String region, long producedNanoTime) {
        if (playerId <= 0) {
            throw new IllegalArgumentException("Player ID must be positive: " + playerId);
        }
        if (region == null || region.trim().isEmpty()) {
            throw new IllegalArgumentException("Region cannot be blank");
        }
        this.playerId = playerId;
        this.region = region.trim().toUpperCase();
        this.producedNanoTime = producedNanoTime;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getRegion() {
        return region;
    }

    public long getProducedNanoTime() {
        return producedNanoTime;
    }
}
