package com.voiceassistant.reminder;

import com.voiceassistant.database.DatabaseHandler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * ReminderManager handles all reminder-related operations
 */
public class ReminderManager {
    private DatabaseHandler dbHandler;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    public ReminderManager(DatabaseHandler dbHandler) {
        this.dbHandler = dbHandler;
    }
    
    /**
     * Add a new reminder
     */
    public String addReminder(String title, String description, String timeString) {
        try {
            // Parse the time string
            LocalDateTime reminderTime = parseTimeString(timeString);
            String formattedTime = reminderTime.format(TIME_FORMATTER);
            
            // Add to database
            boolean success = dbHandler.addReminder(title, description, formattedTime);
            
            if (success) {
                return "Reminder set for " + formattedTime + ": " + title;
            } else {
                return "Failed to add reminder";
            }
        } catch (DateTimeParseException e) {
            return "Invalid time format. Please use format like '6 PM' or '18:00'";
        }
    }
    
    /**
     * Get all active reminders
     */
    public List<Map<String, String>> getAllReminders() {
        return dbHandler.getReminders();
    }
    
    /**
     * Get reminders as formatted string
     */
    public String getRemindersAsString() {
        List<Map<String, String>> reminders = getAllReminders();
        
        if (reminders.isEmpty()) {
            return "You have no active reminders";
        }
        
        StringBuilder sb = new StringBuilder("Your reminders:\n");
        for (Map<String, String> reminder : reminders) {
            sb.append(String.format("%s. %s - %s\n", 
                reminder.get("id"),
                reminder.get("title"),
                reminder.get("reminder_time")
            ));
        }
        
        return sb.toString();
    }
    
    /**
     * Complete a reminder
     */
    public String completeReminder(int id) {
        boolean success = dbHandler.completeReminder(id);
        return success ? "Reminder completed" : "Failed to complete reminder";
    }
    
    /**
     * Delete a reminder
     */
    public String deleteReminder(int id) {
        boolean success = dbHandler.deleteReminder(id);
        return success ? "Reminder deleted" : "Failed to delete reminder";
    }
    
    /**
     * Parse natural language time string to LocalDateTime
     */
    private LocalDateTime parseTimeString(String timeString) {
        LocalDateTime now = LocalDateTime.now();
        timeString = timeString.toLowerCase().trim();
        
        // Handle "6 PM", "6:30 PM" format
        if (timeString.contains("pm") || timeString.contains("am")) {
            String[] parts = timeString.split("\\s+");
            String timePart = parts[0];
            boolean isPM = timeString.contains("pm");
            
            int hour, minute = 0;
            
            if (timePart.contains(":")) {
                String[] timeParts = timePart.split(":");
                hour = Integer.parseInt(timeParts[0]);
                minute = Integer.parseInt(timeParts[1]);
            } else {
                hour = Integer.parseInt(timePart);
            }
            
            // Convert to 24-hour format
            if (isPM && hour != 12) {
                hour += 12;
            } else if (!isPM && hour == 12) {
                hour = 0;
            }
            
            LocalDateTime reminderTime = now.withHour(hour).withMinute(minute).withSecond(0);
            
            // If time has passed today, set for tomorrow
            if (reminderTime.isBefore(now)) {
                reminderTime = reminderTime.plusDays(1);
            }
            
            return reminderTime;
        }
        
        // Handle "18:00" format
        if (timeString.matches("\\d{1,2}:\\d{2}")) {
            String[] parts = timeString.split(":");
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);
            
            LocalDateTime reminderTime = now.withHour(hour).withMinute(minute).withSecond(0);
            
            // If time has passed today, set for tomorrow
            if (reminderTime.isBefore(now)) {
                reminderTime = reminderTime.plusDays(1);
            }
            
            return reminderTime;
        }
        
        // Handle "in X hours/minutes"
        if (timeString.startsWith("in ")) {
            String[] parts = timeString.split("\\s+");
            int amount = Integer.parseInt(parts[1]);
            String unit = parts[2].toLowerCase();
            
            if (unit.startsWith("hour")) {
                return now.plusHours(amount);
            } else if (unit.startsWith("minute")) {
                return now.plusMinutes(amount);
            }
        }
        
        throw new DateTimeParseException("Unsupported time format", timeString, 0);
    }
    
    /**
     * Check for due reminders
     */
    public List<Map<String, String>> checkDueReminders() {
        List<Map<String, String>> allReminders = getAllReminders();
        LocalDateTime now = LocalDateTime.now();
        
        return allReminders.stream()
            .filter(reminder -> {
                try {
                    LocalDateTime reminderTime = LocalDateTime.parse(
                        reminder.get("reminder_time"), TIME_FORMATTER
                    );
                    return reminderTime.isBefore(now) || reminderTime.isEqual(now);
                } catch (Exception e) {
                    return false;
                }
            })
            .toList();
    }
}
