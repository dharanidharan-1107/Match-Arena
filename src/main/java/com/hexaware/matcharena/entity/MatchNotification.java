package com.hexaware.matcharena.entity;

/**
 * Notification payload fanned out concurrently to each player when a match forms.
 */
public class MatchNotification {

    private final int matchId;
    private final int playerId;
    private final String team;
    private final String region;
    private final long endToEndLatencyMs;

    public MatchNotification(int matchId, int playerId, String team, String region, long endToEndLatencyMs) {
        this.matchId = matchId;
        this.playerId = playerId;
        this.team = team;
        this.region = region;
        this.endToEndLatencyMs = Math.max(0L, endToEndLatencyMs);
    }

    public int getMatchId() {
        return matchId;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getTeam() {
        return team;
    }

    public String getRegion() {
        return region;
    }

    public long getEndToEndLatencyMs() {
        return endToEndLatencyMs;
    }

    @Override
    public String toString() {
        return "MatchNotification{" +
                "matchId=" + matchId +
                ", playerId=" + playerId +
                ", team='" + team + '\'' +
                ", region='" + region + '\'' +
                ", latencyMs=" + endToEndLatencyMs +
                '}';
    }
}
