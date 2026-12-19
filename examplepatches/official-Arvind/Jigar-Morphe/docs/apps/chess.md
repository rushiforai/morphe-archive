<!-- HEADER_START -->
# <img src="../../assets/icons/com.chess.png" width="36" height="36" align="top" alt=""> Chess

![version](https://img.shields.io/badge/version-4.10.36--googleplay-2563eb?style=for-the-badge&labelColor=0d1117) ![patches](https://img.shields.io/badge/patches-2-14b8a6?style=for-the-badge&labelColor=0d1117) ![file](https://img.shields.io/badge/file-APKM-0ea5e9?style=for-the-badge&labelColor=0d1117) ![menu](https://img.shields.io/badge/menu-HUD%20gear%20%C2%B7%20App%20shortcut-6e7681?style=for-the-badge&labelColor=0d1117)

[← All apps](../../README.md#apps)&nbsp;&nbsp;•&nbsp;&nbsp;`com.chess`&nbsp;&nbsp;•&nbsp;&nbsp;[v1.10.5](https://github.com/official-Arvind/Jigar-Morphe/releases/tag/v1.10.5)

**🎯 Supported versions:** `4.10.38-googleplay` · `4.10.36-googleplay`
<!-- HEADER_END -->

## Features

| Feature | What you get |
|---|---|
| ♟️ **Live Stockfish HUD (Chess)** | Hooks both `ChessBoardView` implementations (`v2` & legacy `view`) directly for instant exact FEN positions (zero OCR, zero overlay permissions). Draws color-coded MultiPV 1–5 arrows, dashed opponent threat arrow, animated vertical eval bar, and a minimal draggable HUD card (`⏸`, `⇅`, `⚙`). |
| 📖 **Opening Book & Move Quality** | Built-in ECO opening book recognition plus live Chess.com-style move classification (`★` Best, `✓` Excellent, `!` Good, `?!` Inaccuracy, `?` Mistake, `??` Blunder) based on expected-points loss. |
| 📋 **Live PGN & FEN Export** | Tracks in-game moves directly from FEN transitions with one-tap **Copy PGN** and **Copy FEN** actions. |
| 🧩 **Inbuilt Jigar Morphe Settings Row** | Flat, native-styled **Jigar Morphe** row inside Chess.com Settings using the repo's puzzle glyph (`IconDrawable.EXTENSION`). |
| ⚡ **Standalone Multi-Backend Engine** | Supports **Auto**, **Standalone Native Stockfish** (`filesDir/stockfish` or `libstockfish.so` — zero Termux required), **Local TCP Bridge** (`127.0.0.1:5050` for Termux **Stockfish 19**), **Root Exec**, and the **inbuilt pure-Java PeSTO engine** fallback. |
| 🎨 **Native Themes & Utilities** | **Chess** (`#262421` / `#81B64C`), **Obsidian**, **AMOLED**, and **Midnight** themes, **Keep screen awake**, and **Reset HUD position**. |

## Patches

<!-- PATCHES_START -->
| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|---|---|---|
| **Bundle Stockfish 19 (Chess)** | Downloads Stockfish 19 (arm64-v8a) at patch time into lib/arm64-v8a/libstockfish.so for standalone non-root use. | • Local Stockfish binary path (optional) |
| **Live Stockfish HUD (Chess)** | Inbuilt Stockfish HUD with MultiPV arrows, eval bar, opening book, move quality alerts, PGN export, and native/TCP/built-in engines. |  |
<!-- PATCHES_END -->
