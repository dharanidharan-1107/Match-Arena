-- ============================================================================
-- File: 06_create_leaderboard_entry.sql
-- Description: Creates the 'leaderboard_entry' table for MatchArenaDB.
-- Date: 2026-11-18
-- ============================================================================

CREATE DATABASE IF NOT EXISTS MatchArenaDB;
USE MatchArenaDB;

DROP TABLE IF EXISTS leaderboard_entry;

CREATE TABLE leaderboard_entry (
    leaderboard_id INT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL UNIQUE,
    rank_position INT NOT NULL,
    total_wins INT DEFAULT 0,
    total_losses INT DEFAULT 0,
    win_rate DECIMAL(5,2) DEFAULT 0.00,
    skill_rating INT DEFAULT 1000,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (player_id) REFERENCES player(player_id) ON DELETE CASCADE
);
