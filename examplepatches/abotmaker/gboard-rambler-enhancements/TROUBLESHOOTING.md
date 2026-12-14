# FAQ & Troubleshooting

Quick answers for common setup, AI Rewrite, Rambler dictation, and compatibility issues. If your issue isn't covered here, please [open an issue](https://github.com/abotmaker/gboard-rambler-enhancements/issues) with your Gboard version, GboardWu version, Rambler Enhancements version, phone model, and Android version.

---

## Setup & Installation

### How should I add this patch source in Morphe Manager?
Use the one-tap Morphe deep link instead of pasting raw GitHub URLs manually:
- **Gboard Rambler Enhancements:** https://morphe.software/add-source?github=abotmaker/gboard-rambler-enhancements&name=Gboard%20Rambler%20Enhancements&app=com.google.android.inputmethod.latin&appName=Gboard
- **GboardWu (required base patches):** https://morphe.software/add-source?github=jasonwu1994/Gboard-patches&name=GboardWu&app=com.google.android.inputmethod.latin&appName=Gboard

If you want to test pre-release fixes from the `dev` branch, turn on **Use pre-releases** in Morphe Manager and refresh your sources before patching.

### Do I need GboardWu too? Which Gboard versions work?
Yes. Currently this pack stacks on top of **GboardWu**:
- Enable **Advanced Voice Typing** in GboardWu (and set its backend to **Rambler** in GboardWu settings) for Rambler voice typing.
- Enable **Writing Tools** in GboardWu for AI Rewrite V2.
- Verified on **Gboard `18.8.3`** (with GboardWu `v5.0.0+`) and **`18.5.4`** (with GboardWu `v4.5.0+`). Don't enable duplicate Rambler patches from another fork at the same time.

### Where do I find the settings after patching?
Open **Gboard Settings -> GboardWu Patches -> Rambler Enhancements** (pinned at the top), **Gboard Settings -> Voice typing -> Rambler voice typing**, or tap the **Rambler** icon on Gboard's toolbar.

---

## AI Rewrite V2 & Custom LLM API (BYOK)

### "Describe your edit" is missing or I only see the old Writing Tools UI (EU / Germany / Galaxy Fold / tablets)
Google keeps Writing Tools V2 off by default in several regions and on unfolded foldables/tablets.
- Update to **Rambler Enhancements `v3.0.1` or newer** (with Gboard `18.8.3` and GboardWu `v5.0.1+`). It automatically unlocks Writing Tools V2 and the V2 toolbar flag with no manual setup.
- After installing the repatched APK, **force-stop Gboard once** and reopen Writing Tools.

### Built-in styles (Proofread, Add Emojis, Formal, etc.) still say "Your text is already perfect" or ignore my API key
Right now, **Custom LLM API (BYOK)** only routes **"Describe your edit"** and your **Saved Prompts** pills. Gboard's built-in style buttons still go to Google's server, which can refuse edits or truncate longer text.
- **Workaround:** Under **Rambler Enhancements -> AI Rewrite enhancements**, add a Saved Prompt (for example, `Add relevant emojis` or `Proofread and fix grammar`) and toggle **On bar**. Tapping that pill runs through your Groq / Gemini / OpenRouter / OpenAI key instead of Google's server.

### Long paragraphs, translations, or script conversions get cut off or hallucinate on Google's server
Google's built-in Gboard Server model has a tight output limit (~256 tokens) and frequently struggles with long paragraphs, translations, or non-Latin scripts.
- Enable **Custom LLM API (BYOK)** under **Rambler Enhancements -> AI Rewrite enhancements -> Custom LLM API (BYOK)**.
- **Groq (free tier, selected by default)** is usually the fastest (~250 to 600 ms). Gemini (free tier), OpenRouter (free tier), OpenAI, and local Ollama endpoints are also built in, with direct links inside the dialog to create a free API key.
- Tap **Test API connection** to verify your key before saving. If your API fails or hits a rate limit, automatic fallback to Gboard Server will trigger with a toast alert.

### Does Custom LLM API (BYOK) affect Rambler voice dictation speed or accuracy?
No. BYOK only applies to **AI Rewrite (Writing Tools)**. Changing or turning off your Groq/Gemini/OpenRouter key does not affect Rambler voice typing.

### Are my API keys stored safely? Are they exported in backups?
Each provider's API key is encrypted at rest using **Android Keystore (`AES-256-GCM`)** and is **never** included when you export a `.json` backup.

### Opening AI Rewrite on an empty text box cuts off "What do you want to write?"
Fixed in **`v3.0.2-dev.1`** (available on `dev` pre-releases and included in the next stable release).

---

## Rambler Voice Dictation: Speed, Languages & Layout

### Rambler became slow or stopped detecting Hindi, Bangla, or other non-English languages
If Rambler suddenly feels much slower than stock GboardWu or sticks to English when you speak another language, check these toggles in **Rambler Enhancements**:
1. **Dictionary & Contacts -> Strict name & word guard:** Turn this **OFF**. It injects extra experimental biasing instructions into every dictation request, which can add latency and pull multilingual speech toward English. *(Made opt-in by default in upcoming `v3.0.2+`.)*
2. **Dictionary & Contacts -> Dual-stream phonetic arbitration:** Make sure this experimental toggle is **OFF** (it runs dual recognition streams and adds latency/bandwidth).
3. **Dictionary & Contacts -> Use dictionary words:** If you synced hundreds of English contact names, try toggling this OFF to check if large Latin contact lists are biasing your non-English dictation.
4. **Custom Instructions:** Check whether you have an English default instruction or starter template active, since strong English instructions can keep Rambler from switching languages cleanly.
5. **Cursor-aware editing:** In very long notes or chat threads, sending surrounding text adds processing time. Turning on **Append-only** stops Gboard from sending surrounding text context.
6. **Waveform Animation:** On mid-range devices, switch **Waveform Animation** to **Stock Gboard** to check whether the slowdown is UI rendering lag from Hex glow redraws rather than server latency.

### I can't use my keyboard while Rambler is listening or loading
- When **Minimize keyboard button** is enabled, Rambler uses the full panel over the keyboard area. Tap the **`⌄⌄` minimize arrow** on the Rambler bar to collapse back to your keys at any time, or **`✕`** to cancel dictation.
- If you prefer Gboard's compact top toolbar that keeps your keys visible automatically, turn **OFF** **Minimize keyboard button** in **Rambler Enhancements -> Rambler Settings**.

### Hindi / Indic dictation comes out in Hinglish (Latin letters) instead of Devanagari
Stock Rambler often romanizes Indic speech when your active keyboard layout uses Latin letters.
- For dictation, you can test the experimental **Prefer native Indic script** toggle under **Custom Instructions** (results depend on Google's server).
- For reliable native-script conversion, create an **AI Rewrite Saved Prompt** (for example, `Convert this to natural Hindi in Devanagari script`) and run it with **Custom LLM API (BYOK)**.

---

## On-Device AI, Privacy & Work Apps

### Why don't Gboard's "Private Inference (AICore / Astrea)" or on-device Gemini Nano work?
Two Android platform restrictions apply to non-root patched Gboard:
1. **Gboard's Private Inference (`AICore` / `Astrea`)** is Google's *Private AI Compute* cloud enclave (not local Gemini Nano) and requires eligible Pixel hardware/accounts plus Google's official release signature.
2. **On-device Gemini Nano via AICore:** Even on non-Pixel phones where AICore and Gemini Nano are installed and active, Android AICore enforces a foreground-Activity-only policy for third-party / re-signed apps and rejects inference calls from an active keyboard (`InputMethodService`) with `statusCode = 30 (BACKGROUND_USE_BLOCKED)`.

If you want **100% offline, on-device AI Rewrite** without root, you can run a local OpenAI-compatible server on your phone (such as Termux + `llama-server` or a local Ollama-compatible app) and point **Custom LLM API (BYOK)** at `http://127.0.0.1:<port>/v1` (no API key needed).

### Microsoft Teams / Intune work apps block patched Gboard
When Microsoft Teams or other work apps are managed by an organization's Microsoft Intune policy, the app checks the active keyboard's package name and official signing certificate directly through Android. A patched or re-signed Gboard cannot spoof that check.
- **Workaround:** Keep stock Gboard (or another IT-approved keyboard like Samsung Keyboard or SwiftKey) installed alongside patched Gboard and switch to it with the globe/keyboard switcher icon when typing in managed work apps.

---

## Waveforms & Dictation Sounds

### Custom Hex waveforms don't appear
- Requires **Android 13+** and the **Waveform Animation** patch selected when patching in Morphe Manager.
- Check **Rambler Enhancements -> Waveform & Sounds** to make sure a non-stock listening/processing style is selected.

### Dictation sounds aren't playing
- **Dictation Sounds** are opt-in (OFF by default) and require the **Productivity Tools** patch in addition to **Waveform Animation**.
- Sounds automatically stay muted when your phone is in **Silent** or **Vibrate** mode, or when **Headphones only** is enabled and no headphones are connected.
