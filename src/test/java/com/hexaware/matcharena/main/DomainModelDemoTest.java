package com.hexaware.matcharena.main;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * JUnit 5 test verifying the Sprint 2 domain model console demo runs without database connectivity.
 */
public class DomainModelDemoTest {

    @Test
    public void testRunDemoExecutesOfflineWithoutErrors() {
        assertDoesNotThrow(DomainModelDemo::runDemo);
    }
}
