package com.voiceassistant.command;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

import com.voiceassistant.ai.MistralAIEngine;
import com.voiceassistant.database.DatabaseHandler;
import com.voiceassistant.network.NetworkManager;
import com.voiceassistant.reminder.ReminderManager;

/**
 * CommandProcessor interprets user commands and executes appropriate actions
 * Now enhanced with AI intelligence for complex queries
 */
public class CommandProcessor {
    private final DatabaseHandler dbHandler;
    private final NetworkManager networkManager;
    private final ReminderManager reminderManager;
    private final ActionExecutor actionExecutor;
    private final MistralAIEngine aiEngine;
    private final Random random = new Random();
    
    // Offline jokes database
    private static final String[] JOKES = {
        "Why don't scientists trust atoms? Because they make up everything!",
        "Why did the scarecrow win an award? He was outstanding in his field!",
        "Why don't eggs tell jokes? They'd crack each other up!",
        "What do you call a bear with no teeth? A gummy bear!",
        "Why did the math book look so sad? Because it had too many problems!",
        "What do you call a fake noodle? An impasta!",
        "Why can't you hear a pterodactyl use the bathroom? Because the P is silent!",
        "What did one wall say to the other? I'll meet you at the corner!"
    };
    
    public CommandProcessor(DatabaseHandler dbHandler, NetworkManager networkManager, 
                          ReminderManager reminderManager, MistralAIEngine aiEngine) {
        this.dbHandler = dbHandler;
        this.networkManager = networkManager;
        this.reminderManager = reminderManager;
        this.aiEngine = aiEngine;
        this.actionExecutor = new ActionExecutor();
    }
    
    /**
     * Process user command and return response
     * Now with AI intelligence for complex queries
     */
    public String processCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return "I didn't catch that. Please try again.";
        }

        // Check if this should be handled by AI or local system
        if (MistralAIEngine.shouldUseAI(command)) {
            try {
                return aiEngine.processQuery(command);
            } catch (Exception e) {
                // Fallback to local processing if AI fails
                return processLocalCommand(command.toLowerCase().trim());
            }
        } else {
            return processLocalCommand(command.toLowerCase().trim());
        }
    }
    
    /**
     * Process local system commands (time, date, apps, etc.)
     */
    private String processLocalCommand(String command) {
        
        // SMART COMMAND NORMALIZATION - Fix common recognition issues
        command = normalizeCommand(command);
        
        String response;
        
        // Save command to history
        String mode = networkManager.getCurrentMode();
        
        try {
            // COMPLEX COMMANDS (handle these first before simple ones)
            if (command.contains("open") && command.contains("search")) {
                response = handleComplexOpenAndSearchCommand(command);
            }
            
            // TIME & DATE COMMANDS
            else if (command.contains("time") || command.contains("what time")) {
                response = getCurrentTime();
            }
            else if (command.contains("date") || command.contains("what date") || 
                     command.contains("today")) {
                response = getCurrentDate();
            }
            
            // REMINDER COMMANDS
            else if (command.contains("set reminder") || command.contains("remind me")) {
                response = handleReminderCommand(command);
            }
            else if (command.contains("show reminder") || command.contains("my reminder") ||
                     command.contains("list reminder")) {
                response = reminderManager.getRemindersAsString();
            }
            else if (command.contains("delete reminder")) {
                response = handleDeleteReminder(command);
            }
            
            // SEARCH COMMANDS (standalone search)
            else if ((command.contains("search") || command.contains("google") || command.contains("look up")) 
                     && !command.contains("open")) {
                response = handleSearchCommand(command);
            }
            
            // APPLICATION COMMANDS
            else if (command.contains("open")) {
                response = handleOpenCommand(command);
            }
            
            // JOKE COMMAND
            else if (command.contains("joke") || command.contains("make me laugh")) {
                response = getRandomJoke();
            }
            
            // WEATHER COMMAND
            else if (command.contains("weather")) {
                response = handleWeatherCommand(command);
            }
            
            // HELP COMMAND
            else if (command.contains("help") || command.contains("what can you do")) {
                response = getHelpMessage();
            }
            
            // STATUS COMMAND
            else if (command.contains("status") || command.contains("mode")) {
                response = "Current mode: " + mode + ". I am running in " + mode.toLowerCase() + " mode.";
            }
            
            // EXIT COMMAND
            else if (command.contains("exit") || command.contains("quit") || 
                     command.contains("goodbye") || command.contains("bye")) {
                response = "Goodbye! Have a great day!";
            }
            
            // UNKNOWN COMMAND
            else {
                if (networkManager.isOnline()) {
                    response = "I'm not sure how to handle that yet. In online mode, I could search for: " + command;
                } else {
                    response = "I didn't understand that command. Say 'help' to see what I can do.";
                }
            }
            
        } catch (Exception e) {
            response = "Sorry, I encountered an error: " + e.getMessage();
        }
        
        // Save to history
        dbHandler.saveCommandHistory(command, response, mode);
        
        return response;
    }
    
    /**
     * Get current time
     */
    private String getCurrentTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a");
        return "The current time is " + now.format(formatter);
    }
    
    /**
     * Get current date
     */
    private String getCurrentDate() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
        return "Today is " + now.format(formatter);
    }
    
    /**
     * Handle reminder command
     */
    private String handleReminderCommand(String command) {
        // Extract reminder details
        // Format: "set reminder to [task] at [time]"
        String task = "reminder";
        String time = "6 PM";
        
        if (command.contains(" to ") && command.contains(" at ")) {
            String[] parts = command.split(" to ");
            if (parts.length > 1) {
                String secondPart = parts[1];
                String[] timeParts = secondPart.split(" at ");
                if (timeParts.length > 1) {
                    task = timeParts[0].trim();
                    time = timeParts[1].trim();
                }
            }
        } else if (command.contains(" at ")) {
            String[] parts = command.split(" at ");
            if (parts.length > 1) {
                time = parts[1].trim();
            }
        }
        
        return reminderManager.addReminder(task, "", time);
    }
    
    /**
     * Handle delete reminder command
     */
    private String handleDeleteReminder(String command) {
        // Extract reminder ID
        try {
            String[] words = command.split("\\s+");
            for (int i = 0; i < words.length - 1; i++) {
                if (words[i].equals("reminder") || words[i].equals("number")) {
                    int id = Integer.parseInt(words[i + 1]);
                    return reminderManager.deleteReminder(id);
                }
            }
        } catch (NumberFormatException e) {
            return "Please specify the reminder number to delete";
        }
        return "Could not find reminder to delete";
    }
    
    /**
     * Handle complex command: "open [browser] and search for [query]"
     */
    private String handleComplexOpenAndSearchCommand(String command) {
        // Extract browser and search query
        String[] parts = command.split(" and search ");
        if (parts.length != 2) {
            return "I didn't understand that command format. Try: 'open chrome and search for current weather'";
        }
        
        String browserPart = parts[0].replace("open", "").trim();
        String searchPart = parts[1].replace("for", "").trim();
        
        // Default to chrome if no specific browser mentioned
        if (browserPart.isEmpty() || browserPart.equals("and search")) {
            browserPart = "chrome";
        }
        
        // First open the browser
        actionExecutor.openApplication(browserPart);
        
        // Then perform the search
        actionExecutor.searchWeb(searchPart);
        
        return "Opening " + browserPart + " and searching for: " + searchPart;
    }
    
    /**
     * Handle open application command
     */
    private String handleOpenCommand(String command) {
        String app = command.replace("open", "").trim();
        return actionExecutor.openApplication(app);
    }
    
    /**
     * Handle search command
     */
    private String handleSearchCommand(String command) {
        String query = "";
        
        // Handle different search patterns
        if (command.contains("search for")) {
            query = command.substring(command.indexOf("search for") + "search for".length()).trim();
        } else if (command.contains("search")) {
            query = command.replace("search", "").trim();
        } else if (command.contains("google")) {
            query = command.replace("google", "").trim();
        } else if (command.contains("look up")) {
            query = command.replace("look up", "").trim();
        }
        
        // Clean up common words
        query = query.replace("for", "").trim();
        
        if (query.isEmpty()) {
            return "What would you like me to search for?";
        }
        
        return actionExecutor.searchWeb(query);
    }
    
    /**
     * Handle weather command
     */
    private String handleWeatherCommand(String ignored) {
        if (networkManager.isOnline()) {
            return "Weather feature requires online API integration. Currently in development.";
        } else {
            return "Weather information requires internet connection. Currently offline.";
        }
    }
    
    /**
     * Get random joke
     */
    private String getRandomJoke() {
        return JOKES[random.nextInt(JOKES.length)];
    }
    
    /**
     * Get help message
     */
    private String getHelpMessage() {
        return """
            I can help you with the following commands:
            - "What time is it?" - Get current time
            - "What's the date?" - Get current date
            - "Set reminder to [task] at [time]" - Set a reminder
            - "Show reminders" - List all reminders
            - "Delete reminder [number]" - Delete a reminder
            - "Open [application]" - Open an application (e.g., notepad, calculator)
            - "Search [query]" - Search on the web
            - "Tell me a joke" - Hear a random joke
            - "Help" - Show this message
            - "Exit" - Close the assistant
            """;
    }
    
    /**
     * SMART COMMAND NORMALIZATION - Fix common speech recognition errors
     */
    private String normalizeCommand(String command) {
        System.out.println("📝 Original command: \"" + command + "\"");
        
        // Remove punctuation that confuses command matching
        command = command.replaceAll("[.,!?;:]", " ");
        
        // Improve command normalization:
        command = command.replaceAll("^can you ", "")
                        .replaceAll("^could you ", "")
                        .replaceAll("^would you ", "")
                        .replaceAll("^please ", "");
        
        // Fix common misrecognitions
        command = command.replaceAll("\\bnote\\b", "notepad")
                        .replaceAll("\\bcalc\\b", "calculator")
                        .replaceAll("\\bkrome\\b", "chrome")
                        .replaceAll("\\bfire fox\\b", "firefox");
        
        // Auto-add "open" for standalone app names
        String[] apps = {"notepad", "calculator", "chrome", "firefox", "excel", "word"};
        for (String app : apps) {
            if (command.equals(app) || command.endsWith(app)) {
                return "open " + app;
            }
        }
        
        // Auto-add "open" prefix for application names (if missing)
        String[] apps2 = {"notepad", "chrome", "calculator", "word", "excel", "powerpoint", 
                        "firefox", "edge", "explorer", "paint", "cmd", "terminal"};
        
        for (String app : apps2) {
            // If command contains app name but doesn't have "open", add it
            if (command.contains(app) && !command.contains("open") && 
                !command.contains("search") && !command.contains("google")) {
                command = "open " + command;
                System.out.println("✅ Auto-added 'open': \"" + command + "\"");
                break;
            }
        }
        
        // Fix time/date recognition
        if (command.contains("thyme") || command.contains("tyme")) {
            command = command.replace("thyme", "time").replace("tyme", "time");
        }
        
        // Fix "the time" variants
        if (command.matches(".*(the|what's|whats|give me|tell me).*time.*")) {
            command = "what time is it";
            System.out.println("✅ Normalized to time query: \"" + command + "\"");
        }
        
        // Fix "the date" variants
        if (command.matches(".*(the|what's|whats|today's|todays).*date.*")) {
            command = "what is the date";
            System.out.println("✅ Normalized to date query: \"" + command + "\"");
        }
        
        // Consolidate multiple spaces
        command = command.replaceAll("\\s+", " ").trim();
        
        System.out.println("✅ Normalized command: \"" + command + "\"");
        return command;
    }
}
