package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Entity representing a Match Participant in the Match Arena system.
 * Enforces valid team assignment and positive participant references.
 */
public class MatchParticipant implements Validatable {

    public static final Set<String> VALID_TEAMS = Set.of("TEAM_A", "TEAM_B");

    private int participantId;
    private int matchId;
    private int playerId;
    private String team = "TEAM_A"; // TEAM_A, TEAM_B
    private LocalDateTime joinTime;

    // No-arg constructor
    public MatchParticipant() {
        this.team = "TEAM_A";
    }

    // All-args constructor delegating to setters
    public MatchParticipant(int participantId, int matchId, int playerId,
                            String team, LocalDateTime joinTime) {
        setParticipantId(participantId);
        setMatchId(matchId);
        setPlayerId(playerId);
        setTeam(team);
        setJoinTime(joinTime);
    }

    @Override
    public void validate() {
        setParticipantId(this.participantId);
        setMatchId(this.matchId);
        setPlayerId(this.playerId);
        setTeam(this.team);
    }

    // Getters and Setters
    public int getParticipantId() {
        return participantId;
    }

    public void setParticipantId(int participantId) {
        if (participantId < 0) {
            throw new IllegalArgumentException("Participant ID cannot be negative: " + participantId);
        }
        this.participantId = participantId;
    }

    public int getMatchId() {
        return matchId;
    }

    public void setMatchId(int matchId) {
        if (matchId < 0) {
            throw new IllegalArgumentException("Match ID cannot be negative: " + matchId);
        }
        this.matchId = matchId;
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

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        if (team == null) {
            throw new IllegalArgumentException("Team cannot be null");
        }
        String normalized = team.trim().toUpperCase();
        if (!VALID_TEAMS.contains(normalized)) {
            throw new IllegalArgumentException("Invalid team '" + team + "'. Allowed: " + VALID_TEAMS);
        }
        this.team = normalized;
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
