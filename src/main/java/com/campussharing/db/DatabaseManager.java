package com.campussharing.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages the SQLite database connection and initialises the schema on first run.
 */
public class DatabaseManager {

    private static final String DB_PATH =
            System.getProperty("user.home") + "/campus_sharing.db";
    private static final String URL = "jdbc:sqlite:" + DB_PATH;

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(URL);
            connection.setAutoCommit(true);
            initSchema();
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Failed to initialise database: " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL);
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to reconnect to database", e);
        }
        return connection;
    }

    private void initSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id               INTEGER PRIMARY KEY AUTOINCREMENT,
                    name             TEXT    NOT NULL,
                    email            TEXT    NOT NULL UNIQUE,
                    password         TEXT    NOT NULL,
                    student_id       TEXT    NOT NULL UNIQUE,
                    phone_number     TEXT,
                    whatsapp_number  TEXT,
                    created_at       TEXT    DEFAULT (datetime('now'))
                )
            """);

            // Migration: Add columns to users if they don't exist
            try {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN phone_number TEXT");
            } catch (SQLException ignored) {}
            try {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN whatsapp_number TEXT");
            } catch (SQLException ignored) {}

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS resources (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    title        TEXT    NOT NULL,
                    description  TEXT,
                    category     TEXT    NOT NULL,
                    condition    TEXT    NOT NULL,
                    availability INTEGER DEFAULT 1,
                    owner_id     INTEGER NOT NULL,
                    created_at   TEXT    DEFAULT (datetime('now')),
                    FOREIGN KEY (owner_id) REFERENCES users(id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS borrow_requests (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    resource_id  INTEGER NOT NULL,
                    borrower_id  INTEGER NOT NULL,
                    status       TEXT    DEFAULT 'PENDING',
                    request_date TEXT    DEFAULT (datetime('now')),
                    FOREIGN KEY (resource_id) REFERENCES resources(id),
                    FOREIGN KEY (borrower_id) REFERENCES users(id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS messages (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    sender_id    INTEGER NOT NULL,
                    receiver_id  INTEGER NOT NULL,
                    content      TEXT    NOT NULL,
                    timestamp    TEXT    DEFAULT (datetime('now')),
                    FOREIGN KEY (sender_id)   REFERENCES users(id),
                    FOREIGN KEY (receiver_id) REFERENCES users(id)
                )
            """);
        }
    }
}
