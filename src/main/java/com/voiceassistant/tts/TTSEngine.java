package com.voiceassistant.tts;

import java.io.IOException;

/**
 * TTSEngine - Real Text-to-Speech using Windows SAPI
 * Provides actual voice output on Windows
 */
public class TTSEngine {
    private boolean isInitialized = false;
    private boolean isWindows = false;
    
    public TTSEngine() {
        initialize();
    }
    
    /**
     * Initialize TTS engine
     */
    private void initialize() {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            isWindows = os.contains("win");
            
            if (isWindows) {
                // Test Windows SAPI
                testWindowsSAPI();
                isInitialized = true;
                System.out.println("✅ TTS Engine initialized (Windows SAPI)");
            } else {
                System.out.println("⚠️ TTS only supported on Windows (using text output)");
                isInitialized = false;
            }
        } catch (Exception e) {
            System.err.println("❌ TTS initialization failed: " + e.getMessage());
            isInitialized = false;
        }
    }
    
    /**
     * Test Windows SAPI
     */
    private void testWindowsSAPI() throws IOException {
        Runtime.getRuntime().exec("powershell -Command \"Add-Type -AssemblyName System.Speech; " +
            "$synth = New-Object System.Speech.Synthesis.SpeechSynthesizer; " +
            "$synth.SetOutputToNull(); $synth.Dispose()\"");
    }
    
    /**
     * Speak text using Windows SAPI
     */
    public void speak(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        
        System.out.println("[SPEAKING] " + text);
        
        if (!isInitialized || !isWindows) {
            // Fallback: just print
            return;
        }
        
        try {
            // Escape single quotes for PowerShell
            String escapedText = text.replace("'", "''");
            
            // Use Windows SAPI via PowerShell
            String command = "powershell -Command \"" +
                "Add-Type -AssemblyName System.Speech; " +
                "$synth = New-Object System.Speech.Synthesis.SpeechSynthesizer; " +
                "$synth.Rate = 1; " +  // Normal speed
                "$synth.Volume = 100; " +  // Max volume
                "$synth.Speak('" + escapedText + "'); " +
                "$synth.Dispose()\"";
            
            Runtime.getRuntime().exec(command);
            
        } catch (IOException e) {
            System.err.println("❌ TTS error: " + e.getMessage());
        }
    }
    
    /**
     * Speak asynchronously
     */
    public void speakAsync(String text) {
        new Thread(() -> speak(text)).start();
    }
    
    /**
     * Check if initialized
     */
    public boolean isInitialized() {
        return isInitialized;
    }
}
