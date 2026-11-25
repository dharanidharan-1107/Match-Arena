-- ============================================================================
-- File: 08_seed_matchmaking_queue.sql
-- Description: Seeds 15 matchmaking queue entries into MatchArenaDB.
-- Date: 2026-11-18
-- ============================================================================

USE MatchArenaDB;

INSERT INTO matchmaking_queue (player_id, skill_rating, queue_start_time, status, preferred_mode) VALUES
(1, 2450, NOW() - INTERVAL 5 MINUTE, 'WAITING', 'RANKED'),
(2, 2380, NOW() - INTERVAL 4 MINUTE, 'MATCHED', 'RANKED'),
(3, 2320, NOW() - INTERVAL 12 MINUTE, 'CANCELLED', 'CASUAL'),
(4, 2280, NOW() - INTERVAL 3 MINUTE, 'WAITING', 'RANKED'),
(5, 2210, NOW() - INTERVAL 2 MINUTE, 'WAITING', 'CASUAL'),
(6, 2190, NOW() - INTERVAL 6 MINUTE, 'MATCHED', 'RANKED'),
(7, 2150, NOW() - INTERVAL 8 MINUTE, 'CANCELLED', 'RANKED'),
(8, 2110, NOW() - INTERVAL 1 MINUTE, 'WAITING', 'CASUAL'),
(9, 2080, NOW() - INTERVAL 5 MINUTE, 'MATCHED', 'RANKED'),
(10, 2040, NOW() - INTERVAL 7 MINUTE, 'WAITING', 'RANKED'),
(11, 2010, NOW() - INTERVAL 15 MINUTE, 'CANCELLED', 'CASUAL'),
(12, 1980, NOW() - INTERVAL 4 MINUTE, 'WAITING', 'RANKED'),
(13, 1950, NOW() - INTERVAL 3 MINUTE, 'MATCHED', 'RANKED'),
(14, 1920, NOW() - INTERVAL 2 MINUTE, 'WAITING', 'CASUAL'),
(15, 1890, NOW() - INTERVAL 10 MINUTE, 'CANCELLED', 'RANKED');
