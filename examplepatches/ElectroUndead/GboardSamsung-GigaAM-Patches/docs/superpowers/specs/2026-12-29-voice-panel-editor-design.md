# Dynamic Dictation Panel Editor (Gboard ASR `beta`)

## Intent
Let users customize the Gboard ASR dictation modal directly over any open app (reordering/adding/removing buttons, toggling blocks, tuning size, pause button placement, surface style, and accent color) while keeping a fail-safe reset/preset card in `Gboard ASR Patches` settings and full backup portability.

## Scope & Constraints
- **Target branch:** local `beta` branched off `main` (`v4.27.2-voice.17`). Do not touch `main`, GitHub Releases, or Yandex Disk until local testing is approved.
- **Standalone modularity:** `extensions/voice` must remain self-contained (zero compile dependency on `extensions/extension`).
- **UI quality bar:** monochrome custom-drawn vector icons (`Canvas` views, no colored emojis on panel controls), visible touch feedback (`RippleDrawable`) + haptic feedback on every control, adaptive light/dark palettes, zero overlap with system navigation bars.
- **Push-to-talk preserved:** compact spacebar hold overlay (`showCompactPushToTalk`) stays lightweight and unaffected.
- **No stub buttons:** action library contains only working Gboard ASR actions (no placeholder AI button).
- **JVM testability:** config model, presets, row mutations, validation, and JSON serialization must be pure Java (no Android `Looper`/framework calls) so JUnit runs directly on JVM.

## Approaches Considered
1. **Modal-only editor (`✎`):** fast in-context editing, but hiding the top bar leaves no obvious way back to reset or re-enter editing.
2. **Settings-only builder screen:** plenty of space, but pulls the user out of their chat app and breaks live visual feedback.
3. **Hybrid (selected):** live 3-tab editor directly inside the dictation modal (`✎` in top bar + long-press on modal background as fallback) plus a compact «Панель диктовки» card in `Gboard ASR Patches` (preset picker + reset to default). Gives instant live editing over the real app with zero lockout risk.

## Approved Design

### 1. Data Model (`VoicePanelConfig`)
- Stored in `gboard_voice_prefs` under key `dictation_panel_config_json` (JSON schema `v: 1`).
- **Customizable rows:** `row1` (tools bar, `0..6` actions) and `row2` (bottom bar, `1..6` actions; never empty so the user always has at least one finish/exit button).
- **Action library (15 actions):** `select`, `copy`, `paste`, `clear`, `clear_all`, `language`, `engine`, `insert_target`, `newline`, `send`, `punctuation`, `backspace_word`, `cancel`, `done`, `settings`.
- **Blocks & geometry:** `heightPreset` (`compact` | `standard` | `tall`), `showTopBar`, `showStatus`, `showWaveform`, `showTimer`, `showToolsRow`, `pausePosition` (`left` | `center` | `right`), `pauseSize` (`s` | `m` | `l`).
- **Style & presets:**
  - `presetId`: `standard` | `minimal` | `editor` | `one_hand` | `custom`
  - `surfaceStyle`: `card` | `glass` | `capsule`
  - `accentColor`: `theme` | `red` | `blue` | `emerald` | `violet` | `amber`

### 2. Live In-Modal Editor
- Triggered by monochrome vector `✎` button in top bar, or long-press on modal background (always available even if `showTopBar == false`).
- Entering edit mode pauses active recording (`VoiceRuntime.setPausedFromOverlay(true)`) without discarding dictated text or resetting the timer.
- Modal splits vertically into:
  1. **Live preview** of the panel redrawing immediately on every change; on the `Кнопки` tab, tapping any button selects it and reveals `[←] [→] [Заменить] [✕]`, while `[+]` appends from the action library.
  2. **3-tab editor dock** (`Кнопки`, `Блоки и размер`, `Стиль и пресеты`) inside a bounded `ScrollView`.
  3. **Footer:** `[Сброс]` (resets working draft to `standard`), `[Отмена]` (discards draft), `[✓ Сохранить]` (persists to `VoiceSettings` and returns to paused live panel).

### 3. Settings Fail-Safe Card & Backup
- In `VoiceSettingsActivity`, add compact card «Панель диктовки» with:
  - «Пресет панели» (4 presets choice dialog, shows active preset + style/accent summary)
  - «Сбросить к стандарту» (immediate reset + toast)
- Include `dictation_panel_config_json` in `VoiceSettingsBackup` JSON export/import (backwards-compatible with v1 JSON) and register `"gboard-asr.voice"` (`"gboard_voice_prefs"`) in `GboardPatchesBackupManager`.

## Left to Builder
Exact dp spacing, alpha/stroke constants for `card`/`glass`/`capsule` in light and dark themes, and inline language switcher layout inside the modal.
