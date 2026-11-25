-- ============================================================================
-- File: 02_create_matchmaking_queue.sql
-- Description: Creates the 'matchmaking_queue' table for MatchArenaDB.
-- Date: 2026-11-18
-- ============================================================================

CREATE DATABASE IF NOT EXISTS MatchArenaDB;
USE MatchArenaDB;

DROP TABLE IF EXISTS matchmaking_queue;

CREATE TABLE matchmaking_queue (
    queue_id INT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL UNIQUE,
    skill_rating INT NOT NULL,
    queue_start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('WAITING', 'MATCHED', 'CANCELLED') DEFAULT 'WAITING',
    preferred_mode ENUM('RANKED', 'CASUAL') DEFAULT 'RANKED',
    FOREIGN KEY (player_id) REFERENCES player(player_id) ON DELETE CASCADE
);
