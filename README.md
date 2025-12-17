# 🎤 Hybrid Voice Controlled Assistant

> A cross-platform, privacy-focused, hybrid (online + offline) Java-based voice assistant that empowers users with hands-free control over their computers.

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21.0.1-blue.svg)](https://openjfx.io/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [System Architecture](#system-architecture)
- [Technology Stack](#technology-stack)
- [Installation](#installation)
- [Usage](#usage)
- [Command Examples](#command-examples)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)
- [License](#license)

---

## 🎯 Overview

The **Hybrid Voice Controlled Assistant** is an open-source, customizable voice assistant built in Java that works both online and offline. Unlike commercial assistants (Alexa, Siri, Google Assistant), this project prioritizes:

- **Privacy**: All offline processing happens locally
- **Transparency**: Open-source and fully auditable
- **Customizability**: Easily extensible for specific domains
- **Accessibility**: Helps visually impaired and elderly users
- **Cross-platform**: Runs on Windows, Linux, and macOS

### 🌍 Sustainable Development Goals (SDGs)

This project aligns with:
- **SDG 3**: Good Health and Well-Being (accessibility for impaired users)
- **SDG 4**: Quality Education (educational assistant features)
- **SDG 9**: Industry, Innovation, and Infrastructure (AI innovation)

---

## ✨ Features

### 🔹 Hybrid Mode
- **Offline Mode** (Default): Works without internet using VOSK and MaryTTS
- **Online Mode**: Enhanced features with Google Cloud APIs
- **Auto-switching**: Seamlessly switches based on connectivity

### 🔹 Dual Input
- **Voice Input**: Hands-free operation using microphone
- **Text Input**: Type commands in the GUI

### 🔹 Core Capabilities
- ⏰ **Reminders**: Set, view, and manage reminders with SQLite storage
- 🕐 **Time & Date**: Get current time and date
- 🚀 **App Launcher**: Open system applications (Notepad, Calculator, Browser, etc.)
- 🔍 **Web Search**: Search Google directly from voice/text
- 😄 **Entertainment**: Tell jokes, fun facts
- 📊 **Smart Dashboard**: JavaFX GUI with conversation history and reminder panel

### 🔹 Privacy & Security
- No cloud storage of personal data
- Local SQLite database
- Offline-first architecture

---

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      User Interface (JavaFX)                 │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │ Conversation │  │  Input Field │  │   Reminders   │     │
│  │     Area     │  │ Voice Button │  │     Panel     │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                   Voice Assistant Core                       │
│  ┌─────────────────┐       ┌──────────────────┐            │
│  │ STT Engine      │       │  TTS Engine      │            │
│  │ (VOSK/Google)   │       │ (MaryTTS/Google) │            │
│  └─────────────────┘       └──────────────────┘            │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                  Command Processor                           │
│  Interprets commands and routes to appropriate modules      │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌──────────────┬──────────────┬──────────────┬───────────────┐
│   Action     │   Reminder   │   Network    │   Database    │
│  Executor    │   Manager    │   Manager    │   Handler     │
│              │              │              │               │
│ • Open Apps  │ • Add        │ • Check      │ • SQLite      │
│ • Search Web │ • View       │   Online/    │ • Reminders   │
│ • Execute    │ • Delete     │   Offline    │ • Settings    │
│   Commands   │ • Notify     │ • Auto       │ • History     │
│              │              │   Switch     │               │
└──────────────┴──────────────┴──────────────┴───────────────┘
```

---

## 🧰 Technology Stack

| Component | Technology | Purpose |
|-----------|-----------|---------|
| **Language** | Java 17+ | Core implementation |
| **GUI** | JavaFX 21 | Graphical interface |
| **STT (Offline)** | VOSK API | Offline speech recognition |
| **STT (Online)** | Google Cloud Speech API | Enhanced online recognition |
| **TTS (Offline)** | MaryTTS | Offline text-to-speech |
| **TTS (Online)** | Google Cloud TTS | Enhanced online speech |
| **Database** | SQLite JDBC | Local data storage |
| **Build Tool** | Maven | Dependency management |
| **Logging** | SLF4J + Logback | Application logging |

---

## 📦 Installation

### Prerequisites

- **Java Development Kit (JDK) 17 or higher**
  - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://openjdk.org/)
  
- **Maven 3.6+**
  - Download from [Apache Maven](https://maven.apache.org/download.cgi)
  
- **Git** (optional)
  - Download from [git-scm.com](https://git-scm.com/)

### Step 1: Clone or Download Project

```powershell
# Using Git
git clone https://github.com/yourusername/voice_assistant.git
cd voice_assistant

# Or download and extract ZIP file
```

### Step 2: Download VOSK Model

For offline speech recognition, download a VOSK model:

1. Visit [VOSK Models](https://alphacephei.com/vosk/models)
2. Download **vosk-model-small-en-us-0.15** (40 MB) or another English model
3. Extract the downloaded file
4. Place it in the project directory:
   ```
   voice_assistant/
   └── models/
       └── vosk-model-small-en-us-0.15/
           ├── am/
           ├── conf/
           ├── graph/
           └── ...
   ```

### Step 3: Install Dependencies

```powershell
mvn clean install
```

This will download all required dependencies including:
- JavaFX
- SQLite JDBC
- MaryTTS
- VOSK
- Google Cloud APIs (optional)

### Step 4: Run the Application

```powershell
mvn javafx:run
```

Or compile and run:

```powershell
mvn clean package
java --module-path "path/to/javafx-sdk/lib" --add-modules javafx.controls,javafx.fxml -jar target/hybrid-voice-assistant-1.0.0.jar
```

---

## 🚀 Usage

### Starting the Assistant

1. **Launch the application** using Maven or the JAR file
2. The GUI will appear with:
   - Conversation area (left)
   - Reminder panel (right)
   - Input field and buttons (bottom)
   - Status bar showing online/offline mode (top)

### Using Text Input

1. Type your command in the input field
2. Press **Enter** or click **Send** button
3. Response appears in conversation area and is spoken aloud

### Using Voice Input

1. Click the **🎤 Voice** button
2. Speak your command clearly
3. Wait for recognition (button turns red while listening)
4. Command is processed automatically

---

## 💬 Command Examples

### Time & Date
```
"What time is it?"
"Tell me the time"
"What's the date today?"
```

### Reminders
```
"Set reminder to study at 6 PM"
"Remind me to call mom at 3:30 PM"
"Show my reminders"
"Delete reminder 1"
```

### Application Control
```
"Open notepad"
"Open calculator"
"Open chrome"
"Open file explorer"
```

### Web Search
```
"Search for climate change"
"Search ChatGPT"
"Search latest news"
```

### Entertainment
```
"Tell me a joke"
"Make me laugh"
```

### System
```
"What can you do?"
"Help"
"Status"
"Exit"
```

---

## 📁 Project Structure

```
voice_assistant/
├── pom.xml                           # Maven configuration
├── README.md                         # This file
├── voice_assistant.db               # SQLite database (created at runtime)
├── models/                          # VOSK models directory
│   └── vosk-model-small-en-us-0.15/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/voiceassistant/
│   │   │       ├── VoiceAssistant.java         # Main application
│   │   │       ├── command/
│   │   │       │   ├── CommandProcessor.java   # Command interpreter
│   │   │       │   └── ActionExecutor.java     # System actions
│   │   │       ├── database/
│   │   │       │   └── DatabaseHandler.java    # SQLite operations
│   │   │       ├── gui/
│   │   │       │   └── AssistantGUI.java       # JavaFX interface
│   │   │       ├── network/
│   │   │       │   └── NetworkManager.java     # Connectivity manager
│   │   │       ├── reminder/
│   │   │       │   └── ReminderManager.java    # Reminder operations
│   │   │       ├── stt/
│   │   │       │   └── STTEngine.java          # Speech-to-Text
│   │   │       └── tts/
│   │   │           └── TTSEngine.java          # Text-to-Speech
│   │   └── resources/
│   │       ├── application.properties          # Configuration
│   │       └── logback.xml                     # Logging config
│   └── test/
│       └── java/                               # Unit tests (future)
└── target/                                     # Compiled files
```

---

## ⚙️ Configuration

### application.properties

Located at `src/main/resources/application.properties`:

```properties
# VOSK Model Path
vosk.model.path=models/vosk-model-small-en-us-0.15

# TTS Settings
tts.enabled=true
tts.voice=cmu-slt-hsmm

# Network Settings
network.check.interval=30
network.auto.switch=true

# For Google Cloud (Optional)
# google.cloud.credentials.path=credentials/google-credentials.json
# google.cloud.project.id=your-project-id
```

### Customization

You can customize:
- **Jokes**: Edit `CommandProcessor.java` JOKES array
- **Voice**: Change MaryTTS voice in `TTSEngine.java`
- **Commands**: Add new command patterns in `CommandProcessor.java`
- **Applications**: Extend `ActionExecutor.java` for more apps

---

## 🐛 Troubleshooting

### Issue: "STT Engine not initialized"

**Solution**: Download VOSK model and place in `models/` directory

```powershell
# Download from: https://alphacephei.com/vosk/models
# Extract to: models/vosk-model-small-en-us-0.15/
```

### Issue: "TTS Engine disabled"

**Solution**: MaryTTS dependencies might be missing. Try:

```powershell
mvn clean install -U
```

### Issue: "Module not found" errors

**Solution**: Ensure JavaFX is properly configured:

```powershell
# Set JAVAFX_HOME environment variable
# Or use maven plugin: mvn javafx:run
```

### Issue: Microphone not detected

**Solution**: 
1. Check microphone permissions in OS settings
2. Ensure microphone is set as default recording device
3. Test microphone in other applications

### Issue: Application won't start

**Solution**:
```powershell
# Clean rebuild
mvn clean install

# Check Java version
java -version  # Should be 17+

# Run with verbose logging
mvn javafx:run -X
```

---

## 🎨 Extending the Assistant

### Adding New Commands

Edit `CommandProcessor.java`:

```java
else if (command.contains("your keyword")) {
    response = handleYourCommand(command);
}

private String handleYourCommand(String command) {
    // Your logic here
    return "Response to user";
}
```

### Adding New Applications

Edit `ActionExecutor.java`:

```java
case "your app":
    command = "your-app-command";
    break;
```

### Adding Online Features

Implement in `CommandProcessor.java` with network check:

```java
if (networkManager.isOnline()) {
    // Call external API
    response = callExternalAPI(query);
} else {
    response = "This feature requires internet connection";
}
```

---

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch: `git checkout -b feature-name`
3. Commit changes: `git commit -m 'Add feature'`
4. Push to branch: `git push origin feature-name`
5. Submit a pull request

### Development Guidelines

- Follow Java naming conventions
- Add comments for complex logic
- Test on multiple platforms (Windows/Linux/macOS)
- Update README for new features

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👥 Authors

- **Your Name** - Initial work

---

## 🙏 Acknowledgments

- [VOSK](https://alphacephei.com/vosk/) - Offline speech recognition
- [MaryTTS](http://mary.dfki.de/) - Text-to-speech synthesis
- [JavaFX](https://openjfx.io/) - GUI framework
- [SQLite](https://www.sqlite.org/) - Embedded database

---

## 🔮 Future Enhancements

- [ ] Multi-language support
- [ ] Custom wake word detection
- [ ] Plugin system for extensions
- [ ] Mobile app integration
- [ ] Natural language understanding improvements
- [ ] Weather API integration
- [ ] Calendar integration
- [ ] Email reading/sending
- [ ] Smart home device control
- [ ] Music player control

---

## 📞 Support

For issues, questions, or suggestions:
- Open an issue on GitHub
- Email: your.email@example.com

---

## ⭐ Star this Project

If you find this project useful, please give it a star! It helps others discover it.

---

**Made with ❤️ for accessibility and privacy**
