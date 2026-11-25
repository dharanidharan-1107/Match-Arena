package com.hexaware.matcharena.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for DBConnection utility.
 */
public class DBConnectionTest {

    private Connection connection;

    @AfterEach
    public void tearDown() {
        if (connection != null) {
            DBConnection.closeConnection(connection);
        }
    }

    @Test
    public void testGetConnectionNotNull() throws SQLException {
        connection = DBConnection.getConnection();
        assertNotNull(connection, "Database connection should not be null");
    }

    @Test
    public void testGetConnectionIsValid() throws SQLException {
        connection = DBConnection.getConnection();
        assertNotNull(connection, "Database connection should not be null");
        assertTrue(connection.isValid(5), "Database connection should be valid within 5 seconds");
    }

    @Test
    public void testCloseConnection() throws SQLException {
        connection = DBConnection.getConnection();
        assertNotNull(connection, "Database connection should not be null");
        DBConnection.closeConnection(connection);
        assertTrue(connection.isClosed(), "Database connection should be closed");
    }
}
