# Gboard Rambler Enhancements

[![Add Source to Morphe](https://img.shields.io/badge/Morphe-Add%20Patch%20Source-4285F4?style=for-the-badge)](https://morphe.software/add-source?github=abotmaker/gboard-rambler-enhancements&name=Gboard%20Rambler%20Enhancements&app=com.google.android.inputmethod.latin&appName=Gboard)
[![Latest Release](https://img.shields.io/github/v/release/abotmaker/gboard-rambler-enhancements?style=for-the-badge&color=34A853)](https://github.com/abotmaker/gboard-rambler-enhancements/releases/latest)
[![Total Downloads](https://img.shields.io/github/downloads/abotmaker/gboard-rambler-enhancements/total?style=for-the-badge&color=FBBC05&label=Downloads)](https://github.com/abotmaker/gboard-rambler-enhancements/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg?style=for-the-badge)](LICENSE)

**Unlock Rambler, Google's AI voice typing, on phones that don't have it. Then make it work your way, with extra features.**

<p align="center">
  <img src="assets/rambler-looks.webp" alt="Five waveform looks while you talk: Hex Pearl, Ocean Glow, Amber Warmth, Neon Matrix and Minimal" width="840" />
</p>

Hold the space bar, talk the way you normally do, and clean text appears: no "um", no typos.

Google [offers Rambler only on Pixel 10 and Pixel 11 phones](https://support.google.com/gboard/answer/17468539?hl=en), and not on the Pixel 10a. But it's already inside Gboard, just switched off for everyone else. These free patches:

- **Unlock it:** Rambler and AI Rewrite work on other Android phones too.
- **Give you control:** choose how you start, how your text is written in each app, and which names it knows.
- **Add more:** Quick actions, translation, pause, send by voice, shortcuts, custom waveforms and stats.

<p align="center">
  <img src="assets/rambler-demo.webp" alt="Hold the space bar and talk: &quot;hey um I'm running ten minutes late uh can you grab us a table&quot; becomes clean text in the chat box" width="840" />
</p>

## Get it

**You need:** a phone with Android 12L or newer (Android 13 or newer for the custom waveforms) and an internet connection. **No AI key is needed** for voice typing or AI Rewrite.

1. Install **[Morphe](https://morphe.software)**, the free app that adds patches to other apps.
2. **[Add Gboard Rambler Enhancements to Morphe](https://morphe.software/add-source?github=abotmaker/gboard-rambler-enhancements&name=Gboard%20Rambler%20Enhancements&app=com.google.android.inputmethod.latin&appName=Gboard)**.
3. In Morphe, tap **Gboard**. Morphe helps you download the right version, **18.8.3**. Only download it, don't install it.
4. Go back to Morphe, patch the file and install it. The default choices are fine.
5. Open **Gboard Rambler** from your apps and turn it on. Then hold the space bar and talk.

It installs next to Google's Gboard, which stays as it is. Already using GboardWu? See [Use it with GboardWu](#use-it-with-gboardwu).

## What you get

<p align="center">
  <img src="assets/rambler-card-hold.webp" alt="Hold the space bar, then slide to go hands-free, cancel or pause" width="49%" />
  <img src="assets/rambler-card-quick-actions.webp" alt="Quick actions above the keyboard: Original, Spanish, Polish and Shorten" width="49%" />
</p>

<p align="center">
  <img src="assets/rambler-card-translate.webp" alt="Speak English and send Spanish, with Original to go back" width="49%" />
  <img src="assets/rambler-card-ai-rewrite.webp" alt="AI Rewrite turning a rough message into a professional one" width="49%" />
</p>

### Unlocked: already in Gboard, but switched off by default

- **Rambler voice typing** on phones Google left out.
- **AI Rewrite:** fix mistakes, change the tone, or describe the edit you want.
- **Your own writing style:** tell Rambler how to write, with different styles for each app or keyboard language. Casual in chats, polite in email.
- **Names and words spelled right:** add them yourself, import a list, or use your contacts if you allow it.
- **Edit by voice:** select some text and say what to change.
- **Text that fits the app:** Rambler can see which app and kind of text box you're in.

### Added by this project

- **Hold and slide:** hold the space bar to talk. Slide up to go hands-free, or left to cancel.
- **Pause and carry on** without losing what you said.
- **Speak one language, send another** *(needs an AI service)*.
- **Quick actions:** polish, shorten or translate with one tap, or describe your own edit. Tap **Original** to go back *(needs an AI service)*.
- **Saved prompts:** keep the edits you use most in AI Rewrite.
- **Send by voice:** say "send it" and your message is sent.
- **Shortcuts:** say "my address" and get the full text.
- **Learns from your fixes:** correct the same word twice and Rambler remembers it *(Beta)*.
- **Waveforms, sounds and vibration:** five ready-made looks, or pick your own colors.
- **Stats and history:** see the time you saved and find past dictations. Both stay on your phone.

Some extras are off until you turn them on, such as Quick actions, translation, Send by voice, learning from your fixes and sounds.

## Do I need an AI key?

**Not for voice typing or AI Rewrite.** They use Google's own AI.

**Yes for translation, Quick actions and custom prompts.** Free keys from **Groq**, **Gemini** and **OpenRouter** work. So do **OpenAI** and your own server, such as Ollama. The app links you to the page where you get a key.

**What goes where:** your voice goes to Google. If you add an AI service, the text you translate or edit with it goes to that service. Your key is stored encrypted on your phone and is never part of a backup.

## Where are the settings?

Open **Gboard Settings** and tap **Rambler Enhancements** at the top, or tap the **Rambler** icon on the keyboard's toolbar. Can't find something? Use the search bar. It finds every setting, plus your saved words, prompts and past dictations.

<p align="center">
  <img src="assets/rambler-settings-main.webp" alt="Rambler Enhancements main screen with dictation stats on top, the grouped settings list, and the Dictation page" width="840" />
</p>

<details>
  <summary>More pictures: AI tools, waveforms, writing style and voice actions</summary>
  <p align="center">
    <img src="assets/rambler-settings-ai.webp" alt="AI Rewrite with saved prompts, the AI service window, and Translate &amp; AI actions" width="840" />
  </p>
  <p align="center">
    <img src="assets/rambler-settings-voice.webp" alt="Waveform animation, Writing style by app, and Voice actions and replacements" width="840" />
  </p>
</details>

<sub>Pictures are drawn from the real keyboard and settings screens, filled with sample data. Waiting times are shortened.</sub>

## Use it with GboardWu

[GboardWu](https://github.com/jasonwu1994/Gboard-patches) adds themes, clipboard tools and much more. It's optional, and both packs work together in one keyboard:

1. Add [GboardWu](https://morphe.software/add-source?github=jasonwu1994/Gboard-patches&name=GboardWu&app=com.google.android.inputmethod.latin&appName=Gboard) to Morphe as a second source.
2. Turn on **Expert mode** in Morphe's settings. Without it, Morphe uses only one source at a time.
3. Patch Gboard with both sources turned on. The keyboard keeps GboardWu's name and all your settings.
4. If you see **Rambler is off** at the top of the Rambler Enhancements settings, tap **Turn on**.

The settings are then at the top of GboardWu's **Patches** page. Please don't also turn on Rambler patches from another pack.

> **Already using both?** Nothing changes for you. Update as usual and leave the new **App Name & ID** patch as it is.

## Help

Something not working? The **[FAQ & Troubleshooting Guide](TROUBLESHOOTING.md)** covers AI Rewrite, AI keys, slow dictation, languages and work apps like Microsoft Teams.

Still stuck? Open **Rambler Enhancements → Help → Something not working?** and attach the report to an [issue](https://github.com/abotmaker/gboard-rambler-enhancements/issues). It never includes your text. Ideas are welcome there too, and a ⭐ helps others find this.

**Can I get Rambler in any language or country?** The patches don't add languages. Google runs the voice typing, so [its languages](https://support.google.com/gboard/answer/17468539?hl=en) and usage limits apply, and Google can change them.

## Details

<details>
  <summary>All 9 patches</summary>

| Patch | What it does |
|---|---|
| **AI Write & Saved Prompts** | "Describe your edit", saved prompts, hiding built-in styles, your own AI service an optional backup AI service, and Gboard's own AI as the last resort |
| **Waveform Animation** | Hex Dot Scope or Android Wave while you talk; Flow, Pulse or Sweep while it works; colors, glow and a live preview |
| **Productivity Tools** | Space bar and toolbar button, hands-free, pause, longer dictations, screen rotation, translation, custom prompts, Quick actions, send or search by voice, shortcuts, find & replace, smart search bars, learning from your fixes *(Beta)*, sounds, vibration, stats, history, backup and restore |
| **Custom Instructions** | Writing style for all apps, one app or one keyboard language |
| **Personal Dictionary** | Names and words Rambler should spell correctly, with `.txt` import and export |
| **Contact Names** | Up to 1,000 contact names in the dictionary *(needs Personal Dictionary)* |
| **Cursor-Aware Editing** | Edit selected text by voice, keep the cursor in the right place, keep the full transcript when you undo, or only ever add new words |
| **App Name & ID** | Lets the pack work without GboardWu, and lets you choose the keyboard's name. Does nothing when GboardWu is there |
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

English, Russian, Ukrainian (both by `@MANCrimSon`) and part of Traditional Chinese. Change it under **Rambler Enhancements → Help → UI language**. To add yours, see [`TRANSLATING.md`](TRANSLATING.md). You only need to translate one file, no coding.

</details>

## Credits & License

This is an unofficial project, not affiliated with Google.

- Waveforms & Auto-Learn From Fixes ported from [Hex by Anomaly](https://github.com/anomalyco/hex); Dictation Sounds concept & style themes inspired by Hex (MIT, see [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md))
- Rambler patches adapted from [`nl-morphe-patches`](https://gitlab.com/johninnld/nl-morphe-patches) · Built for [Morphe](https://morphe.software) & [GboardWu](https://github.com/jasonwu1994/Gboard-patches) · **[GPL v3.0](LICENSE)**
