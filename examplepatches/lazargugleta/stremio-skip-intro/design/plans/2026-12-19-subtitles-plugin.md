# Subtitles Plugin Implementation Plan

**Goal:** Load subtitles from a file or OpenSubtitles into Stremio's player.
**Architecture:** One plain JS page plugin, injected by the existing watcher, which learns to handle several plugins.
**Tech Stack:** Plain JS (no build), PowerShell 5.1, `node --test`.
**Spec:** `design/specs/2026-12-19-subtitles-plugin-design.md`

## Global Constraints
- Separate from Skip Intro: no shared globals; each works without the other.
- Never break playback: every failure ends in a message in the panel.
- No new dependencies, no build step.

## Review Focus
- Switching episode while a search or download is running: the late result must not be applied.
- `.srt` in a legacy encoding (Arabic, Russian): decoded using the chosen language.
- Typing or pressing keys in the panel must not trigger player shortcuts.
- A file with no readable subtitles: clear message, nothing loaded.
- Installed watcher with no subtitles file yet: Skip Intro keeps working.

## Tasks
- [x] **1. Pure logic** (`subtitles.plugin.js`, `test/subtitles.test.js`): `decodeText(bytes, lang)`, `prepareSubtitle(name, bytes, lang) -> {name, type, text}`, `rankSubtitles(list, videoName)`, `toImdbId(videoId, fetchJson)`. Run `node --test test/subtitles.test.js`.
- [x] **2. Panel and player hookup** (`subtitles.plugin.js`): button, panel, file picker, drop handling, search, `window.StremioSubtitles.destroy()`.
- [x] **3. Watcher, installer, switch** (`launcher/`, `docs/install.ps1`).
- [x] **4. Check in the real Stremio Web**, then README.
