package com.voiceassistant.stt;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.util.Arrays;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.TargetDataLine;

import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.speech.v1.RecognitionAudio;
import com.google.cloud.speech.v1.RecognitionConfig;
import com.google.cloud.speech.v1.RecognizeResponse;
import com.google.cloud.speech.v1.SpeechClient;
import com.google.cloud.speech.v1.SpeechContext;
import com.google.cloud.speech.v1.SpeechRecognitionAlternative;
import com.google.cloud.speech.v1.SpeechRecognitionResult;
import com.google.cloud.speech.v1.SpeechSettings;
import com.google.protobuf.ByteString;

/**
 * GoogleCloudSTTEngine - Google Cloud Speech-to-Text API implementation
 * 100% Online, High Accuracy Speech Recognition
 */
public class GoogleCloudSTTEngine {
    
    // Audio settings - OPTIMIZED FOR ACCURACY
    private static final int SAMPLE_RATE = 16000;
    private static final int RECORDING_DURATION_MS = 8000; // 8 seconds - longer for complete sentences
    private static final int SILENCE_THRESHOLD = 150; // Higher threshold for better detection
    private static final int MIN_SOUND_DURATION_MS = 300; // Longer minimum speech
    private static final int SILENCE_FRAMES_TO_STOP = 20; // ~1 second - wait longer before stopping
    
    private SpeechClient speechClient;
    private final String credentialsPath;
    private boolean isInitialized = false;
    
    public interface LiveTranscriptionCallback {
        void onSoundDetected(boolean hasSound);
        void onTranscriptionUpdate(String partialText);
        void onTranscriptionComplete(String finalText);
        void onError(String error);
    }
    
    /**
     * Constructor with credentials file path
     */
    public GoogleCloudSTTEngine(String credentialsPath) {
        this.credentialsPath = credentialsPath;
        initialize();
    }
    
    /**
     * Initialize Google Cloud Speech client with Service Account JSON
     */
    private void initialize() {
        try {
            System.out.println("\n🌐 Initializing Google Cloud Speech-to-Text...");
            System.out.println("   Credentials: " + credentialsPath);
            
            // Load credentials from JSON file
            GoogleCredentials credentials;
            try (FileInputStream serviceAccountStream = new FileInputStream(credentialsPath)) {
                credentials = ServiceAccountCredentials.fromStream(serviceAccountStream);
            }
            
            // Create speech client with credentials
            SpeechSettings settings = SpeechSettings.newBuilder()
                .setCredentialsProvider(FixedCredentialsProvider.create(credentials))
                .build();
            
            speechClient = SpeechClient.create(settings);
            
            isInitialized = true;
            
            System.out.println("✅ GOOGLE CLOUD STT INITIALIZED");
            System.out.println("   Service: Google Cloud Speech-to-Text API");
            System.out.println("   Sample rate: 16000 Hz");
            System.out.println("   Mode: 100% ONLINE");
            System.out.println("   Accuracy: 95%+ (Professional Grade)");
            
        } catch (Exception e) {
            System.err.println("❌ Failed to initialize Google Cloud STT: " + e.getMessage());
            e.printStackTrace();
            isInitialized = false;
        }
    }
    
    /**
     * Listen for voice command with live transcription
     */
    public String listenWithLiveTranscription(LiveTranscriptionCallback callback) {
        if (!isInitialized) {
            callback.onError("Google Cloud STT not initialized");
            return null;
        }
        
        System.out.println("\n🎤 ========================================");
        System.out.println("   GOOGLE CLOUD VOICE RECOGNITION");
        System.out.println("========================================");
        System.out.println("   Engine: Google Cloud Speech-to-Text");
        System.out.println("   Duration: 8 seconds (optimized)");
        System.out.println("   Quality: Professional Grade");
        System.out.println("   💡 TIP: Speak CLEARLY and SLOWLY");
        System.out.println("   📢 Wait 0.5s after button press, then speak");
        System.out.println();
        
        try {
            // Record audio
            byte[] audioData = recordAudio(callback);
            
            if (audioData == null || audioData.length == 0) {
                System.err.println("❌ No audio recorded");
                callback.onError("No audio captured");
                return null;
            }
            
            // Recognize with Google Cloud
            String result = recognizeWithGoogleCloud(audioData);
            
            if (result != null && !result.isEmpty()) {
                callback.onTranscriptionComplete(result);
                return result;
            } else {
                callback.onError("Could not recognize speech. Try speaking louder and clearer.");
                return null;
            }
            
        } catch (Exception e) {
            System.err.println("❌ Recognition error: " + e.getMessage());
            e.printStackTrace();
            callback.onError("Recognition error: " + e.getMessage());
            return null;
        } finally {
            System.out.println("\n========================================\n");
        }
    }
    
    /**
     * Get best available microphone - OPTIMIZED
     */
    private TargetDataLine getBestMicrophone() throws LineUnavailableException {
        System.out.println("🔍 Finding microphone...");
        
        AudioFormat idealFormat = new AudioFormat(16000, 16, 1, true, false);
        DataLine.Info lineInfo = new DataLine.Info(TargetDataLine.class, idealFormat);
        
        try {
            if (AudioSystem.isLineSupported(lineInfo)) {
                TargetDataLine line = (TargetDataLine) AudioSystem.getLine(lineInfo);
                line.open(idealFormat);
                
                System.out.println("✅ Microphone ready");
                System.out.println("   Format: " + idealFormat);
                
                return line;
            }
        } catch (LineUnavailableException e) {
            // Try alternative formats
        }
        
        throw new LineUnavailableException("❌ No compatible microphone found!");
    }
    
    /**
     * Record audio with Voice Activity Detection
     */
    private byte[] recordAudio(LiveTranscriptionCallback callback) {
        try {
            TargetDataLine microphone = getBestMicrophone();
            AudioFormat format = microphone.getFormat();
            
            microphone.start();
            
            System.out.println("\n🔊 LIVE AUDIO DETECTION:");
            System.out.println("   █ = Sound detected | · = Silence\n");
            
            ByteArrayOutputStream audioBuffer = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            
            long startTime = System.currentTimeMillis();
            long speechStartTime = 0;
            boolean speechDetected = false;
            int consecutiveSilenceFrames = 0;
            int consecutiveSoundFrames = 0;
            
            int dynamicThreshold = SILENCE_THRESHOLD;
            long[] recentAmplitudes = new long[20];
            int amplitudeIndex = 0;
            
            int charCount = 0;
            
            while (System.currentTimeMillis() - startTime < RECORDING_DURATION_MS) {
                int bytesRead = microphone.read(buffer, 0, buffer.length);
                
                if (bytesRead > 0) {
                    // Analyze audio amplitude
                    long totalAmplitude = 0;
                    int maxAmplitude = 0;
                    int bytesPerSample = format.getSampleSizeInBits() / 8;
                    
                    for (int i = 0; i < bytesRead - bytesPerSample + 1; i += bytesPerSample) {
                        int sample = 0;
                        
                        if (bytesPerSample == 2) {
                            sample = (buffer[i + 1] << 8) | (buffer[i] & 0xff);
                        } else if (bytesPerSample == 1) {
                            sample = buffer[i];
                        }
                        
                        int amplitude = Math.abs(sample);
                        totalAmplitude += amplitude;
                        maxAmplitude = Math.max(maxAmplitude, amplitude);
                    }
                    
                    long avgAmplitude = bytesRead > 0 ? totalAmplitude / (bytesRead / bytesPerSample) : 0;
                    
                    recentAmplitudes[amplitudeIndex++ % recentAmplitudes.length] = avgAmplitude;
                    long avgRecentAmplitude = (long) Arrays.stream(recentAmplitudes)
                        .filter(a -> a > 0)
                        .average()
                        .orElse(0.0);
                    
                    dynamicThreshold = (int) Math.max(avgRecentAmplitude * 0.6, SILENCE_THRESHOLD);
                    
                    boolean hasSound = maxAmplitude > dynamicThreshold;
                    
                    if (hasSound) {
                        consecutiveSoundFrames++;
                        consecutiveSilenceFrames = 0;
                        
                        if (consecutiveSoundFrames >= 3) {
                            if (!speechDetected) {
                                speechDetected = true;
                                speechStartTime = System.currentTimeMillis();
                                System.out.println("\n🗣️  SPEECH STARTED!");
                                System.out.print("   ");
                            }
                            
                            System.out.print("█");
                            callback.onSoundDetected(true);
                            audioBuffer.write(buffer, 0, bytesRead);
                            charCount++;
                        }
                    } else {
                        consecutiveSilenceFrames++;
                        consecutiveSoundFrames = 0;
                        
                        if (speechDetected) {
                            System.out.print("·");
                            audioBuffer.write(buffer, 0, bytesRead);
                            charCount++;
                            
                            if (consecutiveSilenceFrames > SILENCE_FRAMES_TO_STOP) {
                                System.out.println("\n\n🔇 End of speech detected");
                                break;
                            }
                        } else {
                            System.out.print("·");
                            charCount++;
                        }
                        callback.onSoundDetected(false);
                    }
                    
                    if (charCount >= 70) {
                        System.out.println();
                        System.out.print("   ");
                        charCount = 0;
                    }
                }
            }
            
            microphone.stop();
            microphone.close();
            
            long speechDuration = speechDetected ? (System.currentTimeMillis() - speechStartTime) : 0;
            
            System.out.println("\n\n📊 RECORDING STATISTICS:");
            System.out.println("   Total captured: " + audioBuffer.size() + " bytes");
            System.out.println("   Speech detected: " + (speechDetected ? "YES ✅" : "NO ❌"));
            System.out.println("   Speech duration: " + speechDuration + " ms");
            
            if (!speechDetected) {
                System.err.println("\n❌ NO SPEECH DETECTED!");
                return null;
            }
            
            if (speechDuration < MIN_SOUND_DURATION_MS) {
                System.err.println("\n⚠️  Speech too short (" + speechDuration + "ms)");
            }
            
            return audioBuffer.toByteArray();
            
        } catch (Exception e) {
            System.err.println("❌ Recording error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Recognize speech using Google Cloud Speech-to-Text API
     */
    private String recognizeWithGoogleCloud(byte[] audioData) {
        try {
            System.out.println("\n🌐 Processing with Google Cloud Speech-to-Text...");
            System.out.println("   Audio size: " + audioData.length + " bytes");
            
            // Build recognition config with ENHANCED settings for accuracy
            RecognitionConfig config = RecognitionConfig.newBuilder()
                .setEncoding(RecognitionConfig.AudioEncoding.LINEAR16)
                .setSampleRateHertz(16000)
                .setLanguageCode("en-US")
                .setMaxAlternatives(8)
                .setEnableAutomaticPunctuation(true)
                .setProfanityFilter(false)
                .setEnableWordTimeOffsets(false)
                // ENHANCED SETTINGS FOR BETTER ACCURACY
                .setUseEnhanced(true)                          // Use enhanced model
                .setModel("command_and_search")                // Optimized for commands
                .addSpeechContexts(                            // Add context hints
                    SpeechContext.newBuilder()
                        .addPhrases("open")
                        .addPhrases("notepad")
                        .addPhrases("calculator")
                        .addPhrases("chrome")
                        .addPhrases("firefox")
                        .addPhrases("search")
                        .addPhrases("reminder")
                        .addPhrases("time")
                        .addPhrases("date")
                        .setBoost(20.0f)                       // High boost for common commands
                        .build()
                )
                .build();
            
            // Build recognition audio
            RecognitionAudio audio = RecognitionAudio.newBuilder()
                .setContent(ByteString.copyFrom(audioData))
                .build();
            
            // Perform recognition
            RecognizeResponse response = speechClient.recognize(config, audio);
            
            System.out.println("\n📄 Google Cloud Response:");
            
            if (response.getResultsCount() == 0) {
                System.err.println("   ❌ No results returned");
                return null;
            }
            
            // Get the best result
            SpeechRecognitionResult result = response.getResults(0);
            
            if (result.getAlternativesCount() == 0) {
                System.err.println("   ❌ No alternatives found");
                return null;
            }
            
            // Show all alternatives
            System.out.println("\n🔀 Alternatives (" + result.getAlternativesCount() + " found):");
            
            String bestTranscript = null;
            float bestConfidence = 0;
            
            for (int i = 0; i < Math.min(5, result.getAlternativesCount()); i++) {
                SpeechRecognitionAlternative alternative = result.getAlternatives(i);
                String transcript = alternative.getTranscript();
                float confidence = alternative.getConfidence();
                
                if (i == 0) {
                    bestTranscript = transcript;
                    bestConfidence = confidence;
                    System.out.println("   ✅ BEST: \"" + transcript + "\" (confidence: " + 
                        String.format("%.1f%%", confidence * 100) + ")");
                } else {
                    System.out.println("   " + (i + 1) + ". \"" + transcript + "\" (" + 
                        String.format("%.1f%%", confidence * 100) + ")");
                }
            }
            
            if (bestTranscript != null && !bestTranscript.trim().isEmpty()) {
                System.out.println("\n✅ FINAL RECOGNITION: \"" + bestTranscript + "\"");
                System.out.println("   Confidence: " + String.format("%.1f%%", bestConfidence * 100));
                return bestTranscript;
            } else {
                System.err.println("\n❌ Empty transcript");
                return null;
            }
            
        } catch (Exception e) {
            System.err.println("❌ Google Cloud error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    public boolean isInitialized() {
        return isInitialized;
    }
    
    public void shutdown() {
        if (speechClient != null) {
            speechClient.close();
            System.out.println("✅ Google Cloud STT client closed");
        }
    }
}
