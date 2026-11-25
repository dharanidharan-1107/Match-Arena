-- ============================================================================
-- File: 14_verify_foreign_keys.sql
-- Description: Verification script for foreign key constraints on MatchArenaDB.
-- Date: 2026-11-18
-- ============================================================================

USE MatchArenaDB;

-- ============================================================================
-- SECTION 1: Insert matchmaking_queue with non-existent player_id
-- Description: Attempting to insert queue entry for player_id 99999 must fail.
-- Expected Result: Fails with Error Code 1452 (Cannot add or update a child row: a foreign key constraint fails)
-- ============================================================================
-- BEGIN TEST 1 BLOCK
INSERT INTO matchmaking_queue (player_id, skill_rating, status, preferred_mode)
VALUES (99999, 1500, 'WAITING', 'RANKED');
-- END TEST 1 BLOCK


-- ============================================================================
-- SECTION 2: Insert match_participant with non-existent match_id
-- Description: Attempting to insert participant for match_id 99999 must fail.
-- Expected Result: Fails with Error Code 1452 (Foreign key constraint fails on match_id)
-- ============================================================================
-- BEGIN TEST 2 BLOCK
INSERT INTO match_participant (match_id, player_id, team)
VALUES (99999, 1, 'TEAM_A');
-- END TEST 2 BLOCK


-- ============================================================================
-- SECTION 3: Insert match_participant with non-existent player_id
-- Description: Attempting to insert participant for player_id 99999 must fail.
-- Expected Result: Fails with Error Code 1452 (Foreign key constraint fails on player_id)
-- ============================================================================
-- BEGIN TEST 3 BLOCK
INSERT INTO match_participant (match_id, player_id, team)
VALUES (1, 99999, 'TEAM_A');
-- END TEST 3 BLOCK


-- ============================================================================
-- SECTION 4: Insert match_result with non-existent match_id
-- Description: Attempting to insert result for match_id 99999 must fail.
-- Expected Result: Fails with Error Code 1452 (Foreign key constraint fails on match_id)
-- ============================================================================
-- BEGIN TEST 4 BLOCK
INSERT INTO match_result (match_id, winner_id, loser_id, winner_score, loser_score, duration_seconds)
VALUES (99999, 1, 2, 16, 10, 1200);
-- END TEST 4 BLOCK


-- ============================================================================
-- SECTION 5: Insert leaderboard_entry with non-existent player_id
-- Description: Attempting to insert leaderboard entry for player_id 99999 must fail.
-- Expected Result: Fails with Error Code 1452 (Foreign key constraint fails on player_id)
-- ============================================================================
-- BEGIN TEST 5 BLOCK
INSERT INTO leaderboard_entry (player_id, rank_position, total_wins, total_losses, win_rate, skill_rating)
VALUES (99999, 999, 10, 5, 66.67, 1500);
-- END TEST 5 BLOCK


-- ============================================================================
-- SECTION 6: Test CASCADE DELETE
-- Description: Delete a player and verify that their related records in
--              matchmaking_queue are automatically removed by ON DELETE CASCADE.
-- Expected Result: Succeeds. Player is deleted and related queue row is gone.
-- ============================================================================
-- BEGIN TEST 6 BLOCK
-- 1. Insert a temporary test player
INSERT INTO player (username, email, skill_rating, wins, losses, status)
VALUES ('CascadeTestUser', 'cascadetest@matcharena.com', 1200, 0, 0, 'ONLINE');
SET @cascade_pid = LAST_INSERT_ID();

-- 2. Insert a matchmaking queue entry for this player
INSERT INTO matchmaking_queue (player_id, skill_rating, status, preferred_mode)
VALUES (@cascade_pid, 1200, 'WAITING', 'RANKED');

-- 3. Verify queue entry exists
SELECT * FROM matchmaking_queue WHERE player_id = @cascade_pid;

-- 4. Delete the player (triggers CASCADE)
DELETE FROM player WHERE player_id = @cascade_pid;

-- 5. Confirm queue entry was automatically deleted (should return 0 rows)
SELECT * FROM matchmaking_queue WHERE player_id = @cascade_pid;
-- END TEST 6 BLOCK


-- ============================================================================
-- SECTION 7: Insert valid FK references
-- Description: Insert records with properly existing foreign key references.
-- Expected Result: Succeeds without errors.
-- ============================================================================
-- BEGIN TEST 7 BLOCK
-- 1. Insert a valid player
INSERT INTO player (username, email, skill_rating, wins, losses, status)
VALUES ('ValidFkUser', 'validfkuser@matcharena.com', 1600, 5, 2, 'ONLINE');
SET @valid_pid = LAST_INSERT_ID();

-- 2. Insert a queue record referencing the valid player
INSERT INTO matchmaking_queue (player_id, skill_rating, status, preferred_mode)
VALUES (@valid_pid, 1600, 'WAITING', 'RANKED');

-- 3. Confirm the record was successfully stored
SELECT q.queue_id, q.player_id, p.username, q.skill_rating, q.status, q.preferred_mode
FROM matchmaking_queue q
JOIN player p ON q.player_id = p.player_id
WHERE q.player_id = @valid_pid;
-- END TEST 7 BLOCK
