package com.hexaware.matcharena.exception;

import com.hexaware.matcharena.dao.InMemoryMatchArenaService;
import com.hexaware.matcharena.entity.MatchmakingQueue;
import com.hexaware.matcharena.entity.Player;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for TC05: PlayerNotFoundException raised for missing playerId, not raised for valid player.
 */
public class PlayerNotFoundExceptionTest {

    @Test
    public void testMissingPlayerThrowsPlayerNotFoundExceptionWithMessage() {
        InMemoryMatchArenaService service = new InMemoryMatchArenaService();

        PlayerNotFoundException ex = assertThrows(PlayerNotFoundException.class,
                () -> service.enqueuePlayer(404, "EU"));
        assertTrue(ex.getMessage().contains("404"));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    public void testExistingPlayerDoesNotThrow() {
        InMemoryMatchArenaService service = new InMemoryMatchArenaService();
        LocalDateTime now = LocalDateTime.now();
        service.registerPlayer(new Player(42, "valid_player", "valid@ma.io", "EU", 1500, 1, 0, "ONLINE", now, now));

        MatchmakingQueue entry = assertDoesNotThrow(() -> service.enqueuePlayer(42, "EU"));
        assertNotNull(entry);
        assertEquals(42, entry.getPlayerId());
    }
}
