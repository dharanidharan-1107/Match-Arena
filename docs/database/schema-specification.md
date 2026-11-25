# Match Arena Database Schema Specification

**Database Name:** `MatchArenaDB`  
**Engine:** InnoDB  
**Character Set:** `utf8mb4`  
**Collation:** `utf8mb4_unicode_ci`  
**Version:** 1.0  
**Last Updated:** November 2026  

---

## 1. Overview

The `MatchArenaDB` database supports the backend infrastructure for **Match Arena**, a real-time multiplayer matchmaking and competitive leaderboard gaming platform. The database tracks player profiles, matchmaking queues, live and completed matches, team participant assignments, match outcomes, and real-time global leaderboard rankings.

---

## 2. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    PLAYER ||--o{ MATCHMAKING_QUEUE : "enqueues"
    PLAYER ||--o{ MATCH_PARTICIPANT : "participates_in"
    MATCH ||--o{ MATCH_PARTICIPANT : "has_participants"
    MATCH ||--|| MATCH_RESULT : "concludes_with"
    PLAYER ||--|| LEADERBOARD_ENTRY : "ranks_as"
    PLAYER ||--o{ MATCH_RESULT : "won_by"
    PLAYER ||--o{ MATCH_RESULT : "lost_by"

    PLAYER {
        int player_id PK
        varchar_50 username UK
        varchar_100 email UK
        int skill_rating
        int wins
        int losses
        enum status
        timestamp created_at
        timestamp updated_at
    }

    MATCHMAKING_QUEUE {
        int queue_id PK
        int player_id FK_UK
        int skill_rating
        timestamp queue_start_time
        enum status
        enum preferred_mode
    }

    MATCH {
        int match_id PK
        enum match_type
        enum status
        timestamp start_time
        timestamp end_time
        timestamp created_at
    }

    MATCH_PARTICIPANT {
        int participant_id PK
        int match_id FK
        int player_id FK
        enum team
        timestamp join_time
    }

    MATCH_RESULT {
        int result_id PK
        int match_id FK_UK
        int winner_id FK
        int loser_id FK
        int winner_score
        int loser_score
        int duration_seconds
        timestamp completed_at
    }

    LEADERBOARD_ENTRY {
        int leaderboard_id PK
        int player_id FK_UK
        int rank_position
        int total_wins
        int total_losses
        decimal_5_2 win_rate
        int skill_rating
        timestamp last_updated
    }
```

---

## 3. Relationships & Cardinality

| Relationship | Parent Entity | Child Entity | Cardinality | Foreign Key Constraint | Action on Delete / Update |
|---|---|---|---|---|---|
| Player to Queue | `Player` | `MatchmakingQueue` | 1 : N (Unique active entry per player) | `player_id` | `ON DELETE CASCADE ON UPDATE CASCADE` |
| Player to Participant | `Player` | `MatchParticipant` | 1 : N | `player_id` | `ON DELETE CASCADE ON UPDATE CASCADE` |
| Match to Participant | `Match` | `MatchParticipant` | 1 : N | `match_id` | `ON DELETE CASCADE ON UPDATE CASCADE` |
| Match to Match Result | `Match` | `MatchResult` | 1 : 1 (Unique `match_id`) | `match_id` | `ON DELETE CASCADE ON UPDATE CASCADE` |
| Player to Leaderboard | `Player` | `LeaderboardEntry` | 1 : 1 (Unique `player_id`) | `player_id` | `ON DELETE CASCADE ON UPDATE CASCADE` |
| Winner Player to Result | `Player` | `MatchResult` | 1 : N | `winner_id` | `ON DELETE SET NULL ON UPDATE CASCADE` |
| Loser Player to Result | `Player` | `MatchResult` | 1 : N | `loser_id` | `ON DELETE SET NULL ON UPDATE CASCADE` |

---

## 4. Detailed Table Specifications

### 4.1 Table: `Player`
Stores player profiles, authentication handles, current presence status, and lifetime win/loss statistics.

| Column | Data Type | Nullable | Key / Constraint | Default | Description |
|---|---|---|---|---|---|
| `player_id` | `INT` | NO | Primary Key, Auto Increment | *AUTO* | Unique player identifier |
| `username` | `VARCHAR(50)` | NO | UNIQUE | *None* | Unique alphanumeric display name |
| `email` | `VARCHAR(100)` | NO | UNIQUE | *None* | Verified email address |
| `skill_rating` | `INT` | NO | CHECK (`skill_rating >= 0`) | `1000` | MMR / ELO rating score |
| `wins` | `INT` | NO | CHECK (`wins >= 0`) | `0` | Cumulative match victories |
| `losses` | `INT` | NO | CHECK (`losses >= 0`) | `0` | Cumulative match defeats |
| `status` | `ENUM('ONLINE', 'OFFLINE', 'IN_MATCH')` | NO | Valid enum value | `'ONLINE'` | Real-time presence state |
| `created_at` | `TIMESTAMP` | NO | Valid timestamp | `CURRENT_TIMESTAMP` | Account registration timestamp |
| `updated_at` | `TIMESTAMP` | YES | Auto-updated | `NULL ON UPDATE CURRENT_TIMESTAMP` | Last profile modification timestamp |

---

### 4.2 Table: `MatchmakingQueue`
Maintains entries for players actively waiting for matchmaking allocation based on skill rating and game mode preferences.

| Column | Data Type | Nullable | Key / Constraint | Default | Description |
|---|---|---|---|---|---|
| `queue_id` | `INT` | NO | Primary Key, Auto Increment | *AUTO* | Unique queue entry ID |
| `player_id` | `INT` | NO | UNIQUE, Foreign Key &rarr; `Player(player_id)` | *None* | Queued player reference |
| `skill_rating` | `INT` | NO | CHECK (`skill_rating >= 0`) | *None* | Snapshot of player rating upon queuing |
| `queue_start_time` | `TIMESTAMP` | NO | Valid timestamp | `CURRENT_TIMESTAMP` | Queue entry timestamp |
| `status` | `ENUM('WAITING', 'MATCHED', 'CANCELLED')` | NO | Valid enum value | `'WAITING'` | Matchmaking queue state |
| `preferred_mode` | `ENUM('RANKED', 'CASUAL')` | NO | Valid enum value | `'RANKED'` | Selected game mode preference |

---

### 4.3 Table: `Match`
Represents an instance of a multiplayer game session between teams or players.

| Column | Data Type | Nullable | Key / Constraint | Default | Description |
|---|---|---|---|---|---|
| `match_id` | `INT` | NO | Primary Key, Auto Increment | *AUTO* | Unique match session identifier |
| `match_type` | `ENUM('RANKED', 'CASUAL')` | NO | Valid enum value | `'RANKED'` | Classification of match |
| `status` | `ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')` | NO | Valid enum value | `'PENDING'` | Lifecycle status of the match |
| `start_time` | `TIMESTAMP` | NO | Valid timestamp | *None* | Official match start timestamp |
| `end_time` | `TIMESTAMP` | YES | NULLable | `NULL` | Match conclusion timestamp (NULL until done) |
| `created_at` | `TIMESTAMP` | NO | Valid timestamp | `CURRENT_TIMESTAMP` | Match record creation timestamp |

---

### 4.4 Table: `MatchParticipant`
Associates players with matches and allocates their team rosters. Enforces that a player can only participate once per match.

| Column | Data Type | Nullable | Key / Constraint | Default | Description |
|---|---|---|---|---|---|
| `participant_id` | `INT` | NO | Primary Key, Auto Increment | *AUTO* | Unique participation record ID |
| `match_id` | `INT` | NO | Foreign Key &rarr; `Match(match_id)` | *None* | Match reference |
| `player_id` | `INT` | NO | Foreign Key &rarr; `Player(player_id)` | *None* | Participating player reference |
| `team` | `ENUM('TEAM_A', 'TEAM_B')` | NO | Valid enum value | *None* | Assigned team designation |
| `join_time` | `TIMESTAMP` | NO | Valid timestamp | `CURRENT_TIMESTAMP` | Time player joined the match session |

*Composite Unique Constraint:* `UNIQUE KEY uq_match_player (match_id, player_id)`

---

### 4.5 Table: `MatchResult`
Records final outcomes, scores, durations, and winner/loser references for completed matches. Exactly one result per match.

| Column | Data Type | Nullable | Key / Constraint | Default | Description |
|---|---|---|---|---|---|
| `result_id` | `INT` | NO | Primary Key, Auto Increment | *AUTO* | Unique result record ID |
| `match_id` | `INT` | NO | UNIQUE, Foreign Key &rarr; `Match(match_id)` | *None* | Reference to the completed match |
| `winner_id` | `INT` | YES | Foreign Key &rarr; `Player(player_id)` | `NULL` | Player ID of victor (NULL on draw/unregistered) |
| `loser_id` | `INT` | YES | Foreign Key &rarr; `Player(player_id)` | `NULL` | Player ID of defeated (NULL on draw/unregistered) |
| `winner_score` | `INT` | NO | CHECK (`winner_score >= 0`) | `0` | Points or goals scored by winning team/player |
| `loser_score` | `INT` | NO | CHECK (`loser_score >= 0`) | `0` | Points or goals scored by losing team/player |
| `duration_seconds` | `INT` | YES | CHECK (`duration_seconds >= 0`) | `NULL` | Total match elapsed time in seconds |
| `completed_at` | `TIMESTAMP` | NO | Valid timestamp | `CURRENT_TIMESTAMP` | Match completion timestamp |

---

### 4.6 Table: `LeaderboardEntry`
Stores standing data for competitive ranked players, including rank position, win rate, and MMR. Exactly one entry per player.

| Column | Data Type | Nullable | Key / Constraint | Default | Description |
|---|---|---|---|---|---|
| `leaderboard_id` | `INT` | NO | Primary Key, Auto Increment | *AUTO* | Unique leaderboard record ID |
| `player_id` | `INT` | NO | UNIQUE, Foreign Key &rarr; `Player(player_id)` | *None* | Player reference |
| `rank_position` | `INT` | NO | CHECK (`rank_position >= 1`) | *None* | Numerical ranking standing |
| `total_wins` | `INT` | NO | CHECK (`total_wins >= 0`) | `0` | Total competitive wins |
| `total_losses` | `INT` | NO | CHECK (`total_losses >= 0`) | `0` | Total competitive losses |
| `win_rate` | `DECIMAL(5,2)` | NO | CHECK (`win_rate BETWEEN 0.00 AND 100.00`) | `0.00` | Win percentage (e.g., 68.75%) |
| `skill_rating` | `INT` | NO | CHECK (`skill_rating >= 0`) | `1000` | Current competitive MMR |
| `last_updated` | `TIMESTAMP` | NO | Auto-updated | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Last rank calculation timestamp |

---

## 5. Constraints Summary

### 5.1 Primary Keys (PK)
- `Player.player_id`
- `MatchmakingQueue.queue_id`
- `Match.match_id`
- `MatchParticipant.participant_id`
- `MatchResult.result_id`
- `LeaderboardEntry.leaderboard_id`

### 5.2 Foreign Keys (FK)
- `MatchmakingQueue.player_id` &rarr; `Player(player_id)` (`ON DELETE CASCADE ON UPDATE CASCADE`)
- `MatchParticipant.match_id` &rarr; `Match(match_id)` (`ON DELETE CASCADE ON UPDATE CASCADE`)
- `MatchParticipant.player_id` &rarr; `Player(player_id)` (`ON DELETE CASCADE ON UPDATE CASCADE`)
- `MatchResult.match_id` &rarr; `Match(match_id)` (`ON DELETE CASCADE ON UPDATE CASCADE`)
- `MatchResult.winner_id` &rarr; `Player(player_id)` (`ON DELETE SET NULL ON UPDATE CASCADE`)
- `MatchResult.loser_id` &rarr; `Player(player_id)` (`ON DELETE SET NULL ON UPDATE CASCADE`)
- `LeaderboardEntry.player_id` &rarr; `Player(player_id)` (`ON DELETE CASCADE ON UPDATE CASCADE`)

### 5.3 Unique Constraints (UNIQUE)
- `Player.username` (`uq_player_username`)
- `Player.email` (`uq_player_email`)
- `MatchmakingQueue.player_id` (`uq_queue_player_id` - guarantees one active queue ticket per player)
- `MatchParticipant(match_id, player_id)` (`uq_participant_match_player` - prevents duplicate player entry in same match)
- `MatchResult.match_id` (`uq_result_match_id` - enforces 1:1 relationship between Match and MatchResult)
- `LeaderboardEntry.player_id` (`uq_leaderboard_player_id` - enforces 1:1 relationship between Player and LeaderboardEntry)

### 5.4 Check Constraints (CHECK)
- `Player.skill_rating >= 0`
- `Player.wins >= 0`
- `Player.losses >= 0`
- `MatchmakingQueue.skill_rating >= 0`
- `MatchResult.winner_score >= 0`
- `MatchResult.loser_score >= 0`
- `MatchResult.duration_seconds >= 0`
- `LeaderboardEntry.rank_position >= 1`
- `LeaderboardEntry.total_wins >= 0`
- `LeaderboardEntry.total_losses >= 0`
- `LeaderboardEntry.win_rate BETWEEN 0.00 AND 100.00`
- `LeaderboardEntry.skill_rating >= 0`

### 5.5 Enumerations (ENUM)
- `Player.status`: `'ONLINE'`, `'OFFLINE'`, `'IN_MATCH'`
- `MatchmakingQueue.status`: `'WAITING'`, `'MATCHED'`, `'CANCELLED'`
- `MatchmakingQueue.preferred_mode`: `'RANKED'`, `'CASUAL'`
- `Match.match_type`: `'RANKED'`, `'CASUAL'`
- `Match.status`: `'PENDING'`, `'IN_PROGRESS'`, `'COMPLETED'`, `'CANCELLED'`
- `MatchParticipant.team`: `'TEAM_A'`, `'TEAM_B'`

---

## 6. Index Specification

To ensure high-throughput low-latency matchmaking and real-time leaderboard polling, the following index strategy is implemented:

### 6.1 Index Registry Table

| Table | Index Name | Type | Column(s) | Primary Use Case |
|---|---|---|---|---|
| `Player` | `PRIMARY` | B-TREE (Clustered) | `player_id` | Primary key lookups |
| `Player` | `uq_player_username` | B-TREE (Unique) | `username` | Authentication & profile search |
| `Player` | `uq_player_email` | B-TREE (Unique) | `email` | Registration & account verification |
| `Player` | `idx_player_status` | B-TREE | `status` | Filter players by active status |
| `Player` | `idx_player_skill_rating` | B-TREE | `skill_rating DESC` | Top player skill leaderboards |
| `MatchmakingQueue` | `PRIMARY` | B-TREE (Clustered) | `queue_id` | Primary key lookups |
| `MatchmakingQueue` | `uq_queue_player_id` | B-TREE (Unique) | `player_id` | Prevent duplicate queuing & fetch by player |
| `MatchmakingQueue` | `idx_queue_matching` | B-TREE | `status`, `preferred_mode`, `skill_rating` | Matchmaking engine player pairing query |
| `MatchmakingQueue` | `idx_queue_start_time` | B-TREE | `queue_start_time ASC` | FIFO queue priority calculation |
| `Match` | `PRIMARY` | B-TREE (Clustered) | `match_id` | Primary key lookups |
| `Match` | `idx_match_status` | B-TREE | `status` | Filter active/pending/completed matches |
| `Match` | `idx_match_type` | B-TREE | `match_type` | Filter matches by game mode |
| `Match` | `idx_match_created_at` | B-TREE | `created_at DESC` | Recent matches timeline |
| `MatchParticipant` | `PRIMARY` | B-TREE (Clustered) | `participant_id` | Primary key lookups |
| `MatchParticipant` | `uq_match_player` | B-TREE (Unique) | `match_id`, `player_id` | Prevent duplicate player entry per match |
| `MatchParticipant` | `idx_participant_player_id` | B-TREE | `player_id` | Player match history retrieval |
| `MatchParticipant` | `idx_participant_match_id` | B-TREE | `match_id` | Match participant roster lookup |
| `MatchResult` | `PRIMARY` | B-TREE (Clustered) | `result_id` | Primary key lookups |
| `MatchResult` | `uq_result_match_id` | B-TREE (Unique) | `match_id` | 1:1 match outcome lookup |
| `MatchResult` | `idx_result_winner_id` | B-TREE | `winner_id` | Player victory aggregation |
| `MatchResult` | `idx_result_loser_id` | B-TREE | `loser_id` | Player defeat aggregation |
| `LeaderboardEntry` | `PRIMARY` | B-TREE (Clustered) | `leaderboard_id` | Primary key lookups |
| `LeaderboardEntry` | `uq_leaderboard_player_id` | B-TREE (Unique) | `player_id` | Direct player standing lookup |
| `LeaderboardEntry` | `idx_leaderboard_rank` | B-TREE | `rank_position ASC` | Top N leaderboard display pagination |
| `LeaderboardEntry` | `idx_leaderboard_skill` | B-TREE | `skill_rating DESC` | Skill-based leaderboard sorting |

### 6.2 Matchmaking Engine Optimization Note
The composite index `idx_queue_matching (status, preferred_mode, skill_rating)` enables the matchmaking daemon to execute range scans in $O(\log N)$ time:
```sql
SELECT queue_id, player_id, skill_rating 
FROM MatchmakingQueue 
WHERE status = 'WAITING' 
  AND preferred_mode = 'RANKED' 
  AND skill_rating BETWEEN ? AND ? 
ORDER BY queue_start_time ASC;
```

---

## 7. Complete DDL Script (MySQL 8.0+)

```sql
-- Create Database
CREATE DATABASE IF NOT EXISTS MatchArenaDB
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE MatchArenaDB;

-- 1. Table: Player
CREATE TABLE IF NOT EXISTS Player (
    player_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    skill_rating INT NOT NULL DEFAULT 1000,
    wins INT NOT NULL DEFAULT 0,
    losses INT NOT NULL DEFAULT 0,
    status ENUM('ONLINE', 'OFFLINE', 'IN_MATCH') NOT NULL DEFAULT 'ONLINE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_player_username UNIQUE (username),
    CONSTRAINT uq_player_email UNIQUE (email),
    CONSTRAINT chk_player_skill_rating CHECK (skill_rating >= 0),
    CONSTRAINT chk_player_wins CHECK (wins >= 0),
    CONSTRAINT chk_player_losses CHECK (losses >= 0),
    INDEX idx_player_status (status),
    INDEX idx_player_skill_rating (skill_rating DESC)
) ENGINE=InnoDB;

-- 2. Table: MatchmakingQueue
CREATE TABLE IF NOT EXISTS MatchmakingQueue (
    queue_id INT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL,
    skill_rating INT NOT NULL,
    queue_start_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('WAITING', 'MATCHED', 'CANCELLED') NOT NULL DEFAULT 'WAITING',
    preferred_mode ENUM('RANKED', 'CASUAL') NOT NULL DEFAULT 'RANKED',
    CONSTRAINT uq_queue_player_id UNIQUE (player_id),
    CONSTRAINT fk_queue_player FOREIGN KEY (player_id)
        REFERENCES Player (player_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_queue_skill_rating CHECK (skill_rating >= 0),
    INDEX idx_queue_matching (status, preferred_mode, skill_rating),
    INDEX idx_queue_start_time (queue_start_time ASC)
) ENGINE=InnoDB;

-- 3. Table: Match
CREATE TABLE IF NOT EXISTS `Match` (
    match_id INT AUTO_INCREMENT PRIMARY KEY,
    match_type ENUM('RANKED', 'CASUAL') NOT NULL DEFAULT 'RANKED',
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NULL DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_match_status (status),
    INDEX idx_match_type (match_type),
    INDEX idx_match_created_at (created_at DESC)
) ENGINE=InnoDB;

-- 4. Table: MatchParticipant
CREATE TABLE IF NOT EXISTS MatchParticipant (
    participant_id INT AUTO_INCREMENT PRIMARY KEY,
    match_id INT NOT NULL,
    player_id INT NOT NULL,
    team ENUM('TEAM_A', 'TEAM_B') NOT NULL,
    join_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_match_player UNIQUE (match_id, player_id),
    CONSTRAINT fk_participant_match FOREIGN KEY (match_id)
        REFERENCES `Match` (match_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_participant_player FOREIGN KEY (player_id)
        REFERENCES Player (player_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    INDEX idx_participant_player_id (player_id),
    INDEX idx_participant_match_id (match_id)
) ENGINE=InnoDB;

-- 5. Table: MatchResult
CREATE TABLE IF NOT EXISTS MatchResult (
    result_id INT AUTO_INCREMENT PRIMARY KEY,
    match_id INT NOT NULL,
    winner_id INT NULL DEFAULT NULL,
    loser_id INT NULL DEFAULT NULL,
    winner_score INT NOT NULL DEFAULT 0,
    loser_score INT NOT NULL DEFAULT 0,
    duration_seconds INT NULL DEFAULT NULL,
    completed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_result_match_id UNIQUE (match_id),
    CONSTRAINT fk_result_match FOREIGN KEY (match_id)
        REFERENCES `Match` (match_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_result_winner FOREIGN KEY (winner_id)
        REFERENCES Player (player_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    CONSTRAINT fk_result_loser FOREIGN KEY (loser_id)
        REFERENCES Player (player_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    CONSTRAINT chk_result_winner_score CHECK (winner_score >= 0),
    CONSTRAINT chk_result_loser_score CHECK (loser_score >= 0),
    CONSTRAINT chk_result_duration CHECK (duration_seconds IS NULL OR duration_seconds >= 0),
    INDEX idx_result_winner_id (winner_id),
    INDEX idx_result_loser_id (loser_id)
) ENGINE=InnoDB;

-- 6. Table: LeaderboardEntry
CREATE TABLE IF NOT EXISTS LeaderboardEntry (
    leaderboard_id INT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL,
    rank_position INT NOT NULL,
    total_wins INT NOT NULL DEFAULT 0,
    total_losses INT NOT NULL DEFAULT 0,
    win_rate DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    skill_rating INT NOT NULL DEFAULT 1000,
    last_updated TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_leaderboard_player_id UNIQUE (player_id),
    CONSTRAINT fk_leaderboard_player FOREIGN KEY (player_id)
        REFERENCES Player (player_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_leaderboard_rank CHECK (rank_position >= 1),
    CONSTRAINT chk_leaderboard_wins CHECK (total_wins >= 0),
    CONSTRAINT chk_leaderboard_losses CHECK (total_losses >= 0),
    CONSTRAINT chk_leaderboard_win_rate CHECK (win_rate BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_leaderboard_skill_rating CHECK (skill_rating >= 0),
    INDEX idx_leaderboard_rank (rank_position ASC),
    INDEX idx_leaderboard_skill (skill_rating DESC)
) ENGINE=InnoDB;
```
