package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.LeaderboardEntry;
import com.hexaware.matcharena.entity.MatchFormationResult;
import com.hexaware.matcharena.entity.MatchParticipant;
import com.hexaware.matcharena.entity.MatchResult;
import com.hexaware.matcharena.entity.MatchmakingQueue;
import com.hexaware.matcharena.entity.Player;
import com.hexaware.matcharena.exception.MatchNotFoundException;
import com.hexaware.matcharena.exception.PlayerBannedException;
import com.hexaware.matcharena.exception.PlayerNotFoundException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for InMemoryMatchArenaService including TC07 concurrency safety.
 */
public class InMemoryMatchArenaServiceTest {

    @Test
    public void testEndToEndInMemoryServiceLifecycle()
            throws PlayerNotFoundException, PlayerBannedException, MatchNotFoundException {
        InMemoryMatchArenaService service = new InMemoryMatchArenaService();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 1; i <= 4; i++) {
            service.registerPlayer(new Player(i, "user_" + i, "u" + i + "@ma.io", "NA",
                    1500, 0, 0, "ONLINE", now, now));
            service.enqueuePlayer(i, "NA");
        }

        MatchFormationResult formation = service.formMatch("NA");
        assertNotNull(formation);
        int matchId = formation.getMatch().getMatchId();

        MatchResult result = service.submitMatchResult(matchId, 1);
        assertNotNull(result);

        Player winner = service.updateRating(result.getWinnerId(), matchId);
        assertTrue(winner.getSkillRating() > 1500);

        List<LeaderboardEntry> snapshot = service.getLeaderboardSnapshot("NA", 2);
        assertEquals(2, snapshot.size());
        assertEquals(1, snapshot.get(0).getRankPosition());
    }

    @Test
    public void testDequeuePlayerCancelsWaitingEntry() throws PlayerNotFoundException, PlayerBannedException {
        InMemoryMatchArenaService service = new InMemoryMatchArenaService();
        LocalDateTime now = LocalDateTime.now();
        service.registerPlayer(new Player(99, "cancel_user", "c@ma.io", "EU", 1300, 0, 0, "ONLINE", now, now));
        MatchmakingQueue entry = service.enqueuePlayer(99, "EU");

        assertTrue(service.dequeuePlayer(entry.getQueueId()));
        assertEquals("CANCELLED", entry.getStatus());
        assertFalse(service.dequeuePlayer(entry.getQueueId()));
    }

    @Test
    public void testSubmitResultMissingMatchThrowsMatchNotFoundException() {
        InMemoryMatchArenaService service = new InMemoryMatchArenaService();
        assertThrows(MatchNotFoundException.class, () -> service.submitMatchResult(999, 1));
    }

    @Test
    public void testConcurrentFormMatchNeverClaimsSamePlayerTwice() throws Exception {
        InMemoryMatchArenaService service = new InMemoryMatchArenaService();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 1; i <= 4; i++) {
            service.registerPlayer(new Player(i, "conc_" + i, "conc" + i + "@ma.io", "NA",
                    1500, 0, 0, "ONLINE", now, now));
            service.enqueuePlayer(i, "NA");
        }

        CountDownLatch startGate = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            Callable<MatchFormationResult> task = () -> {
                startGate.await();
                return service.formMatch("NA");
            };
            Future<MatchFormationResult> f1 = pool.submit(task);
            Future<MatchFormationResult> f2 = pool.submit(task);
            startGate.countDown();

            MatchFormationResult r1 = f1.get();
            MatchFormationResult r2 = f2.get();

            List<MatchFormationResult> nonNull = new ArrayList<>();
            if (r1 != null) nonNull.add(r1);
            if (r2 != null) nonNull.add(r2);

            assertEquals(1, nonNull.size(), "Exactly one concurrent formMatch call should claim the 4 players");
            Set<Integer> claimedIds = new HashSet<>();
            for (MatchParticipant p : nonNull.get(0).getParticipants()) {
                assertTrue(claimedIds.add(p.getPlayerId()), "No player can be claimed twice");
            }
        }
    }
}
