package com.hexaware.matcharena.entity;

/**
 * Snapshot of live queue metrics for a single region.
 */
public class RegionQueueStats {

    private final String region;
    private final int waitingCount;
    private final double averageWaitSeconds;

    public RegionQueueStats(String region, int waitingCount, double averageWaitSeconds) {
        if (region == null || region.trim().isEmpty()) {
            throw new IllegalArgumentException("Region cannot be blank");
        }
        if (waitingCount < 0) {
            throw new IllegalArgumentException("Waiting count cannot be negative: " + waitingCount);
        }
        this.region = region.trim().toUpperCase();
        this.waitingCount = waitingCount;
        this.averageWaitSeconds = Math.max(0.0, averageWaitSeconds);
    }

    public String getRegion() {
        return region;
    }

    public int getWaitingCount() {
        return waitingCount;
    }

    public double getAverageWaitSeconds() {
        return averageWaitSeconds;
    }

    @Override
    public String toString() {
        return "RegionQueueStats{" +
                "region='" + region + '\'' +
                ", waitingCount=" + waitingCount +
                ", avgWaitSec=" + String.format("%.2f", averageWaitSeconds) +
                '}';
    }
}
