package com.voiceassistant;

import java.util.List;
import java.util.Map;

import com.voiceassistant.ai.MistralAIEngine;
import com.voiceassistant.command.CommandProcessor;
import com.voiceassistant.database.DatabaseHandler;
import com.voiceassistant.gui.AssistantGUI;
import com.voiceassistant.network.NetworkManager;
import com.voiceassistant.reminder.ReminderManager;
import com.voiceassistant.stt.GoogleCloudSTTEngine; // Google Cloud Speech-to-Text
import com.voiceassistant.tts.TTSEngine;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * VoiceAssistant - Main application with Google Cloud Speech-to-Text
 */
public class VoiceAssistant extends Application {
    
    // Core components
    private DatabaseHandler dbHandler;
    private NetworkManager networkManager;
    private ReminderManager reminderManager;
    private CommandProcessor commandProcessor;
    private TTSEngine ttsEngine;
    private GoogleCloudSTTEngine googleCloudSTT; // Google Cloud STT engine
    private MistralAIEngine mistralAI; // Mistral AI engine for intelligence
    private AssistantGUI gui;
    
    // Configuration
    private static final String GOOGLE_CREDENTIALS_PATH = "credentials/google-credentials.json";
    private static final String MISTRAL_API_KEY = "7l76mASi90l68ca8YwImA6p9ithg1fwG";
    private boolean ttsEnabled = true;
    
    public static void main(String[] args) {
        launch(args);
    }
    
    @Override
    public void start(Stage primaryStage) {
        System.out.println("=== Hybrid Voice Assistant Starting ===");
        
        // Initialize all components
        initializeComponents();
        
        // Create and start GUI
        gui = new AssistantGUI(this);
        gui.start(primaryStage);
        
        // Update GUI with current mode
        // gui.updateMode(networkManager.getCurrentMode()); // TODO: Implement updateMode in AssistantGUI
        
        // Start network monitoring
        networkManager.startMonitoring(30);
        
        // Start reminder monitoring
        startReminderMonitoring();
        
        System.out.println("=== Voice Assistant Ready ===");
    }
    
    /**
     * Initialize all system components
     */
    private void initializeComponents() {
        System.out.println("Initializing components...");
        
        // Database
        dbHandler = new DatabaseHandler();
        System.out.println("✓ Database initialized");
        
        // Network Manager
        networkManager = new NetworkManager();
        System.out.println("✓ Network manager initialized");
        
        // Reminder Manager
        reminderManager = new ReminderManager(dbHandler);
        System.out.println("✓ Reminder manager initialized");
        
        // Mistral AI Engine
        try {
            mistralAI = new MistralAIEngine(MISTRAL_API_KEY);
            System.out.println("✓ Mistral AI engine initialized");
            System.out.println("  Engine: Mistral AI for intelligent responses");
        } catch (Exception e) {
            System.out.println("✗ Mistral AI engine initialization failed: " + e.getMessage());
            throw new RuntimeException("Failed to initialize Mistral AI engine", e);
        }
        
        // Command Processor (with AI intelligence)
        commandProcessor = new CommandProcessor(dbHandler, networkManager, reminderManager, mistralAI);
        System.out.println("✓ Command processor initialized with AI intelligence");
        
        // Text-to-Speech Engine
        try {
            ttsEngine = new TTSEngine();
            if (ttsEngine.isInitialized()) {
                System.out.println("✓ TTS engine initialized");
                ttsEnabled = true;
            }
        } catch (Exception e) {
            System.out.println("⚠ TTS engine initialization failed");
            ttsEnabled = false;
        }
        
        // Google Cloud Speech-to-Text Engine (100% ONLINE)
        try {
            googleCloudSTT = new GoogleCloudSTTEngine(GOOGLE_CREDENTIALS_PATH);
            System.out.println("✓ Google Cloud STT engine initialized (100% ONLINE)");
            System.out.println("  Engine: Google Cloud Speech-to-Text API");
            System.out.println("  Accuracy: Professional Grade (95%+)");
        } catch (Exception e) {
            System.out.println("⚠ STT engine initialization failed: " + e.getMessage());
            e.printStackTrace();
            googleCloudSTT = null;
        }
    }
    
    /**
     * Process a command (text or voice)
     */
    public String processCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return "No command received";
        }
        
        System.out.println("Processing command: " + command);
        
        // Process command
        String response = commandProcessor.processCommand(command);
        
        // Speak response if TTS is enabled
        if (ttsEnabled && ttsEngine != null) {
            ttsEngine.speakAsync(response);
        }
        
        return response;
    }
    
    /**
     * Listen for voice command with Google Cloud STT
     */
    public String listenForCommand() {
        if (googleCloudSTT == null) {
            return null;
        }
        
        final StringBuilder finalResult = new StringBuilder();
        
        // Use Google Cloud STT with live transcription
        googleCloudSTT.listenWithLiveTranscription(new GoogleCloudSTTEngine.LiveTranscriptionCallback() {
            @Override
            public void onTranscriptionUpdate(String text) {
                // Update GUI with live partial results
                if (gui != null) {
                    javafx.application.Platform.runLater(() -> {
                        gui.updateStatus("🔊 " + text, "#FF9800");
                    });
                }
            }
            
            @Override
            public void onTranscriptionComplete(String text) {
                finalResult.append(text);
                System.out.println("✅ Final recognized: " + text);
            }
            
            @Override
            public void onError(String error) {
                System.err.println("❌ Recognition error: " + error);
            }
            
            @Override
            public void onSoundDetected(boolean hasSound) {
                // Visual feedback in GUI
                if (gui != null && hasSound) {
                    javafx.application.Platform.runLater(() -> {
                        gui.updateStatus("🔊 Listening...", "#4CAF50");
                    });
                }
            }
        });
        
        String result = finalResult.toString().trim();
        
        if (result.isEmpty()) {
            System.err.println("⚠ No speech recognized");
            return null;
        }
        
        return result;
    }
    
    /**
     * Get all reminders as formatted string
     */
    public String getReminders() {
        return reminderManager.getRemindersAsString();
    }
    
    /**
     * Start reminder monitoring (check for due reminders)
     */
    private void startReminderMonitoring() {
        Thread reminderThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    // Check every minute
                    Thread.sleep(60000);
                    
                    List<Map<String, String>> dueReminders = reminderManager.checkDueReminders();
                    
                    for (Map<String, String> reminder : dueReminders) {
                        String title = reminder.get("title");
                        String message = "Reminder: " + title;
                        
                        System.out.println("⏰ " + message);
                        
                        if (gui != null) {
                            gui.addMessage("Reminder", message, "#FF9800");
                        }
                        
                        if (ttsEnabled && ttsEngine != null) {
                            ttsEngine.speakAsync(message);
                        }
                        
                        // Mark as completed
                        int id = Integer.parseInt(reminder.get("id"));
                        reminderManager.completeReminder(id);
                    }
                    
                    // Refresh GUI if there were due reminders
                    // TODO: Implement refreshReminders() in AssistantGUI if needed
                    // if (!dueReminders.isEmpty() && gui != null) {
                    //     gui.refreshReminders();
                    // }
                    
                } catch (InterruptedException e) {
                    System.out.println("Reminder monitoring stopped");
                    break;
                }
            }
        });
        
        reminderThread.setDaemon(true);
        reminderThread.start();
        System.out.println("✓ Reminder monitoring started");
    }
    
    /**
     * Enable or disable TTS
     */
    public void setTTSEnabled(boolean enabled) {
        this.ttsEnabled = enabled && ttsEngine != null && ttsEngine.isInitialized();
        System.out.println("TTS " + (this.ttsEnabled ? "enabled" : "disabled"));
    }
    
    /**
     * Get current mode
     */
    public String getCurrentMode() {
        return networkManager.getCurrentMode();
    }
    
    /**
     * Cleanup resources before exit
     */
    @Override
    public void stop() {
        System.out.println("Shutting down Voice Assistant...");
        
        if (dbHandler != null) {
            dbHandler.close();
        }
        
        System.out.println("Voice Assistant stopped");
    }
}
