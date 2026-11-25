-- ============================================================================
-- File: 13_verify_schema_constraints.sql
-- Description: Verification script for schema constraints on MatchArenaDB.
-- Date: 2026-11-18
-- ============================================================================

USE MatchArenaDB;

-- ============================================================================
-- SECTION 1: Test UNIQUE constraint on player.username
-- Description: Inserting an existing username ('ShadowSniper') must fail.
-- Expected Result: Fails with Error Code 1062 (Duplicate entry for key 'player.username')
-- ============================================================================
-- BEGIN TEST 1 BLOCK
INSERT INTO player (username, email, skill_rating, wins, losses, status)
VALUES ('ShadowSniper', 'duplicate_username_test@matcharena.com', 1200, 5, 2, 'ONLINE');
-- END TEST 1 BLOCK


-- ============================================================================
-- SECTION 2: Test UNIQUE constraint on player.email
-- Description: Inserting an existing email ('shadowsniper@matcharena.com') must fail.
-- Expected Result: Fails with Error Code 1062 (Duplicate entry for key 'player.email')
-- ============================================================================
-- BEGIN TEST 2 BLOCK
INSERT INTO player (username, email, skill_rating, wins, losses, status)
VALUES ('UniqueEmailTester', 'shadowsniper@matcharena.com', 1200, 5, 2, 'ONLINE');
-- END TEST 2 BLOCK


-- ============================================================================
-- SECTION 3: Test NOT NULL constraint on player.username
-- Description: Inserting a NULL username must fail.
-- Expected Result: Fails with Error Code 1048 (Column 'username' cannot be null)
-- ============================================================================
-- BEGIN TEST 3 BLOCK
INSERT INTO player (username, email, skill_rating, wins, losses, status)
VALUES (NULL, 'null_username_test@matcharena.com', 1100, 0, 0, 'ONLINE');
-- END TEST 3 BLOCK


-- ============================================================================
-- SECTION 4: Test DEFAULT values
-- Description: Insert minimal required columns (username, email) and verify default values.
-- Expected Result: Succeeds. skill_rating=1000, wins=0, losses=0, status='ONLINE'.
-- ============================================================================
-- BEGIN TEST 4 BLOCK
INSERT INTO player (username, email)
VALUES ('DefaultTester', 'defaulttester@matcharena.com');

-- Verification query to check applied defaults:
SELECT player_id, username, email, skill_rating, wins, losses, status, created_at, updated_at
FROM player
WHERE username = 'DefaultTester';
-- END TEST 4 BLOCK


-- ============================================================================
-- SECTION 5: Test ENUM constraint on player.status
-- Description: Inserting an unlisted ENUM value ('BANNED') must fail.
-- Expected Result: Fails with Error Code 1265 (Data truncated / invalid enum value)
-- ============================================================================
-- BEGIN TEST 5 BLOCK
INSERT INTO player (username, email, skill_rating, wins, losses, status)
VALUES ('InvalidStatusTester', 'invalid_status@matcharena.com', 1000, 0, 0, 'BANNED');
-- END TEST 5 BLOCK


-- ============================================================================
-- SECTION 6: Test valid insert
-- Description: Insert valid record with all fields populated properly.
-- Expected Result: Succeeds with row inserted.
-- ============================================================================
-- BEGIN TEST 6 BLOCK
INSERT INTO player (username, email, skill_rating, wins, losses, status)
VALUES ('ValidUser2026', 'validuser2026@matcharena.com', 1350, 10, 5, 'ONLINE');

-- Verification query to confirm successful insert:
SELECT * FROM player WHERE username = 'ValidUser2026';
-- END TEST 6 BLOCK
