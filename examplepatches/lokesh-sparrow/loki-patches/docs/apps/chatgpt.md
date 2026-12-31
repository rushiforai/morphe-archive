<!-- HEADER_START -->
# <img src="../../assets/icons/com.openai.chatgpt.png" width="36" height="36" align="top" alt=""> ChatGPT

![version](https://img.shields.io/badge/version-1.2026.356-2563eb?style=for-the-badge&labelColor=0d1117) ![patches](https://img.shields.io/badge/patches-11-14b8a6?style=for-the-badge&labelColor=0d1117) ![file](https://img.shields.io/badge/file-APKM-0ea5e9?style=for-the-badge&labelColor=0d1117) ![menu](https://img.shields.io/badge/menu-Settings-6e7681?style=for-the-badge&labelColor=0d1117)

[← All apps](../../README.md#apps)&nbsp;&nbsp;•&nbsp;&nbsp;`com.openai.chatgpt`&nbsp;&nbsp;•&nbsp;&nbsp;[v3.13.0](https://github.com/lokesh-sparrow/loki-patches/releases/tag/v3.13.0)

**🎯 Supported versions:** `1.2026.349` · `1.2026.356`
<!-- HEADER_END -->

## Features

| Feature | What you get |
|---|---|
| 🚫 **Hide ads (ChatGPT)** | No sponsored cards below answers or in search, on the Free and Go plans |
| 🕵️ **Remove telemetry (ChatGPT)** | No crash reports, usage tracking or app events sent to Sentry, Datadog, Segment or OpenAI's event servers |
| 🧹 **Hide upgrade prompts (ChatGPT)** | No Try Plus or trial pop-ups, no upgrade banners, cards or side menu item; the newer ones have their own switches |
| 💬 **Hide follow-up suggestions (ChatGPT)** | No suggested next questions under answers (off unless you pick it) |
| 🕶️ **Temporary chats by default (ChatGPT)** | New chats start temporary: not saved to history, not used for training (off unless you pick it) |
| 📋 **Copy answers as plain text (ChatGPT)** | Copy gives clean text without markdown marks; code is kept as is (off unless you pick it) |
| 🌐 **Open links in your browser (ChatGPT)** | Links open in your browser app, not ChatGPT's in-app tab (off unless you pick it) |
| 📝 **Export chats as Markdown (ChatGPT)** | **Export as Markdown** in every chat's ⋮ menu saves the chat as a `.md` file in Downloads/ChatGPT; Loki Patches → Chats → Share after export turns the Share sheet on or off |

## How-to

### Open the Loki Patches menu

- In ChatGPT: **Settings → Loki Patches** (the row under your account).
- Or long press the ChatGPT icon on your home screen → **Loki Patches**.

### Notes

- Answers, chats and image generation are untouched. Your plan and its limits are set by OpenAI and do not change.
- Remove telemetry leaves feature settings, your subscription and identity checks working.
- Your chats still go to OpenAI to be answered. To keep them out of training, turn off Settings → Data controls → Improve the model for everyone.
- OpenAI shows ads only to some Free and Go accounts and countries, so you may not have seen any yet.
- **Google sign-in can't work in patched ChatGPT.** On **Continue with Google**, ChatGPT asks Google Play Integrity to confirm it is the official app, and Google checks the app's signing key. A patched app is always re-signed with a different key, so Google reports it as unofficial and OpenAI's server rejects the login. That check happens on Google's and OpenAI's servers, so no patch or MicroG can bypass it.
- **Workaround:** sign in with email + password. If your account was made with Google, first add a password in the official app or on chatgpt.com: **Settings → Security and login → Password → Add**.
- Built for arm64, armv7, x86 and x86_64.

## Patches

<!-- PATCHES_START -->
| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|---|---|---|
| **Copy answers as plain text (ChatGPT)** | Copying an answer gives clean text: no ** stars, # headings or [link](...) marks. Code is kept as is. |  |
| **Disable Play Store updates (ChatGPT)** | Raises the version code so the Play Store never offers to update the patched app. ChatGPT still sees its real version. |  |
| **Export chats as Markdown (ChatGPT)** | Adds Export as Markdown to every chat's ⋮ menu: the chat is saved as a .md file in Downloads/ChatGPT, ready to share. |  |
| **GmsCore support (ChatGPT)** | Notifications through MicroG-RE 8 or newer (signed in) instead of Google Play services. Google sign-in can't work in patched ChatGPT; use email. |  |
| **Hide ads (ChatGPT)** | Hides the sponsored cards ChatGPT shows below answers and in search on the Free and Go plans. Answers, chats and images are not changed. |  |
| **Hide follow-up suggestions (ChatGPT)** | Hides the suggested next questions under answers and the floating follow-up button. |  |
| **Hide upgrade prompts (ChatGPT)** | Hides Try Plus and trial pop-ups, Claim offer, upgrade banners, cards and menu items, Work mode offers and invite prompts. Your plan does not change. |  |
| **Open links in your browser (ChatGPT)** | Links open in your default browser app instead of ChatGPT's in-app browser tab. |  |
| **Remove screenshot detection (ChatGPT)** | Taking a screenshot no longer opens ChatGPT's "Share screenshot" popup, and ChatGPT is not told a screenshot was taken. Android 14 and newer. |  |
| **Remove telemetry (ChatGPT)** | Stops crash reports, usage tracking and app events going to Sentry, Datadog, Segment and OpenAI. Chats and sign-in are not affected. |  |
| **Temporary chats by default (ChatGPT)** | Every new chat starts as a temporary chat: not saved to history, not used for training. |  |
<!-- PATCHES_END -->

## Switches

Open Loki Patches (ChatGPT's Settings, or long-press the icon). Every patch you applied has a switch under **Privacy** or **Chats**. Turn one off and ChatGPT behaves as unpatched for that feature; the app offers a restart.
