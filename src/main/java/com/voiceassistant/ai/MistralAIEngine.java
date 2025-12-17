package com.voiceassistant.ai;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Mistral AI engine for intelligent conversation and task handling
 */
public class MistralAIEngine {
    private static final Logger logger = LoggerFactory.getLogger(MistralAIEngine.class);
    
    private static final String MISTRAL_API_URL = "https://api.mistral.ai/v1/chat/completions";
    private static final String MODEL = "mistral-small-latest";
    private static final int MAX_TOKENS = 500;
    private static final int TIMEOUT_SECONDS = 30;
    
    private final String apiKey;
    private final OkHttpClient httpClient;
    private final Gson gson;
    private final List<ConversationMessage> conversationHistory;
    
    public MistralAIEngine(String apiKey) {
        this.apiKey = apiKey;
        this.gson = new Gson();
        this.conversationHistory = new ArrayList<>();
        
        // Initialize HTTP client with timeout settings
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build();
        
        // Initialize with system prompt
        initializeSystemPrompt();
        
        logger.info("Mistral AI Engine initialized successfully");
    }
    
    private void initializeSystemPrompt() {
        String systemPrompt = "You are an intelligent voice assistant. You help users with various tasks including:\n" +
                "- Answering questions on any topic\n" +
                "- Providing explanations and tutorials\n" +
                "- Creative writing and brainstorming\n" +
                "- Problem solving and calculations\n" +
                "- General conversation and advice\n" +
                "- Research and information lookup\n\n" +
                "Keep responses concise but helpful. Be friendly and professional. " +
                "If asked about system commands (time, date, opening apps), politely mention that " +
                "the system will handle those automatically.";
        
        conversationHistory.add(new ConversationMessage("system", systemPrompt));
    }
    
    /**
     * Process user input with AI intelligence
     */
    public String processQuery(String userInput) {
        try {
            // Add user message to conversation history
            conversationHistory.add(new ConversationMessage("user", userInput));
            
            // Limit conversation history to last 10 exchanges to manage token usage
            if (conversationHistory.size() > 21) { // 1 system + 20 messages
                List<ConversationMessage> trimmed = new ArrayList<>();
                trimmed.add(conversationHistory.get(0)); // Keep system message
                trimmed.addAll(conversationHistory.subList(conversationHistory.size() - 20, conversationHistory.size()));
                conversationHistory.clear();
                conversationHistory.addAll(trimmed);
            }
            
            // Create request payload
            JsonObject requestBody = createRequestBody();
            
            // Make API call
            String response = makeApiCall(requestBody);
            
            // Parse response
            String aiResponse = parseResponse(response);
            
            // Add AI response to conversation history
            conversationHistory.add(new ConversationMessage("assistant", aiResponse));
            
            logger.info("AI query processed successfully");
            return aiResponse;
            
        } catch (Exception e) {
            logger.error("Error processing AI query: {}", e.getMessage());
            return "I'm sorry, I'm having trouble processing your request right now. Please try again.";
        }
    }
    
    private JsonObject createRequestBody() {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", MODEL);
        requestBody.addProperty("max_tokens", MAX_TOKENS);
        requestBody.addProperty("temperature", 0.7);
        
        JsonArray messages = new JsonArray();
        for (ConversationMessage msg : conversationHistory) {
            JsonObject message = new JsonObject();
            message.addProperty("role", msg.getRole());
            message.addProperty("content", msg.getContent());
            messages.add(message);
        }
        requestBody.add("messages", messages);
        
        return requestBody;
    }
    
    private String makeApiCall(JsonObject requestBody) throws IOException {
        RequestBody body = RequestBody.create(
                gson.toJson(requestBody),
                MediaType.get("application/json; charset=utf-8")
        );
        
        Request request = new Request.Builder()
                .url(MISTRAL_API_URL)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(body)
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                logger.error("API call failed with code: {}", response.code());
                throw new IOException("Unexpected response code: " + response);
            }
            
            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new IOException("Empty response body");
            }
            
            return responseBody.string();
        }
    }
    
    private String parseResponse(String jsonResponse) {
        try {
            JsonObject responseObj = gson.fromJson(jsonResponse, JsonObject.class);
            
            if (responseObj.has("choices") && responseObj.getAsJsonArray("choices").size() > 0) {
                JsonObject firstChoice = responseObj.getAsJsonArray("choices").get(0).getAsJsonObject();
                JsonObject message = firstChoice.getAsJsonObject("message");
                return message.get("content").getAsString().trim();
            }
            
            logger.error("Unexpected response format: {}", jsonResponse);
            return "I received an unexpected response format. Please try again.";
            
        } catch (Exception e) {
            logger.error("Error parsing AI response: {}", e.getMessage());
            return "I had trouble understanding the response. Please try again.";
        }
    }
    
    /**
     * Check if the query should be handled by AI (complex questions) or local system (simple commands)
     */
    public static boolean shouldUseAI(String input) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }
        
        String lowerInput = input.toLowerCase().trim();
        
        // Simple system commands that should be handled locally
        String[] localCommands = {
                "what time is it", "current time", "tell me the time",
                "what date is it", "current date", "today's date",
                "open", "launch", "start", "run",
                "set reminder", "remind me", "add reminder",
                "tell me a joke", "joke", "make me laugh",
                "search for", "google", "look up"
        };
        
        // Check if it's a simple local command
        for (String command : localCommands) {
            if (lowerInput.contains(command)) {
                return false;
            }
        }
        
        // Everything else goes to AI for intelligent processing
        return true;
    }
    
    /**
     * Clear conversation history (useful for starting fresh conversations)
     */
    public void clearConversationHistory() {
        conversationHistory.clear();
        initializeSystemPrompt();
        logger.info("Conversation history cleared");
    }
    
    /**
     * Get current conversation length
     */
    public int getConversationLength() {
        return conversationHistory.size();
    }
    
    /**
     * Close resources
     */
    public void close() {
        if (httpClient != null) {
            httpClient.dispatcher().executorService().shutdown();
            httpClient.connectionPool().evictAll();
        }
        logger.info("Mistral AI Engine closed");
    }
    
    /**
     * Inner class to represent conversation messages
     */
    private static class ConversationMessage {
        private final String role;
        private final String content;
        
        public ConversationMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }
        
        public String getRole() {
            return role;
        }
        
        public String getContent() {
            return content;
        }
    }
}