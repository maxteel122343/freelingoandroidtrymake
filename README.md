# Chispa (Android)

A voice-first language learning app rewritten in **Kotlin & Jetpack Compose**, forked from FreeLingo and customized around the **Chispa** flame mascot personality.

## Highlights

- **Ultra-minimal Light Voice Screen**: Open straight to the animated Chispa mascot and a single **Hold to Speak** button with barge-in interruption, haptic feedback, and a clean warm off-white + fiery orange palette.
- **Correction → Roast → Next Challenge**: Feedback calibrated to CEFR level (`A1`–`C2`) and roast intensity (`Auto`, `Playful`, `Medium Bite`, `Surgical`), backed by native Android `SpeechRecognizer` and `TextToSpeech`.
- **On-Device Persistence (Room + DataStore)**: Isolated study plans across 20 FreeLingo language variants (`en-GB` canonical default), SM-2 spaced-repetition flashcards, learner memory notes (recurring errors, preferred topics, notes), conversation history, XP, and streaks.
- **Secondary Practice Hub**: Tucked cleanly behind the menu button — SM-2 Flashcards, 50 curated speaking Situations, Study Plan & Placement Quiz, Grammar & Phrasebook reference, and 3 games (Vocabulary Pairs, Sentence Order, Error Detective).

## AI Tutor Status

Because Firebase setup was declined during project creation, live Gemini tutoring and cloud sync are disabled. All AI calls route through `TutorAiRepository`, currently backed by `PlaceholderTutorAiRepository`, which returns clearly labeled sample responses with zero embedded API keys. Enabling Firebase AI Logic later lets you swap in a live Gemini tutor at that single interface.

## Build

```bash
./gradlew assembleDebug
```
