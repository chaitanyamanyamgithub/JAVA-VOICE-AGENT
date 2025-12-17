package com.voiceassistant.command;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

/**
 * ActionExecutor performs system-level actions
 * Opens applications, files, and web searches
 */
public class ActionExecutor {
    
    /**
     * Open an application by name
     */
    public String openApplication(String appName) {
        appName = appName.toLowerCase().trim();
        
        // Extract just the first word if multiple words are provided
        String[] words = appName.split("\\s+");
        String actualAppName = words[0];
        
        String command = "";
        String osName = System.getProperty("os.name").toLowerCase();
        
        try {
            // Windows commands
            if (osName.contains("win")) {
                command = switch (actualAppName) {
                    case "notepad" -> "notepad.exe";
                    case "calculator", "calc" -> "calc.exe";
                    case "paint" -> "mspaint.exe";
                    case "chrome", "browser" -> "cmd /c start chrome";
                    case "edge" -> "cmd /c start msedge";
                    case "firefox" -> "cmd /c start firefox";
                    case "explorer", "file" -> "explorer.exe";
                    case "task", "taskmgr" -> "taskmgr.exe";
                    case "control" -> "control.exe";
                    case "word" -> "cmd /c start winword";
                    case "excel" -> "cmd /c start excel";
                    case "powerpoint" -> "cmd /c start powerpnt";
                    default -> 
                        // Only use the first word to avoid command injection
                        "cmd /c start " + actualAppName;
                };
            }
            // Linux commands
            else if (osName.contains("nix") || osName.contains("nux")) {
                switch (appName) {
                    case "calculator":
                        command = "gnome-calculator";
                        break;
                    case "notepad":
                    case "text editor":
                        command = "gedit";
                        break;
                    case "browser":
                    case "chrome":
                        command = "google-chrome";
                        break;
                    case "firefox":
                        command = "firefox";
                        break;
                    default:
                        command = appName;
                }
            }
            // macOS commands
            else if (osName.contains("mac")) {
                switch (appName) {
                    case "calculator":
                        command = "open -a Calculator";
                        break;
                    case "notepad":
                    case "text editor":
                        command = "open -a TextEdit";
                        break;
                    case "browser":
                    case "safari":
                        command = "open -a Safari";
                        break;
                    case "chrome":
                        command = "open -a 'Google Chrome'";
                        break;
                    default:
                        command = "open -a " + appName;
                }
            }
            
            // Execute command
            ProcessBuilder processBuilder = new ProcessBuilder();
            
            if (osName.contains("win")) {
                processBuilder.command("cmd.exe", "/c", command);
            } else {
                processBuilder.command("sh", "-c", command);
            }
            
            processBuilder.start();
            return "Opening " + actualAppName;
            
        } catch (IOException e) {
            return "Failed to open " + actualAppName + ": " + e.getMessage();
        }
    }
    
    /**
     * Search the web using default browser
     */
    public String searchWeb(String query) {
        try {
            String url = "https://www.google.com/search?q=" + query.replace(" ", "+");
            
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.BROWSE)) {
                    desktop.browse(URI.create(url));
                    return "Searching for: " + query;
                }
            }
            
            // Fallback: use system command
            String osName = System.getProperty("os.name").toLowerCase();
            ProcessBuilder processBuilder = new ProcessBuilder();
            
            if (osName.contains("win")) {
                processBuilder.command("cmd.exe", "/c", "start", url);
            } else if (osName.contains("mac")) {
                processBuilder.command("open", url);
            } else {
                processBuilder.command("xdg-open", url);
            }
            
            processBuilder.start();
            return "Searching for: " + query;
            
        } catch (IOException e) {
            return "Failed to search: " + e.getMessage();
        }
    }
    
    /**
     * Open a specific website
     */
    public String openWebsite(String url) {
        try {
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
            }
            
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.BROWSE)) {
                    desktop.browse(URI.create(url));
                    return "Opening " + url;
                }
            }
            
            return "Failed to open website";
            
        } catch (IOException e) {
            return "Failed to open website: " + e.getMessage();
        }
    }
    
    /**
     * Open a file or folder
     */
    public String openFile(String path) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                java.io.File file = new java.io.File(path);
                
                if (file.exists()) {
                    desktop.open(file);
                    return "Opening " + path;
                } else {
                    return "File not found: " + path;
                }
            }
            
            return "Desktop operations not supported";
            
        } catch (IOException e) {
            return "Failed to open file: " + e.getMessage();
        }
    }
    
    /**
     * Execute a system command
     */
    public String executeCommand(String command) {
        try {
            String osName = System.getProperty("os.name").toLowerCase();
            ProcessBuilder processBuilder = new ProcessBuilder();
            
            if (osName.contains("win")) {
                processBuilder.command("cmd.exe", "/c", command);
            } else {
                processBuilder.command("sh", "-c", command);
            }
            
            Process process = processBuilder.start();
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                return "Command executed successfully";
            } else {
                return "Command failed with exit code: " + exitCode;
            }
            
        } catch (IOException | InterruptedException e) {
            return "Failed to execute command: " + e.getMessage();
        }
    }
}
