package com.hexaware.matcharena.main;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * JUnit 5 test verifying the Sprint 3 simulation demo runs cleanly offline.
 */
public class SimulationDemoTest {

    @Test
    public void testSimulationDemoRunsWithoutDatabase() {
        assertDoesNotThrow(SimulationDemo::runDemo);
    }
}
