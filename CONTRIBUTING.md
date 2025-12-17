# Contributing to Hybrid Voice Assistant

Thank you for your interest in contributing to the Hybrid Voice Assistant project! This document provides guidelines and instructions for contributing.

---

## 🤝 Ways to Contribute

1. **Report Bugs** - Found an issue? Let us know!
2. **Suggest Features** - Have an idea? Share it!
3. **Fix Bugs** - Submit a pull request
4. **Add Features** - Implement new functionality
5. **Improve Documentation** - Help others understand the project
6. **Write Tests** - Increase code coverage
7. **Optimize Performance** - Make it faster and lighter

---

## 🐛 Reporting Bugs

### Before Reporting

- Check if the bug has already been reported
- Ensure you're using the latest version
- Verify it's not a configuration issue

### Bug Report Template

```markdown
**Bug Description**
A clear description of what the bug is.

**To Reproduce**
Steps to reproduce the behavior:
1. Go to '...'
2. Click on '...'
3. Type '...'
4. See error

**Expected Behavior**
What you expected to happen.

**Actual Behavior**
What actually happened.

**Screenshots**
If applicable, add screenshots.

**Environment**
- OS: [Windows 10/11, Ubuntu 22.04, macOS 12, etc.]
- Java Version: [e.g., 17.0.1]
- Maven Version: [e.g., 3.8.1]
- VOSK Model: [e.g., vosk-model-small-en-us-0.15]

**Logs**
Attach relevant portions of `voice_assistant.log`

**Additional Context**
Any other relevant information.
```

---

## 💡 Suggesting Features

### Feature Request Template

```markdown
**Feature Description**
A clear description of the feature.

**Problem It Solves**
What problem does this feature address?

**Proposed Solution**
How would you implement this feature?

**Alternatives Considered**
What other solutions did you consider?

**Additional Context**
Mockups, examples, or references.
```

---

## 🔧 Development Setup

### 1. Fork the Repository

Click "Fork" on GitHub to create your own copy.

### 2. Clone Your Fork

```bash
git clone https://github.com/YOUR_USERNAME/voice_assistant.git
cd voice_assistant
```

### 3. Create a Branch

```bash
git checkout -b feature/your-feature-name
# or
git checkout -b fix/bug-description
```

### 4. Set Up Development Environment

```bash
# Install dependencies
mvn clean install

# Download VOSK model (if needed)
# See SETUP.md for instructions

# Run the application
mvn javafx:run
```

---

## 📝 Coding Guidelines

### Code Style

- **Indentation**: 4 spaces (no tabs)
- **Line Length**: Max 120 characters
- **Naming**:
  - Classes: `PascalCase`
  - Methods: `camelCase`
  - Constants: `UPPER_SNAKE_CASE`
  - Variables: `camelCase`

### Java Conventions

```java
// Good ✅
public class CommandProcessor {
    private static final int MAX_RETRIES = 3;
    private String currentCommand;
    
    public String processCommand(String userInput) {
        // Implementation
    }
}

// Bad ❌
public class command_processor {
    private static int maxRetries = 3;
    private String current_command;
    
    public String process_command(String user_input) {
        // Implementation
    }
}
```

### Comments

- **JavaDoc** for public classes and methods
- **Inline comments** for complex logic
- **TODO comments** for future improvements

```java
/**
 * Processes user command and returns response
 * 
 * @param command The user's command string
 * @return Response message
 */
public String processCommand(String command) {
    // TODO: Add support for multi-line commands
    
    // Complex logic here
    if (condition) {
        // Explain why this is needed
    }
}
```

---

## 🎯 Adding New Features

### Example: Adding a New Command

1. **Update CommandProcessor.java**

```java
// In processCommand() method
else if (command.contains("weather")) {
    response = handleWeatherCommand(command);
}

// Add new handler method
private String handleWeatherCommand(String command) {
    if (networkManager.isOnline()) {
        // Call weather API
        String location = extractLocation(command);
        return weatherService.getWeather(location);
    } else {
        return "Weather requires internet connection. Currently offline.";
    }
}
```

2. **Update Help Message**

```java
private String getHelpMessage() {
    return """
        ...
        - "Weather in [location]" - Get weather forecast
        ...
        """;
}
```

3. **Test the Feature**

```java
// Manual testing
// 1. Run application
// 2. Type "weather in New York"
// 3. Verify response
```

4. **Update Documentation**

- Add to USER_GUIDE.md
- Add to README.md command list
- Update ARCHITECTURE.md if needed

---

## 🧪 Testing

### Manual Testing

Before submitting:
1. Test on your platform (Windows/Linux/macOS)
2. Test both online and offline modes
3. Test voice and text input
4. Verify no errors in logs

### Unit Tests (Future)

```java
@Test
public void testWeatherCommand() {
    CommandProcessor processor = new CommandProcessor(...);
    String response = processor.processCommand("weather in New York");
    assertNotNull(response);
    assertTrue(response.contains("New York"));
}
```

---

## 📤 Submitting Changes

### Commit Messages

Follow this format:

```
[Type] Brief description

Detailed explanation (if needed)

- Change 1
- Change 2
```

**Types:**
- `[Feature]` - New feature
- `[Fix]` - Bug fix
- `[Docs]` - Documentation changes
- `[Refactor]` - Code refactoring
- `[Test]` - Adding tests
- `[Style]` - Code style changes

**Examples:**

```
[Feature] Add weather command support

Implemented weather command that uses OpenWeatherMap API
to fetch current weather for specified location.

- Added WeatherService class
- Updated CommandProcessor
- Added API key configuration
```

```
[Fix] Resolve microphone access issue on Linux

Fixed permission error when accessing microphone on
Ubuntu 22.04 by adding audio group check.

- Updated STTEngine initialization
- Added permission check
- Improved error message
```

### Pull Request Process

1. **Update Your Branch**

```bash
git fetch upstream
git rebase upstream/main
```

2. **Push to Your Fork**

```bash
git push origin feature/your-feature-name
```

3. **Create Pull Request**

- Go to GitHub
- Click "New Pull Request"
- Fill out the template:

```markdown
**Description**
Brief description of changes.

**Type of Change**
- [ ] Bug fix
- [ ] New feature
- [ ] Documentation update
- [ ] Performance improvement

**Testing**
- [ ] Tested on Windows
- [ ] Tested on Linux
- [ ] Tested on macOS
- [ ] Tested offline mode
- [ ] Tested online mode

**Checklist**
- [ ] Code follows style guidelines
- [ ] Comments added where needed
- [ ] Documentation updated
- [ ] No new warnings or errors
- [ ] Tested thoroughly

**Screenshots (if applicable)**
Add screenshots of new features or UI changes.
```

4. **Respond to Feedback**

- Address review comments
- Make requested changes
- Push updates to your branch

---

## 🎨 UI/UX Contributions

### Improving the GUI

- Maintain consistent color scheme
- Use accessible contrast ratios
- Ensure responsive layouts
- Test with different screen sizes

### Adding Icons/Images

- Use royalty-free images
- Optimize file sizes
- Place in `src/main/resources/images/`
- Update `.gitignore` if needed

---

## 📚 Documentation Contributions

### What to Document

- New features and commands
- Configuration options
- Troubleshooting steps
- Code architecture changes
- API integrations

### Documentation Style

- Use clear, simple language
- Include code examples
- Add screenshots where helpful
- Keep formatting consistent

---

## 🌐 Internationalization (i18n)

### Adding Language Support

1. **Create Resource Bundle**

```properties
# messages_es.properties (Spanish)
greeting=¡Hola! ¿Cómo puedo ayudarte?
time.message=La hora actual es {0}
```

2. **Update Code**

```java
ResourceBundle bundle = ResourceBundle.getBundle("messages", locale);
String greeting = bundle.getString("greeting");
```

3. **Download VOSK Model**

- Get Spanish model from VOSK website
- Update configuration

---

## 🚀 Advanced Contributions

### Adding Online APIs

Example: Weather API integration

1. **Create Service Class**

```java
public class WeatherService {
    private final String API_KEY;
    
    public String getWeather(String location) {
        // API call implementation
    }
}
```

2. **Update Configuration**

```properties
weather.api.key=your_api_key
weather.api.url=https://api.weather.com
```

3. **Add Error Handling**

```java
try {
    return weatherService.getWeather(location);
} catch (IOException e) {
    return "Unable to fetch weather. Please try again.";
}
```

---

## 🏆 Recognition

Contributors will be:
- Listed in CONTRIBUTORS.md
- Mentioned in release notes
- Acknowledged in README.md

---

## 🔍 Code Review Process

### What We Look For

✅ **Functionality**: Does it work as intended?  
✅ **Code Quality**: Is it clean and maintainable?  
✅ **Performance**: Is it efficient?  
✅ **Documentation**: Is it well-documented?  
✅ **Testing**: Is it tested?  
✅ **Compatibility**: Works on all platforms?

### Typical Review Timeline

- Small fixes: 1-2 days
- New features: 3-7 days
- Major changes: 1-2 weeks

---

## ❓ Questions?

- **General Questions**: Open a GitHub Discussion
- **Bug Reports**: Open a GitHub Issue
- **Feature Requests**: Open a GitHub Issue
- **Code Questions**: Comment on relevant PR/Issue

---

## 📜 Code of Conduct

### Our Pledge

We are committed to providing a welcoming and inclusive environment for all contributors.

### Expected Behavior

- Be respectful and inclusive
- Accept constructive criticism
- Focus on what's best for the project
- Show empathy towards others

### Unacceptable Behavior

- Harassment or discrimination
- Trolling or insulting comments
- Publishing others' private information
- Other unprofessional conduct

---

## 🎓 Learning Resources

### For New Contributors

- [Java Tutorials](https://docs.oracle.com/javase/tutorial/)
- [JavaFX Documentation](https://openjfx.io/openjfx-docs/)
- [Git Basics](https://git-scm.com/doc)
- [GitHub Flow](https://guides.github.com/introduction/flow/)

### Project-Specific

- Read ARCHITECTURE.md for system design
- Review existing code for patterns
- Check closed PRs for examples
- Ask questions in Discussions

---

## 🎯 Priority Areas

Help is especially welcome in:

1. **Testing**: Write unit and integration tests
2. **Internationalization**: Add language support
3. **Plugins**: Create plugin system
4. **Performance**: Optimize code
5. **Documentation**: Improve guides
6. **Accessibility**: Enhance accessibility features

---

## 💪 Mentorship

New to open source? We're here to help!

- Ask questions without hesitation
- Request code review
- Pair program on complex features
- Learn from experienced contributors

---

## 🎉 Thank You!

Every contribution, no matter how small, helps make this project better. Thank you for being part of the Hybrid Voice Assistant community!

---

**Happy Contributing! 🚀**
