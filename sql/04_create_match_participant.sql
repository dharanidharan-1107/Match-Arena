-- ============================================================================
-- File: 04_create_match_participant.sql
-- Description: Creates the 'match_participant' table for MatchArenaDB.
-- Date: 2026-11-18
-- ============================================================================

CREATE DATABASE IF NOT EXISTS MatchArenaDB;
USE MatchArenaDB;

DROP TABLE IF EXISTS match_participant;

CREATE TABLE match_participant (
    participant_id INT AUTO_INCREMENT PRIMARY KEY,
    match_id INT NOT NULL,
    player_id INT NOT NULL,
    team ENUM('TEAM_A', 'TEAM_B'),
    join_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_match_player (match_id, player_id),
    FOREIGN KEY (match_id) REFERENCES `match`(match_id) ON DELETE CASCADE,
    FOREIGN KEY (player_id) REFERENCES player(player_id) ON DELETE CASCADE
);
