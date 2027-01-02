# Dynamic Dictation Panel Editor Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a live in-modal hybrid dictation panel editor with presets, custom rows, block/size controls, styles/accents, settings fail-safe card, and backup integration in Gboard ASR `beta`.

**Architecture:** Isolate pure-Java layout/preset/JSON state in `VoicePanelConfig`, visual styling and monochrome vector icons in `VoicePanelTheme`, and the 3-tab live editor UI in `VoicePanelEditorController`, while refactoring `VoiceDictationOverlay` to render dynamically from `VoicePanelConfig` and wiring new editor/language actions in `VoiceRuntime` plus backup hooks in `VoiceSettingsBackup` and `GboardPatchesBackupManager`.

**Tech Stack:** Java 17 (Android SDK 26+ Views, `org.json`), JUnit 4 + Robolectric (existing Gradle test suites), Morphe patch builder (`:patches:buildAndroid`), ADB live UI test on Redmi.

**Spec:** `docs/superpowers/specs/2026-12-29-voice-panel-editor-design.md`

## Global Constraints
- Local branch `beta` only; no GitHub push, no release bump, no Yandex Disk upload.
- `extensions/voice` has zero compile dependency on `extensions/extension`.
- Monochrome vector icons on all custom buttons; `RippleDrawable` + haptic tap feedback on every button.
- `row1`: `0..6` actions; `row2`: `1..6` actions (never empty).
- Compact spacebar push-to-talk overlay stays untouched.

## Review Focus
- Corrupted/truncated/unknown-enum JSON in `dictation_panel_config_json` must fall back cleanly to valid defaults without throwing.
- Attempting to remove the last button from `row2` must be rejected (and empty `row2` from JSON must sanitize to `["done"]`) so users cannot lock themselves out.
- Hiding `showTopBar` must still allow entering live edit mode via long-press on the modal background and resetting via `VoiceSettingsActivity`.
- Tapping `Отмена` in edit mode must discard all draft edits and restore the exact previously saved config; tapping `Сброс` then `Отмена` must not overwrite persisted prefs.
- Entering edit mode while recording must pause recording without dropping dictated modal preview text or throwing when `InputConnection` is null; old v1 `VoiceSettingsBackup` JSON without panel config must still import cleanly.

---

### Task 1: Pure-Java `VoicePanelConfig` Model, Presets & Unit Tests

**Files:**
- Create: `extensions/voice/src/main/java/dev/electroundead/gboardvoice/VoicePanelConfig.java`
- Test: `extensions/voice/src/test/java/dev/electroundead/gboardvoice/VoicePanelConfigTest.java`

**Interfaces:**
- Produces: `VoicePanelConfig` (constants `ACTION_*`, `PRESET_*`, `HEIGHT_*`, `PAUSE_POS_*`, `PAUSE_SIZE_*`, `SURFACE_*`, `ACCENT_*`; `ActionMeta`; `defaultConfig()`, `fromPreset(String)`, `fromJson(String)`, `toJson()`, `copy()`, `moveAction(int, int, int)`, `replaceAction(int, int, String)`, `removeAction(int, int)`, `addAction(int, String)`, `canAddAction(int, String)`, `describeSummary()`).

- [ ] **Step 1:** Write failing `VoicePanelConfigTest` covering defaults, all 4 presets, JSON round-trip, corrupted/unknown-field fallback, row add/move/replace/remove boundaries (`row1` 0..6, `row2` 1..6 lockout guard), duplicate action guard within a row, and `presetId` switching to `custom` on mutation.
- [ ] **Step 2:** Run `.\gradlew.bat :extensions:voice:test --tests "*VoicePanelConfigTest"` -> verify FAIL.
- [ ] **Step 3:** Implement `VoicePanelConfig.java` with pure Java + `org.json`.
- [ ] **Step 4:** Re-run `VoicePanelConfigTest` -> verify PASS.

### Task 2: `VoiceSettings`, `VoiceSettingsBackup` & `GboardPatchesBackupManager` Integration

**Files:**
- Modify: `extensions/voice/src/main/java/dev/electroundead/gboardvoice/VoiceSettings.java`
- Modify: `extensions/voice/src/main/java/dev/electroundead/gboardvoice/VoiceSettingsBackup.java`
- Test: `extensions/voice/src/test/java/dev/electroundead/gboardvoice/VoiceSettingsBackupTest.java`
- Modify: `extensions/extension/src/main/java/dev/jason/gboardpatches/extension/backuprestore/GboardPatchesBackupManager.java`
- Modify: `extensions/extension/src/test/java/dev/jason/gboardpatches/extension/backuprestore/GboardPatchesBackupManagerTest.java`

**Interfaces:**
- Consumes: `VoicePanelConfig.fromJson(String)`, `VoicePanelConfig.toJson()`.
- Produces: `VoiceSettings.KEY_PANEL_CONFIG`, `VoiceSettings.getPanelConfig(Context)`, `VoiceSettings.setPanelConfig(Context, VoicePanelConfig)`, `VoiceSettings.resetPanelConfig(Context)`; pure-Java `VoiceSettingsBackup.mergePanelConfigIntoJson` / `VoiceSettingsBackup.extractPanelConfigFromJson` helpers; `"gboard-asr.voice"` backup module in `GboardPatchesBackupManager`.

- [ ] **Step 1:** Write failing tests in `VoiceSettingsBackupTest` (panel config JSON export/import + v1 backward compatibility) and update `GboardPatchesBackupManagerTest` for 15 modules including `"gboard-asr.voice"` round-trip.
- [ ] **Step 2:** Implement `VoiceSettings` panel getters/setters, `VoiceSettingsBackup` panel config serialization, and `"gboard-asr.voice"` module in `GboardPatchesBackupManager`.
- [ ] **Step 3:** Run `:extensions:voice:test` and `:extensions:extension:test --tests "*Backup*"` -> verify PASS.

### Task 3: New Overlay Actions in `VoiceRuntime`

**Files:**
- Modify: `extensions/voice/src/main/java/dev/electroundead/gboardvoice/VoiceRuntime.java`

**Interfaces:**
- Produces: `setPausedFromOverlay(boolean)`, `pasteFromOverlay()`, `insertPunctuationFromOverlay(String)`, `sendEditorActionFromOverlay()`, `setLanguageFromOverlay(String)`, `getLanguageChoicesForOverlay(Context)`, `getCurrentLanguageCodeForOverlay(Context)`.

- [ ] **Step 1:** Implement the new static overlay helpers cleanly in `VoiceRuntime.java`, handling both direct-editor and modal-preview modes safely when `InputConnection` or `ClipboardManager` is null/empty.
- [ ] **Step 2:** Verify compilation via `.\gradlew.bat :extensions:voice:compileReleaseJavaWithJavac`.

### Task 4: `VoicePanelTheme`, `VoicePanelEditorController` & Dynamic `VoiceDictationOverlay`

**Files:**
- Create: `extensions/voice/src/main/java/dev/electroundead/gboardvoice/VoicePanelTheme.java`
- Create: `extensions/voice/src/main/java/dev/electroundead/gboardvoice/VoicePanelEditorController.java`
- Modify: `extensions/voice/src/main/java/dev/electroundead/gboardvoice/VoiceDictationOverlay.java`

**Interfaces:**
- Consumes: `VoicePanelConfig`, `VoiceSettings.getPanelConfig/setPanelConfig`, `VoiceRuntime.*FromOverlay`.
- Produces: Dynamic `VoiceDictationOverlay` rendering all 15 actions, 3 height presets, toggleable blocks, pause position/size, 3 surface styles, 6 accent colors, inline language switcher, monochrome vector `✎` + long-press fallback, and live 3-tab editor (`Кнопки`, `Блоки и размер`, `Стиль и пресеты`) with `[Сброс] [Отмена] [✓ Сохранить]`.

- [ ] **Step 1:** Implement `VoicePanelTheme.java` (palette resolver, `RippleDrawable` pill/oval drawables, monochrome `Canvas` vector icons).
- [ ] **Step 2:** Implement `VoicePanelEditorController.java` (3 tabs, live selection bar `[←] [→] [Заменить] [✕]`, action library picker, block/size/pause/style/accent/preset controls, footer `[Сброс] [Отмена] [✓ Сохранить]`).
- [ ] **Step 3:** Refactor `VoiceDictationOverlay.java` to render live and preview panels from `VoicePanelConfig`, preserve compact push-to-talk overlay, keep session state across edit-mode transitions, and wire `✎` + background long-press.

### Task 5: Fail-Safe Card in `VoiceSettingsActivity` & Full Test Verification

**Files:**
- Modify: `extensions/voice/src/main/java/dev/electroundead/gboardvoice/VoiceSettingsActivity.java`

- [ ] **Step 1:** Add «Панель диктовки» card (preset choice dialog + reset to default button + live summary label refreshed in `onResume` and after JSON import).
- [ ] **Step 2:** Run full Gradle test suites (`:extensions:voice:test`, `:extensions:extension:test`, `:patches:test`, `:patches:buildAndroid`).

### Task 6: Local Beta APK Build & Live On-Device UI Verification (Redmi)

- [ ] **Step 1:** Build local beta clone APK (`versionCode 176125240`) with `scripts/build-apk.ps1` into temp/local output.
- [ ] **Step 2:** Install on Redmi (`192.168.10.124:43257`), verify active IME & package version.
- [ ] **Step 3:** Live UI verification with screenshots & interactive taps:
  - Open dictation modal -> verify monochrome `✎`, pause button, tools bar, bottom bar, nav-bar padding.
  - Tap `✎` -> verify recording pauses, live preview + 3 tabs appear.
  - Tab 1 (`Кнопки`): select button, shift `←`/`→`, add button via `+` (e.g. `Вставить` / `Язык`), delete button.
  - Tab 2 (`Блоки и размер`): toggle height, pause position/size, hide top bar -> verify live preview redraws.
  - Tab 3 (`Стиль и пресеты`): switch presets (`Минимализм`, `Редактор`, `Одна рука`), surface styles (`Жидкое стекло`, `Капсула`), accents (`Изумруд`, `Фиолетовый`) -> save -> verify persisted on live dictation panel & across reopen.
  - Verify background long-press opens editor even when top bar is hidden.
  - Open `Gboard ASR Patches` -> verify «Панель диктовки» card -> pick preset -> tap «Сбросить к стандарту» -> return to dictation modal and confirm reset took effect.
  - Check `adb logcat -b crash` is completely clean and remove all temporary screenshots/artifacts & stop Gradle daemons.
