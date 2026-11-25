package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;

/**
 * Entity representing a Match Participant in the Match Arena system.
 */
public class MatchParticipant {

    private int participantId;
    private int matchId;
    private int playerId;
    private String team; // TEAM_A, TEAM_B
    private LocalDateTime joinTime;

    // No-arg constructor
    public MatchParticipant() {
    }

    // All-args constructor
    public MatchParticipant(int participantId, int matchId, int playerId,
                            String team, LocalDateTime joinTime) {
        this.participantId = participantId;
        this.matchId = matchId;
        this.playerId = playerId;
        this.team = team;
        this.joinTime = joinTime;
    }

    // Getters and Setters
    public int getParticipantId() {
        return participantId;
    }

    public void setParticipantId(int participantId) {
        this.participantId = participantId;
    }

    public int getMatchId() {
        return matchId;
    }

    public void setMatchId(int matchId) {
        this.matchId = matchId;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public LocalDateTime getJoinTime() {
        return joinTime;
    }

    public void setJoinTime(LocalDateTime joinTime) {
        this.joinTime = joinTime;
    }

    @Override
    public String toString() {
        return "MatchParticipant{" +
                "participantId=" + participantId +
                ", matchId=" + matchId +
                ", playerId=" + playerId +
                ", team='" + team + '\'' +
                ", joinTime=" + joinTime +
                '}';
    }
}
