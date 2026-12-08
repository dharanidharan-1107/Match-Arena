package com.hexaware.matcharena.exception;

import com.hexaware.matcharena.dao.InMemoryMatchArenaService;
import com.hexaware.matcharena.entity.MatchmakingQueue;
import com.hexaware.matcharena.entity.Player;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for TC04: PlayerBannedException thrown when banned, and not thrown for valid players.
 */
public class PlayerBannedExceptionTest {

    @Test
    public void testBannedPlayerThrowsPlayerBannedExceptionWithMessage() throws PlayerNotFoundException {
        InMemoryMatchArenaService service = new InMemoryMatchArenaService();
        LocalDateTime now = LocalDateTime.now();
        service.registerPlayer(new Player(10, "toxic_user", "toxic@ma.io", "NA", 1400, 2, 3, "ONLINE", now, now));

        service.banPlayer(10, Duration.ofMinutes(30), "Abusive chat");

        PlayerBannedException ex = assertThrows(PlayerBannedException.class,
                () -> service.enqueuePlayer(10, "NA"));
        assertEquals(10, ex.getPlayerId());
        assertTrue(ex.getMessage().contains("banned"));
        assertTrue(ex.getMessage().contains("Abusive chat"));
    }

    @Test
    public void testValidOrUnbannedPlayerDoesNotThrow() throws PlayerNotFoundException {
        InMemoryMatchArenaService service = new InMemoryMatchArenaService();
        LocalDateTime now = LocalDateTime.now();
        service.registerPlayer(new Player(11, "fair_user", "fair@ma.io", "NA", 1400, 5, 2, "ONLINE", now, now));

        service.banPlayer(11, Duration.ofMinutes(15), "Temp timeout");
        service.unbanPlayer(11);

        MatchmakingQueue entry = assertDoesNotThrow(() -> service.enqueuePlayer(11, "NA"));
        assertNotNull(entry);
        assertEquals("WAITING", entry.getStatus());
    }
}
