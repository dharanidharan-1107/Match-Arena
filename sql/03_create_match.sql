-- ============================================================================
-- File: 03_create_match.sql
-- Description: Creates the 'match' table for MatchArenaDB.
-- Date: 2026-11-18
-- ============================================================================

CREATE DATABASE IF NOT EXISTS MatchArenaDB;
USE MatchArenaDB;

DROP TABLE IF EXISTS `match`;

CREATE TABLE `match` (
    match_id INT AUTO_INCREMENT PRIMARY KEY,
    match_type ENUM('RANKED', 'CASUAL') DEFAULT 'RANKED',
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    start_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
