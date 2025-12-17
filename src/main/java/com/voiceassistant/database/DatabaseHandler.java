package com.voiceassistant.database;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DatabaseHandler manages all SQLite database operations
 * Stores reminders, settings, and command history
 */
public class DatabaseHandler {
    private static final String DB_URL = "jdbc:sqlite:voice_assistant.db";
    private Connection connection;
    
    public DatabaseHandler() {
        initializeDatabase();
    }
    
    /**
     * Initialize database connection and create tables
     */
    private void initializeDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTables();
            System.out.println("Database initialized successfully");
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
    
    /**
     * Create necessary tables if they don't exist
     */
    private void createTables() throws SQLException {
        String remindersTable = """
            CREATE TABLE IF NOT EXISTS reminders (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT,
                reminder_time TEXT NOT NULL,
                created_at TEXT NOT NULL,
                is_completed INTEGER DEFAULT 0
            )
        """;
        
        String settingsTable = """
            CREATE TABLE IF NOT EXISTS settings (
                key TEXT PRIMARY KEY,
                value TEXT NOT NULL
            )
        """;
        
        String historyTable = """
            CREATE TABLE IF NOT EXISTS command_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                command TEXT NOT NULL,
                response TEXT,
                timestamp TEXT NOT NULL,
                mode TEXT NOT NULL
            )
        """;
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(remindersTable);
            stmt.execute(settingsTable);
            stmt.execute(historyTable);
        }
    }
    
    // ==================== REMINDER OPERATIONS ====================
    
    /**
     * Add a new reminder to the database
     */
    public boolean addReminder(String title, String description, String reminderTime) {
        String sql = "INSERT INTO reminders (title, description, reminder_time, created_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, title);
            pstmt.setString(2, description);
            pstmt.setString(3, reminderTime);
            pstmt.setString(4, getCurrentTimestamp());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error adding reminder: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get all active reminders
     */
    public List<Map<String, String>> getReminders() {
        List<Map<String, String>> reminders = new ArrayList<>();
        String sql = "SELECT * FROM reminders WHERE is_completed = 0 ORDER BY reminder_time";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Map<String, String> reminder = new HashMap<>();
                reminder.put("id", String.valueOf(rs.getInt("id")));
                reminder.put("title", rs.getString("title"));
                reminder.put("description", rs.getString("description"));
                reminder.put("reminder_time", rs.getString("reminder_time"));
                reminder.put("created_at", rs.getString("created_at"));
                reminders.add(reminder);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving reminders: " + e.getMessage());
        }
        
        return reminders;
    }
    
    /**
     * Mark a reminder as completed
     */
    public boolean completeReminder(int id) {
        String sql = "UPDATE reminders SET is_completed = 1 WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error completing reminder: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Delete a reminder
     */
    public boolean deleteReminder(int id) {
        String sql = "DELETE FROM reminders WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error deleting reminder: " + e.getMessage());
            return false;
        }
    }
    
    // ==================== SETTINGS OPERATIONS ====================
    
    /**
     * Save a setting
     */
    public boolean saveSetting(String key, String value) {
        String sql = "INSERT OR REPLACE INTO settings (key, value) VALUES (?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, key);
            pstmt.setString(2, value);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving setting: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get a setting value
     */
    public String getSetting(String key, String defaultValue) {
        String sql = "SELECT value FROM settings WHERE key = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, key);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("value");
            }
        } catch (SQLException e) {
            System.err.println("Error getting setting: " + e.getMessage());
        }
        return defaultValue;
    }
    
    // ==================== COMMAND HISTORY OPERATIONS ====================
    
    /**
     * Save command to history
     */
    public boolean saveCommandHistory(String command, String response, String mode) {
        String sql = "INSERT INTO command_history (command, response, timestamp, mode) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, command);
            pstmt.setString(2, response);
            pstmt.setString(3, getCurrentTimestamp());
            pstmt.setString(4, mode);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving command history: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get recent command history
     */
    public List<Map<String, String>> getCommandHistory(int limit) {
        List<Map<String, String>> history = new ArrayList<>();
        String sql = "SELECT * FROM command_history ORDER BY timestamp DESC LIMIT ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Map<String, String> entry = new HashMap<>();
                entry.put("command", rs.getString("command"));
                entry.put("response", rs.getString("response"));
                entry.put("timestamp", rs.getString("timestamp"));
                entry.put("mode", rs.getString("mode"));
                history.add(entry);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving command history: " + e.getMessage());
        }
        
        return history;
    }
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Get current timestamp
     */
    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    /**
     * Close database connection
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database: " + e.getMessage());
        }
    }
}
