# Gboard One-Tap AI Rewrite (Morphe Patch)

[![Add Source to Morphe](https://img.shields.io/badge/Morphe-Add%20Patch%20Source-4285F4?style=for-the-badge)](https://morphe.software/add-source?github=JayeshVegda/gboard-ai-rewrite&name=Gboard%20AI%20Rewrite&app=com.google.android.inputmethod.latin&appName=Gboard)
[![Latest Release](https://img.shields.io/github/v/release/JayeshVegda/gboard-ai-rewrite?style=for-the-badge&color=34A853)](https://github.com/JayeshVegda/gboard-ai-rewrite/releases/latest)

Standalone [Morphe](https://morphe.software) patch repository that adds a permanent **✨ One-Tap AI Rewrite button** beside Gboard's microphone icon (`key_pos_header_power_key`). Designed to stack cleanly alongside `jasonwu1994/Gboard-patches` and `abotmaker/gboard-rambler-enhancements` on Gboard `18.8.3.1022711984-release-arm64-v8a`.

## Features

- **One-Tap Native AI Rewrite:** Reads the full active input field, invokes Gboard's native Google AI Rewrite gRPC client (`oso` / `qht`) headlessly with zero external API keys, and replaces the text in one tap.
- **Saved Prompt Integration:** Automatically selects your saved British English (`British` / `UK`) prompt from Rambler Enhancements (`rambler_enhancements_prefs`) when present, with a built-in British English fallback.
- **Long-Press ✨ Menu:** Long-press the ✨ button anytime to switch saved prompts, enter/edit a custom prompt, or configure **Auto-Send / Hit Enter** (`Off`, `Smart Send`, `Send Action only`, `Always hit Enter`) for apps like Signal and Instagram.

## Requirements

- Gboard `18.8.3.1022711984-release-arm64-v8a`
- In `Gboard-patches`: enable `Package Rename` (if system Gboard cannot be replaced cleanly) and `AI Writing Tools` (set to **Gboard Server**).
