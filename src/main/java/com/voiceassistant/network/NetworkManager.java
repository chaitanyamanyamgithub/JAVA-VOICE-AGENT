package com.voiceassistant.network;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * NetworkManager handles network connectivity detection
 * and manages online/offline mode switching
 */
public class NetworkManager {
    private static final String TEST_HOST = "www.google.com";
    private static final int TEST_PORT = 80;
    private static final int TIMEOUT = 3000; // 3 seconds
    
    private boolean isOnline = false;
    private boolean autoSwitchMode = true;
    
    public NetworkManager() {
        checkConnectivity();
    }
    
    /**
     * Check if internet connection is available
     */
    public boolean checkConnectivity() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(TEST_HOST, TEST_PORT), TIMEOUT);
            isOnline = true;
            System.out.println("Network status: ONLINE");
            return true;
        } catch (IOException e) {
            isOnline = false;
            System.out.println("Network status: OFFLINE");
            return false;
        }
    }
    
    /**
     * Get current network status
     */
    public boolean isOnline() {
        return isOnline;
    }
    
    /**
     * Get current mode as string
     */
    public String getCurrentMode() {
        return isOnline ? "ONLINE" : "OFFLINE";
    }
    
    /**
     * Enable or disable auto mode switching
     */
    public void setAutoSwitchMode(boolean enabled) {
        this.autoSwitchMode = enabled;
        System.out.println("Auto mode switching: " + (enabled ? "ENABLED" : "DISABLED"));
    }
    
    /**
     * Check if auto switch is enabled
     */
    public boolean isAutoSwitchEnabled() {
        return autoSwitchMode;
    }
    
    /**
     * Force online mode (if connection available)
     */
    public boolean forceOnlineMode() {
        if (checkConnectivity()) {
            isOnline = true;
            System.out.println("Forced to ONLINE mode");
            return true;
        } else {
            System.out.println("Cannot switch to ONLINE mode: No internet connection");
            return false;
        }
    }
    
    /**
     * Force offline mode
     */
    public void forceOfflineMode() {
        isOnline = false;
        System.out.println("Forced to OFFLINE mode");
    }
    
    /**
     * Start periodic connectivity monitoring
     */
    public void startMonitoring(int intervalSeconds) {
        Thread monitorThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(intervalSeconds * 1000L);
                    boolean previousStatus = isOnline;
                    checkConnectivity();
                    
                    // Notify if status changed
                    if (previousStatus != isOnline && autoSwitchMode) {
                        System.out.println("Network status changed: " + getCurrentMode());
                    }
                } catch (InterruptedException e) {
                    System.out.println("Network monitoring stopped");
                    break;
                }
            }
        });
        
        monitorThread.setDaemon(true);
        monitorThread.start();
        System.out.println("Network monitoring started (checking every " + intervalSeconds + " seconds)");
    }
}
