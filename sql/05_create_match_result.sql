-- ============================================================================
-- File: 05_create_match_result.sql
-- Description: Creates the 'match_result' table for MatchArenaDB.
-- Date: 2026-11-18
-- ============================================================================

CREATE DATABASE IF NOT EXISTS MatchArenaDB;
USE MatchArenaDB;

DROP TABLE IF EXISTS match_result;

CREATE TABLE match_result (
    result_id INT AUTO_INCREMENT PRIMARY KEY,
    match_id INT NOT NULL UNIQUE,
    winner_id INT NULL,
    loser_id INT NULL,
    winner_score INT DEFAULT 0,
    loser_score INT DEFAULT 0,
    duration_seconds INT NULL,
    completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (match_id) REFERENCES `match`(match_id) ON DELETE CASCADE,
    FOREIGN KEY (winner_id) REFERENCES player(player_id) ON DELETE SET NULL,
    FOREIGN KEY (loser_id) REFERENCES player(player_id) ON DELETE SET NULL
);
