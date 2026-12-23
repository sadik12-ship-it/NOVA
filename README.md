# NOVA — Personal AI Android Assistant

A native Kotlin Android starter app with a dark chat UI, voice input, Quick Settings tile, chat history, and multiple API profiles.

## Included
- Google Gemini API profile support.
- OpenAI-compatible Chat Completions API profiles (custom providers can use the same format).
- Multiple saved profiles and active-provider switching.
- API keys encrypted with Android Keystore AES-GCM before being stored locally.
- Voice input through Android speech recognition.
- NOVA Quick Settings tile that opens the assistant.
- GitHub Actions workflow to build a debug APK.

## Build on GitHub
1. Upload/commit this project to a GitHub repository.
2. Open **Actions** and run **Build NOVA APK** (or push to `main`).
3. Open the successful workflow run.
4. Download the `NOVA-debug-apk` artifact.
5. Extract the artifact ZIP to get `app-debug.apk`.

## Add an API
Open NOVA → ⚙ → **Add API provider**.
- Gemini: Base URL `https://generativelanguage.googleapis.com/v1beta/models`; model `gemini-2.0-flash`; paste your Google AI Studio API key.
- OpenAI-compatible: Base URL such as `https://api.openai.com/v1`; enter a model supported by your provider and its API key.

Use only API providers and models for which you have permission and an active key. API usage may incur charges depending on provider and account.

## Important limitations
- This is a working starter implementation, not a full system automation agent. Android requires user permission and explicit user interaction for many device/app actions.
- Voice input uses the speech recognition service available on the device. TTS is initialized but assistant replies are not automatically spoken yet.
- OpenAI-compatible support depends on the provider exposing the Chat Completions request/response format. Gemini uses its generateContent endpoint.
- API keys are encrypted locally using Android Keystore, but this does not protect keys from a compromised device or malicious app with sufficient access. Do not commit keys to GitHub.
- This repository does not contain an API key.
- The debug APK is not signed for Play Store release.

## Technical
- Package: `com.sadik.nova`
- Min SDK: 23
- Compile SDK: 35
- Kotlin / Android Gradle Plugin
- No third-party runtime dependencies.
