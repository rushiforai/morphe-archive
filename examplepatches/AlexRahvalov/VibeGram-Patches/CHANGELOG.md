# Changelog

## 1.2.0 (2026-12-28)

### Added
- JSON settings export and import under VibeGram Settings -> About -> Backup, with an export choice dialog (Save to Download/Telegram/VibeGram/config or Share file via FileProvider cache), typed key allowlist validation, and live module reload.
- Actual Telegram version with mismatch warning, active module count, copy-on-tap patch version, Changelog/Repository links, and last backup timestamp in About.

## 1.1.0 (2026-12-27)

### Added
- Native chat-bubble Edit History screen showing previous message versions with centered date pills, corner timestamps, tap-to-copy, and Light/Dark/AMOLED theme support.
- Optional Keep alive in background foreground service toggle (off by default) and Background mode (battery) action under Edit History settings.

### Changed
- Shortened the message context menu item to "History" (placed before Delete) and simplified Edit History settings by removing the chat badge toggle and recent edits list.

### Fixed
- Darkened the cold-start splash screen and Theme.TMessages.Start resources (including values-night-v29) to true black #000000 when AMOLED theme is enabled.
- Hid avatar story rings and the Stories shelf by intercepting StoriesController.getStoryState, StoriesUtilities draw calls, and DialogsActivity shelf flags.
- Captured edit snapshots in MessagesStorage.putMessagesInternal, removed duplicate out-of-order entries, and stripped already-deleted (🗑) IDs before deleteMessages RPCs to prevent MESSAGE_ID_INVALID.

## 1.0.0 (2026-12-27)

### Added
- VibeGram Settings: native multi-level settings hub (Ghost Mode, Content, Appearance, About) with live EN/RU localization, patch version display, prefilled GitHub bug report, feature request link, safe technical diagnostics copy, and settings reset with confirmation dialog.
- AMOLED Theme: true-black (#000000) palette, dark cards, and pure-black chat wallpaper with a subtle neutral doodle pattern when a dark Telegram theme is active, with automatic light-theme protection.
- Ghost Mode (off by default): blocks read receipts, typing status, story views, and online status; cascades dependent toggles off and restores online status immediately when disabled; shows real last seen time in self profile; optional deferred sending (10s, 15s, or 30s delay picker shown when enabled) that keeps the account offline without leaving the chat.
- Ghost Mode Indicator: independent patch showing a live ghost indicator in Chats, Contacts, Settings, and self Profile without replacing custom emoji statuses (toggle under Appearance).
- Hide Sponsored Messages: hides channel sponsored messages, video ads, and feed ads with a live toggle under Content.
- Unlock Content Restrictions (off by default): optionally lifts copy/forward/save limits and screenshot locks in protected chats and channels while keeping the Passcode lock screen and Secret Chats protected.
- Hide Stories (off by default): optionally hides the Stories bar in Chats and avatar story rings under Content.
- Anti-Delete (off by default): keeps deleted messages (yours and others') in non-secret chats and channels using a separate bounded database, marks them with a trash icon, and adds a clear-log action with confirmation under Content.
- Edit History (off by default): records local versions of edited messages in non-secret chats and channels, marks them with a pencil icon, adds an Edit history item to the message context menu with a chronological version dialog, and adds a recent-edits viewer and clear-history action under Content.
- Custom API Credentials (optional, off by default): supports supplying custom api_id and api_hash locally as patcher options without embedding secrets.
