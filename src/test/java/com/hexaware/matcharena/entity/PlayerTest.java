package com.hexaware.matcharena.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for Player entity.
 */
public class PlayerTest {

    @Test
    public void testPlayerDefaultConstructor() {
        Player player = new Player();
        assertNotNull(player, "Player instance should not be null");
        assertEquals(1000, player.getSkillRating(), "Default skill rating should be 1000");
        assertEquals(0, player.getWins(), "Default wins should be 0");
        assertEquals(0, player.getLosses(), "Default losses should be 0");
    }

    @Test
    public void testPlayerParameterizedConstructor() {
        LocalDateTime now = LocalDateTime.now();
        Player player = new Player(1, "pro_gamer", "progamer@example.com", 1500, 10, 2, "ONLINE", now, now);

        assertNotNull(player, "Player instance should not be null");
        assertEquals(1, player.getPlayerId());
        assertEquals("pro_gamer", player.getUsername());
        assertEquals("progamer@example.com", player.getEmail());
        assertEquals(1500, player.getSkillRating());
        assertEquals(10, player.getWins());
        assertEquals(2, player.getLosses());
        assertEquals("ONLINE", player.getStatus());
        assertEquals(now, player.getCreatedAt());
        assertEquals(now, player.getUpdatedAt());
    }

    @Test
    public void testSettersAndGetters() {
        Player player = new Player();
        LocalDateTime now = LocalDateTime.now();

        player.setPlayerId(2);
        player.setUsername("shadow_striker");
        player.setEmail("shadow@example.com");
        player.setSkillRating(1200);
        player.setWins(5);
        player.setLosses(3);
        player.setStatus("OFFLINE");
        player.setCreatedAt(now);
        player.setUpdatedAt(now);

        assertEquals(2, player.getPlayerId());
        assertEquals("shadow_striker", player.getUsername());
        assertEquals("shadow@example.com", player.getEmail());
        assertEquals(1200, player.getSkillRating());
        assertEquals(5, player.getWins());
        assertEquals(3, player.getLosses());
        assertEquals("OFFLINE", player.getStatus());
        assertEquals(now, player.getCreatedAt());
        assertEquals(now, player.getUpdatedAt());
    }

    @Test
    public void testToString() {
        Player player = new Player();
        player.setUsername("testUser");
        String result = player.toString();
        assertNotNull(result, "toString should not return null");
        assertTrue(result.contains("testUser"), "toString should contain the username");
    }
}
