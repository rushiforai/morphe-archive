# Gboard Rambler Enhancements

[![Latest Release](https://img.shields.io/github/v/release/abotmaker/gboard-rambler-enhancements?style=for-the-badge&color=34A853)](https://github.com/abotmaker/gboard-rambler-enhancements/releases/latest)
[![Total Downloads](https://img.shields.io/github/downloads/abotmaker/gboard-rambler-enhancements/total?style=for-the-badge&color=FBBC05&label=Downloads)](https://github.com/abotmaker/gboard-rambler-enhancements/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg?style=for-the-badge)](LICENSE)

**Get Rambler, Google's AI voice typing, on Android phones that don't have it.**

<p align="center">
  <img src="assets/rambler-hold-and-preview.webp" alt="Hold the space bar and talk, and clean text appears in the chat. Then the same with the live preview on: your words show above the keyboard while you talk" width="840" />
</p>

Hold the space bar, talk the way you normally do, and clean text appears: no "um", no typos.

Rambler is already inside Gboard, but Google [only turns it on for some Pixel phones](https://support.google.com/gboard/answer/17468539?hl=en). This free project unlocks it on other phones and adds extra features.

**[Install](#get-it)** · **[Features](#what-you-get)** · **[Use it with GboardWu](#use-it-with-gboardwu)** · **[Help](#help)**

### Ask your AI

Don't want to read, or wondering if it's safe? All the code is public, so your AI can check it for you. Copy this into ChatGPT, Gemini, Claude or any other AI that can open links:

```text
Help me with Gboard Rambler Enhancements. Read these two pages first:
https://raw.githubusercontent.com/abotmaker/gboard-rambler-enhancements/main/README.md
https://raw.githubusercontent.com/abotmaker/gboard-rambler-enhancements/main/TROUBLESHOOTING.md

The full code is here:
https://github.com/abotmaker/gboard-rambler-enhancements

Then ask me what I need: installing it, finding a setting, fixing a problem
or checking if it's safe.

If I ask if it's safe, look at the code and tell me:
- what it sends over the internet, and to whom
- what it saves on my phone, and how my AI key is stored
- which permissions it uses
- any risks I should know about
Show me the files you looked at, and say what you couldn't check.

Use simple words and give me one step at a time. Don't guess.
If you can't open a link or find the answer, tell me.
```

## Get it

You need Android 12L or newer. Your normal Gboard stays as it is.

1. Install **[Morphe](https://morphe.software)**, a free app that adds features to other apps.
2. **[Add this project to Morphe](https://morphe.software/add-source?github=abotmaker/gboard-rambler-enhancements&name=Gboard%20Rambler%20Enhancements&app=com.google.android.inputmethod.latin&appName=Gboard)**.
3. In Morphe, tap **Gboard** and download the version it suggests (**18.8.3**). Don't install that file.
4. Go back to Morphe, patch the file and install the result. You can leave all patches on.
5. Open **Gboard Rambler** from your apps and turn it on. Then hold the space bar and talk.

## What you get

<p align="center">
  <img src="assets/rambler-card-hold.webp" alt="Hold the space bar, then slide to go hands-free, cancel or pause" width="49%" />
  <img src="assets/rambler-card-quick-actions.webp" alt="Quick actions above the keyboard: Original, Spanish, Polish and Shorten. The words Polish removed are crossed out and the words it added are underlined" width="49%" />
</p>

<p align="center">
  <img src="assets/rambler-card-translate.webp" alt="Speak English and send Spanish, with Original to go back" width="49%" />
  <img src="assets/rambler-card-ai-rewrite.webp" alt="AI Rewrite turning a rough message into a professional one" width="49%" />
</p>

<p align="center">
  <img src="assets/rambler-offline.webp" alt="Offline dictation with airplane mode on. Swipe up on the keyboard's mic and a sign shows that offline is on. Then hold the space bar and talk, and the words appear in a note without internet" width="840" />
</p>

- **Voice typing:** hold the space bar to talk, slide up to go hands-free, or pause and carry on.
- **AI Rewrite:** fix mistakes, change the tone, or describe the edit you want.
- **Your style:** casual in chats, polite in email. Teach it names and words it gets wrong.
- **Offline dictation:** talk without internet, in more than 70 languages. Telegram's small, highly efficient TinyASR models run right on your phone, so your voice stays there.
- **Online or offline:** swipe the mic up or down to switch, or let it pick for you.
- **Live preview:** see your words while you talk *(experimental)*.
- **Translation:** speak one language, send another. 🔑
- **Quick actions:** polish, shorten or translate your text with one tap. After an edit, see which words changed. 🔑
- **And more:** shortcuts, send by voice, waveforms, sounds, stats, history, and swapping the toolbar's mic and menu.

🔑 needs a key from an AI service. Free ones from Groq, Gemini and OpenRouter work. **Everything else works without a key.**

Many extras are off at first. To turn them on, open **Gboard Settings → Rambler Enhancements**, or tap the **Rambler** icon on the keyboard's toolbar.

<p align="center">
  <img src="assets/rambler-settings-main.webp" alt="Rambler Enhancements main screen with the search bar and dictation stats, smart search finding a setting for &quot;stop adding periods&quot;, and the Dictation page with Swap mic and menu" width="840" />
</p>

<details>
  <summary>More pictures</summary>

**Offline dictation**

<p align="center">
  <img src="assets/rambler-settings-offline.webp" alt="Three screens of offline dictation. The Online or offline page with Google Rambler, Automatic and On this phone, the Swipe mic to switch setting, and English and Hindi downloaded. The EN button on the keyboard that switches the language while you talk. The Retry in Hindi button after a dictation in the wrong language" width="840" />
</p>

**Live preview**

<p align="center">
  <img src="assets/rambler-live-preview.webp" alt="While you talk, a small preview above the keyboard shows &quot;the draft looks good to me can we move the call to Wednesday no wait Thursday at 3&quot;. After you let go, the email gets &quot;The draft looks good to me. Can we move the call to Thursday at 3?&quot;" width="840" />
  <img src="assets/rambler-live-preview-styles.webp" alt="The live preview as a floating pill and as a docked bar" width="840" />
  <img src="assets/rambler-settings-live-preview.webp" alt="Live transcription preview in the settings list, its own page with a sample, style, height and badges, and the preview above the keyboard in an email" width="840" />
</p>

**Waveforms** (Android 13 or newer)

<p align="center">
  <img src="assets/rambler-looks.webp" alt="Five waveform looks while you talk: Hex Pearl, Ocean Glow, Amber Warmth, Neon Matrix and Minimal" width="840" />
</p>

**AI, voice and style settings**

<p align="center">
  <img src="assets/rambler-settings-ai.webp" alt="AI Rewrite with saved prompts, the AI service window with two keys and backup services, and Translate &amp; AI actions" width="840" />
  <img src="assets/rambler-settings-voice.webp" alt="Voice animation, Writing style by app, and Voice commands and shortcuts" width="840" />
</p>

</details>

<sub>Pictures are drawn from the real keyboard and settings screens, filled with sample data. Waiting times are shortened.</sub>

## Privacy

- **Your voice** goes to Google, as with Rambler on a Pixel. With offline dictation it stays on your phone.
- **If you add an AI service,** the text you translate or edit with it goes to that service. [More about this](TROUBLESHOOTING.md#what-is-sent-to-my-ai-service)
- **Your history and stats** stay on your phone. Your AI key is stored encrypted and is never part of a backup.

## Use it with GboardWu

[GboardWu](https://github.com/jasonwu1994/Gboard-patches) is a separate project with themes, clipboard tools and more. You don't need it, but both work together in one keyboard:

1. **[Add GboardWu to Morphe](https://morphe.software/add-source?github=jasonwu1994/Gboard-patches&name=GboardWu&app=com.google.android.inputmethod.latin&appName=Gboard)** too.
2. Turn on **Expert mode** in Morphe's settings, so it can use both.
3. Patch Gboard with both turned on. Don't turn on Rambler patches from any other project.

If the settings say **Rambler is off**, tap **Turn on**.

## Help

- **Something not working?** See the **[help guide](TROUBLESHOOTING.md)**.
- **Still stuck, or have an idea?** [Open an issue](https://github.com/abotmaker/gboard-rambler-enhancements/issues). For a problem, add the report from **Rambler Enhancements → Help → Something not working?** It never includes your text.

If you like it, a ⭐ helps others find it.

## Details

<details>
  <summary>All 10 patches</summary>

| Patch | What it does |
|---|---|
| **AI Write & Saved Prompts** | "Describe your edit", saved prompts, hiding built-in styles, your own AI service, more than one key, backup services in your order, and a different service for each prompt |
| **Waveform Animation** | Hex Dot Scope or Android Wave while you talk; Flow, Pulse or Sweep while it works; colors, glow and a live preview |
| **Productivity Tools** | Space bar and toolbar button, hands-free, pause, live preview *(experimental)*, minimize button, longer dictations, screen rotation, translation, custom prompts, Quick actions, send or search by voice, shortcuts, find & replace, smart search bars, learning from your fixes *(Beta)*, sounds, vibration, stats, history, backup and restore |
| **Offline Dictation** | Dictation that runs on your phone and works without internet, using Telegram's TinyASR. Always, or only when you're offline. Swipe the mic to change it. You download your language once, and can switch between up to 4 while you talk. Works by itself; pause, history, shortcuts and live preview come from Productivity Tools |
| **Custom Instructions** | Writing style for all apps, one app or one keyboard language |
| **Personal Dictionary** | Names and words Rambler should spell correctly, with `.txt` import and export |
| **Contact Names** | Up to 1,000 contact names in the dictionary *(needs Personal Dictionary)* |
| **Cursor-Aware Editing** | Edit selected text by voice, keep the cursor in the right place, keep the full transcript when you undo, or only ever add new words |
| **App Name & ID** | Lets the pack work without GboardWu, and lets you choose the keyboard's name. Does nothing when GboardWu's **Package Rename** is on |
| **App Context** | Tells Rambler which app and type of text box you're in |

</details>

<details>
  <summary>Exact Gboard versions</summary>

- **Recommended:** `18.8.3.1022711984-release-arm64-v8a`, on its own or with GboardWu `v5.0.0` or newer.
- **Older:** `18.5.4.993608717-release-arm64-v8a`, only together with GboardWu `v4.5.0` to `v4.7.x`.
- Newer Gboard versions may work, but aren't tested.
- Only for 64-bit ARM phones (`arm64-v8a`), which almost all recent phones are.

</details>

<details>
  <summary>Languages of the settings screens</summary>

English, Russian, Ukrainian (both by `@MANCrimSon`) and part of Traditional Chinese. Change it under **Rambler Enhancements → App settings → Language of these settings**. To add yours, see [`TRANSLATING.md`](TRANSLATING.md). You only need to translate one file, no coding.

</details>

## Credits & License

This is an unofficial project, not affiliated with Google.

- Waveforms & Auto-Learn From Fixes ported from [Hex by Anomaly](https://github.com/anomalyco/hex); Dictation Sounds concept & style themes inspired by Hex (MIT, see [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md))
- Offline dictation by [Telegram's TinyASR](https://github.com/dkaraush/tinyasr) (Apache 2.0) with [Silero VAD](https://github.com/snakers4/silero-vad) (MIT)
- Rambler patches adapted from [`nl-morphe-patches`](https://gitlab.com/johninnld/nl-morphe-patches) · Built for [Morphe](https://morphe.software) & [GboardWu](https://github.com/jasonwu1994/Gboard-patches) · **[GPL v3.0](LICENSE)**
