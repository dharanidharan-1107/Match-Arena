package com.hexaware.matcharena.main;

import com.hexaware.matcharena.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Main application entry point for Match Arena.
 */
public class MainApp {

    public static void main(String[] args) {
        System.out.println("Match Arena - Real-Time Multiplayer Matchmaking and Leaderboard System");

        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            if (connection != null && !connection.isClosed()) {
                System.out.println("Database connection established successfully!");
            } else {
                System.out.println("Failed to establish database connection.");
            }
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
        } finally {
            if (connection != null) {
                DBConnection.closeConnection(connection);
                System.out.println("Database connection closed.");
            }
        }
    }
}
