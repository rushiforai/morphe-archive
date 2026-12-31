<img src="assets/icon.svg" width="64" height="64" alt="">

# GeniusBoard

Morphe patches for **Gboard** that inject LLM autocomplete and autocorrect directly into Gboard's native 3-slot suggestion bar — with **built-in in-app sign-in (no Termux required!)** and an optional local Termux backend.

## Features

- **Native 3-Slot Suggestion Bar (Zero Extra Banners):** Populates Gboard's existing `LatinFixedCountCandidatesHolderView` directly and intercepts taps inside Gboard's candidate-select handler. Stock suggestions stay visible while the LLM responds, and AI suggestions carry a toggleable `✦ ` badge (stripped on insert) so you can tell when the LLM is active.
- **Finishes Your Sentence:** The AI reads up to the last 600 characters of your message and works out the next few words.
  - Each suggestion shows at most two words. Choose 1, 2, 3 or whole phrases in **✦ GeniusBoard LLM** → **Most words per suggestion**.
  - Suggestions stay in the bar while you type towards them, and the rest of a phrase appears as soon as you tap its first part.
  - Slots are sized to fit their text, and Gboard's own words fill any space left over.
- **On/Off Button in the Keyboard:** Gboard's own panel (the four-squares button) has an **AI on / AI off** button. While it is off, nothing is read, remembered or sent, and Gboard's own suggestions are back. Hold and drag it to the toolbar like any other Gboard button.
- **Secrets Filtered Out:** Before anything is sent, passwords, API keys and access tokens, one-time codes, card, phone and other numbers of five or more digits, email addresses, and logins or parameters in links are replaced with placeholders such as `[hidden]`.
  - Nothing is asked while the word being typed looks like a secret. Password, number and email fields are skipped entirely.
  - This recognises common formats. A password made of ordinary words, without the word "password" near it, cannot be recognised, so use the button for those.
- **Remembers the Conversation:** What you sent, and what Screen Context saw, stays available as context for the same app for 4 hours. Choose off, 1 hour, 4 hours or 1 day under **Memory & Privacy**. It is kept in the phone's memory only, and gone when Gboard restarts or you tap **Forget Everything Now**. **Show What Was Last Sent** displays the exact text.
- **Native Settings Row & Material You Sheet:** Adds a native `✦ GeniusBoard LLM` row at the top of Gboard Settings (no floating button) that opens a high-contrast pill-chip settings dialog with live `Last AI suggestion` telemetry.
- **Built-in Standalone Sign-In (`direct` mode, default):** Talks directly to provider HTTPS endpoints from inside Gboard so it never gets "unplugged" when Termux restarts:
  - **OpenAI (ChatGPT browser OAuth PKCE):** Tap **Sign in with OpenAI** in Gboard Settings → `✦ GeniusBoard LLM` to sign in via an in-app browser sheet (Custom Tab) with a loopback callback (`localhost:1455`). The sheet deliberately leaves part of Gboard visible, because Power saving blocks the callback once Gboard is fully covered. It includes automatic token refresh and a **Paste & Finish** redirect URL fallback. Or paste an `OPENAI_API_KEY` under Advanced Settings.
  - **Gemini:** Tap **Get Gemini API Key** to grab a key from Google AI Studio and paste it in (default `gemini-3.5-flash-lite`).
  - **Claude:** Tap **Get Claude API Key** to grab a key from Anthropic Console and paste it in (default `claude-haiku-4-5`).
- **Prepared Ahead:** When you pause, the next suggestions for each one in the bar are fetched in advance, so they show as soon as you tap. This uses up to 3 extra requests per pause, and stops at 120 requests a minute. With Screen Context on, ways to start a reply are also fetched when you open the keyboard, so the first letters already find a match.
- **Model Presets & Fast Latency:**
  - Preset picker includes `gpt-6-luna`, `gpt-5.6-luna`, `gpt-6.1-terra`, `gpt-5.6-terra`, `gpt-6.2-sol`, `gemini-3.5-flash-lite`, `gemini-3.1-flash-lite`, `gemini-2.5-flash-lite`, `claude-haiku-4-5`, `claude-sonnet-4-6` (custom model IDs also supported).
  - Compact pipe-delimited output format, `service_tier: "priority"`, `reasoning.effort: "none"`, up to four requests at once, reused connections, and a 128-entry on-device LRU cache.
- **Screen Context (optional, off by default):** Suggestions can use the chat or page you are typing in, so they fit the conversation. Turn it on in **✦ GeniusBoard LLM** → **Screen Context**, then allow **GeniusBoard screen context** in Android's Accessibility settings.
  - **Also follow me between apps** adds the last two apps you looked at.
  - Visible text is sent to your chosen AI provider while you type.
  - Skipped: screens with a password box, incognito fields, apps whose name looks like a bank, wallet or password manager, and any app you list.
- **Side-by-Side Install (No Root Required):** Includes **Install side-by-side (GeniusBoard)** (`com.google.android.inputmethod.latin.genius`) and bypasses Gboard's internal APK certificate check.
- **Optional Local Backend (`local` mode / fallback):** If you prefer Termux CLI logins (`codex`, `claude`, `gemini`), switch Connection Mode to `local` or leave `direct` unsigned-in to fall back to `http://127.0.0.1:8765`.
- **Standard Morphe Updates:** Built from `MorpheApp/morphe-patches-template` with dynamic fingerprint resolution and `.mpp` releases.

## Getting Updates in Morphe Manager

1. Open **Morphe Manager** → **Settings** → **Sources** → **Add source**.
2. Add this repository URL:
   `https://github.com/MannyMor112/geniusboard`
3. Select **Gboard**, keep **GeniusBoard LLM** and **Install side-by-side (GeniusBoard)** enabled, and patch.
4. Open **Gboard Settings** → **✦ GeniusBoard LLM** (top row), tap **Sign in with OpenAI** (or paste a Gemini/Claude API key), pick your model preset, and tap **Test Live Suggestions**.

## Optional Local Backend (Termux / Linux)

```bash
# Log in to your preferred provider(s) like an agent:
node backend/cli.mjs login openai    # runs: codex login
node backend/cli.mjs login claude    # runs: claude login
node backend/cli.mjs login gemini    # runs: gemini

# Start the local backend daemon (127.0.0.1:8765):
./backend/termux-start.sh
# or:
node backend/cli.mjs start

# Check status and test live suggestions:
node backend/cli.mjs status
node backend/cli.mjs test "I am goign to the stor"
```

## Building Locally

```bash
./gradlew buildAndroid generatePatchesList
# Output bundle: patches/build/libs/patches-<version>.mpp
```
