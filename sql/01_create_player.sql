-- ============================================================================
-- File: 01_create_player.sql
-- Description: Creates the 'player' table for MatchArenaDB.
-- Date: 2026-11-18
-- ============================================================================

CREATE DATABASE IF NOT EXISTS MatchArenaDB;
USE MatchArenaDB;

DROP TABLE IF EXISTS player;

CREATE TABLE player (
    player_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    skill_rating INT DEFAULT 1000,
    wins INT DEFAULT 0,
    losses INT DEFAULT 0,
    status ENUM('ONLINE', 'OFFLINE', 'IN_MATCH') DEFAULT 'ONLINE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
