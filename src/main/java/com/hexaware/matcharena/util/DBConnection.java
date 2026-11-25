package com.hexaware.matcharena.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton database connection utility for the Match Arena system.
 * Connects to MySQL database 'MatchArenaDB' on localhost:3306.
 */
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/MatchArenaDB";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    private static Connection connection = null;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
        }
    }

    private DBConnection() {
        // Private constructor to prevent instantiation
    }

    /**
     * Returns an active database connection.
     * Establishes a new connection if none exists or if the existing one is closed.
     *
     * @return java.sql.Connection instance
     * @throws SQLException if a database access error occurs
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    /**
     * Closes the specified database connection.
     *
     * @param conn the Connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }

    /**
     * Closes the singleton database connection instance if open.
     */
    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }
}
