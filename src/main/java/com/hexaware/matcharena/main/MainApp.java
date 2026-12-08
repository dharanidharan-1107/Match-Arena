package com.hexaware.matcharena.main;

import com.hexaware.matcharena.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Main application entry point for Match Arena.
 * Runs the Sprint 3 simulation demo by default; supports --sprint2, --all, and --db flags.
 */
public class MainApp {

    public static void main(String[] args) {
        System.out.println("Match Arena - Real-Time Multiplayer Matchmaking and Leaderboard System");

        String mode = (args != null && args.length > 0) ? args[0] : "--sprint3";

        if ("--sprint2".equalsIgnoreCase(mode)) {
            DomainModelDemo.runDemo();
        } else if ("--all".equalsIgnoreCase(mode)) {
            DomainModelDemo.runDemo();
            SimulationDemo.runDemo();
        } else {
            SimulationDemo.runDemo();
        }

        if ("--db".equalsIgnoreCase(mode)) {
            checkDatabaseConnection();
        }
    }

    private static void checkDatabaseConnection() {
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
