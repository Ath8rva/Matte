# Matte

Matte is an Android app that brings AI-powered writing assistance to every app on your phone. It works by running silently in the background and watching for special commands you type in any text field. When it detects a command, it sends your text to your own Ollama server, gets an AI-generated response, and replaces the text automatically.

No custom keyboard. No floating bubbles. No cloud services you do not control. Just type a command and get a result.


## How It Works

Matte uses Android's Accessibility Service to monitor text changes across all apps on your device. When you finish typing and add a command like `@matte` at the end of your text, the app picks it up, strips the command, sends the text to your Ollama instance, and replaces the entire text field with the AI response.

The connection to Ollama goes through a Cloudflare tunnel (using cloudflared), so you can use it from any network, not just your home Wi-Fi.


## Built-in Commands

There are four commands that come with the app out of the box.

### @matte

Generates an AI reply based on the text you typed. Good for drafting responses to messages.

Example: Type `Hey, want to grab lunch tomorrow? @matte` in any text field. Matte replaces it with an AI-generated reply.

### @fix

Corrects grammar, spelling, and punctuation errors in your text.

Example: Type `i hav a problm with this sentense @fix` and it gets replaced with the corrected version.

### @emoji

Adds relevant emojis to your text naturally.

Example: Type `I love this beautiful weather today @emoji` and it comes back with emojis placed throughout the text.

### @translate

Translates your text to another language. Add the target language after the command.

Example: Type `Good morning @translate spanish` and it gets replaced with the Spanish translation.

If you do not specify a language, it uses the default language set in the app settings (English by default).


## Custom Commands

You can create your own commands through the app. Each custom command has a trigger word and a system prompt that tells the AI what to do.

For example, you could create a command called `@formal` with the prompt "Rewrite the following text in a formal professional tone. Output only the rewritten text." Then typing `hey can we push the meeting @formal` would give you a professionally worded version.

Custom commands are managed in the Custom Commands screen inside the app. You can add, edit, and delete them at any time. They cannot use the same trigger names as the built-in commands.


## Command History

Every command you run gets logged in the app with the timestamp, the app you were using, what you typed, and what the AI returned. You can view this history inside the app and copy any past output to your clipboard. You can also clear the entire history if you want.


## Requirements

- An Android device running Android 12 (API 31) or higher
- Ollama installed and running on a computer (your desktop, laptop, or a server)
- cloudflared installed on the same computer as Ollama (for remote access from any network)

### Software versions used during development

- Kotlin 2.1.0
- Jetpack Compose (December 2024 BOM)
- Material 3
- Ktor Client 3.0.3 (HTTP client)
- Room 2.6.1 (local database)
- Jetpack DataStore 1.1.1 (settings storage)
- Android Gradle Plugin 8.7.3
- Gradle 8.9


## Setup

### Step 1: Get Ollama running

Install Ollama on your computer from https://ollama.com and pull a model. For example:

```
ollama pull llama3.2
```

Make sure Ollama is running and accessible at http://localhost:11434. You can verify by opening that URL in a browser. It should say "Ollama is running".

### Step 2: Set the OLLAMA_ORIGINS environment variable

Ollama blocks requests from external origins by default. You need to allow all origins so the tunnel can reach it.

On Windows, open a terminal and run:

```
setx OLLAMA_ORIGINS "*"
```

Then restart Ollama for it to take effect.

On macOS or Linux, add this to your shell profile:

```
export OLLAMA_ORIGINS="*"
```

### Step 3: Start a Cloudflare tunnel

Install cloudflared from https://developers.cloudflare.com/cloudflare-one/connections/connect-networks/downloads/ and run:

```
cloudflared tunnel --url http://localhost:11434
```

It will print a URL like `https://something-something.trycloudflare.com`. This is your Ollama server URL. Copy it.

Note: This URL changes every time you restart cloudflared. If you want a permanent URL, set up a named tunnel with a free Cloudflare account.

### Step 4: Use the start script (Windows only)

A batch file is included that starts Ollama (if not already running) and the Cloudflare tunnel in one go:

```
start-matte.bat
```

It opens separate windows for each service. The Cloudflare tunnel window will show your URL.

### Step 5: Build and install the app

Open the project in Android Studio, let Gradle sync, and run it on your device.

Or build from the command line:

```
./gradlew assembleDebug
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`. Transfer it to your phone and install it.

### Step 6: Configure the app

When you first open Matte, it walks you through setup:

1. Enter the Cloudflare tunnel URL you copied earlier
2. Test the connection (it should say "Connected")
3. Pick an Ollama model from the list that appears
4. Grant the Accessibility Service permission (the app takes you to the system settings page)
5. Grant the "Draw over other apps" permission (needed for the floating spinner that appears while processing)

After setup, you can change any of these in the Settings screen.


## Project Structure

```
app/src/main/java/com/matte/
    MatteApp.kt                          Application class
    accessibility/
        MatteAccessibilityService.kt     Core service that monitors text fields
        CommandParser.kt                 Parses @commands from text input
    ai/
        OllamaClient.kt                 HTTP client for Ollama API
        OllamaModels.kt                 Data classes for API requests and responses
        PromptTemplates.kt              System prompts for each built-in command
    data/
        SettingsRepository.kt            App settings (DataStore)
        MatteDatabase.kt                 Room database setup
        CustomCommand.kt                 Custom command data model
        CustomCommandDao.kt              Database operations for custom commands
        CommandHistoryEntry.kt           History entry data model
        CommandHistoryDao.kt             Database operations for history
    ui/
        MainActivity.kt                  Single activity entry point
        navigation/
            NavGraph.kt                  Screen navigation
        screens/
            HomeScreen.kt                Main dashboard
            SetupScreen.kt               First-time setup wizard
            SettingsScreen.kt            App settings
            CommandGuideScreen.kt        Built-in command reference
            CustomCommandsScreen.kt      Manage custom commands
            HistoryScreen.kt             View past command history
        overlay/
            FloatingIndicator.kt         Floating spinner during processing
        theme/
            Theme.kt                     Material 3 theme
            Color.kt                     Color definitions
            Type.kt                      Typography definitions
    util/
        AccessibilityUtil.kt             Helper for checking permissions
```


## How the Accessibility Service Works

The service registers to receive `TYPE_VIEW_TEXT_CHANGED` events from all apps. Every time text changes in any text field on the device, the service gets notified. It waits 500 milliseconds after the last keystroke (debounce) to avoid triggering while you are still typing. Then it checks if the text ends with a known command.

If a command is found, it strips the command from the text, builds a prompt using the command's system prompt and the remaining text, sends it to Ollama via the configured URL, and injects the response back into the text field using `AccessibilityNodeInfo.performAction(ACTION_SET_TEXT)`.

While the AI is processing, a small floating spinner appears on screen (if enabled in settings). If Ollama is unreachable or returns an error, a toast message appears and the original text is left untouched.


## Permissions

The app requires the following permissions:

- INTERNET: To communicate with the Ollama server through the tunnel
- ACCESSIBILITY_SERVICE: To monitor and modify text fields across all apps
- SYSTEM_ALERT_WINDOW: To show the floating processing indicator over other apps
- FOREGROUND_SERVICE: To keep the service running reliably in the background
- POST_NOTIFICATIONS: To show the persistent notification that keeps the service alive


## Technical Notes

- The app connects to Ollama using the OpenAI-compatible API endpoint (`/v1/chat/completions`), not the native Ollama endpoint. This makes it compatible with any OpenAI-compatible backend if you ever want to swap Ollama for something else.

- All HTTP requests include the `ngrok-skip-browser-warning: true` header. This is harmless on non-ngrok connections and prevents ngrok from returning an HTML warning page instead of the API response, in case you use ngrok instead of cloudflared.

- Settings are stored using Jetpack DataStore (preferences). Custom commands and history are stored in a local Room database. Nothing is sent anywhere except to your own Ollama server.

- The app uses Ktor as its HTTP client with the CIO engine. Request timeout is set to 120 seconds to accommodate slower models.

- The floating indicator uses a `WindowManager` overlay with `TYPE_APPLICATION_OVERLAY`. It is not interactive and does not intercept touches.


## License

This project is provided as-is for personal use.
