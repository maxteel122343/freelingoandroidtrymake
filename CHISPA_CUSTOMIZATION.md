# Chispa Customization Instructions (for AI Coding Studio)

This is a fork of FreeLingo being transformed into **Chispa** — a voice-first language learning app with a roast personality (competitive with Pingo and Oddi).

**Goal of the interface:** Ultra-minimal, light theme, open the app and immediately talk. The mascot is centered, one big "Hold to Speak" button, almost no other UI elements on the main screen.

## Required Changes (do these)

### 1. Swap the LLM
- Default LLM must become the **Qwen4 35B A3B Uncensored** model via OpenAI-compatible API.
- Base URL: `https://api.uncensoredllm.ai/v1`
- Model ID: `qwen4-35b-a3b-uncensored`
- Keep the existing provider abstraction but make this the default and recommended path.
- No content filters. The model is abliterated.

### 2. Inject the Roast System Prompt
- Replace / override the default tutor system prompt with the roast personality.
- The prompt must be calibrated by CEFR level (A1 = playful light roast, B2 = medium bite, C1+ = surgical).
- Format of responses should support: correction + roast + next challenge.
- Store the prompt in a clear location (e.g. `backend/prompts/chispa_system.md` or equivalent) so it is easy to edit.
- Reference the full prompt content from the companion `roast-tutor` repository if needed, or implement a solid version based on the description below.

**Personality summary:**
- Name: Chispa (a living spark / flame mascot)
- Cheeky, sarcastic, but pedagogically useful.
- Escalates roast intensity with user level.
- Always corrects first, then roasts, then challenges.

### 3. Adapt the Interface (Light Theme + Ultra-Minimal)
- Switch to a **light theme** by default (white / off-white background, orange accents).
- Main screen after onboarding / start:
  - Large Chispa mascot centered
  - Big, prominent "Hold to Speak" button (or equivalent voice control)
  - Almost no other UI elements visible
  - Lots of white space
- Hide or collapse secondary features (flashcards, grammar library, games, full dashboard) behind menus or secondary screens.
- The primary user flow must feel like: open app → see mascot → hold button → talk.

### 4. Add Memory Layer
- Persist user-specific memory (recurring errors, preferred topics, progress notes, roast intensity preference).
- Inject relevant memory snippets into the system prompt on each session.
- Use the existing PostgreSQL storage; add tables or extend the current memory system as needed.
- Memory should improve personalization over time without cluttering the UI.

### 5. Adjust the Main Flow
- Reduce friction: minimize mandatory onboarding steps for returning users.
- After first setup, the default landing should be the voice conversation screen (or a one-tap start).
- Keep CEFR plans and flashcards available, but they are secondary to the voice roast sessions.
- Ensure barge-in / interruption works cleanly if the voice pipeline supports it.

## Secondary / Nice-to-Have
- Branding: rename visible strings from FreeLingo / Lingu to Chispa where appropriate (mascot, titles, etc.).
- Android-first + Web mirror is acceptable; iOS can come later.
- Keep the existing FreeLingo architecture (FastAPI + Next.js + Docker) as the foundation.

## What NOT to break
- Authentication, database migrations, Docker setup, and the modular backend structure.
- Existing CEFR curriculum and flashcard systems (just de-emphasize them in the UI).
- Speech pipeline abstraction (STT/TTS providers).

## Success Criteria
- User can open the app and start a voice conversation with almost no clicks.
- The AI uses the roast personality and corrects the user.
- Light, clean UI with the mascot centered.
- Memory of past errors influences future sessions.
- LLM calls go to the uncensored Qwen endpoint by default.

---

**For the coding agent:** Implement the changes above. Prefer small, clear diffs. Update relevant specs or create new ones under `specs/` if needed. After code changes, the remaining issues will be flagged by the compiler / type checker / tests.
