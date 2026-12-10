# Streak & nudge silencer

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`classes2.dex`) + Hermes HBC v96 (`getAvailableNotificationSettings`, `getStreakConfig`) + `LocketNudgeSilencer`

## Mechanism

1. **Unlock Built-In Notification Settings (`getAvailableNotificationSettings`):** Exposes Locket's hidden server-synced `NotificationPreferencesSheet` in Settings (`new_moments`, `memory_moments`, `rollcall_prompt`, `new_rollcall_posts`, `daily_reminder`).
2. **Live Daily Reminder Silencer (`DailyReminderModule.scheduleReminders` + `DailyReminderWorker.doWork`):** Cancels queued `'locket_daily_reminder_notification'` WorkManager jobs, resolves `Promise(null)`, and returns `ListenableWorker.Result.success()` without posting when `silenceDailyReminders` is active.
3. **Live Rollcall Prompt Silencer (`NotificationHandler.onMessageReceived`):** Inspects `RemoteMessage.getData().get("type")` and drops only `"rollcall-prompt"` / `"rollcall_prompt"` (and `"daily_reminder"` / `"streak-reminder"`). Friends' Rollcall posts/comments/reactions (`rollcall-post`, `rollcall-comment`, `rollcall-reaction`, `rollcall-comment-like`), moments, DMs, and group chats are never filtered.
4. **Optional Hide Streak UI Counters (`getStreakConfig`):** When `hideStreakCountersUi` is enabled, disables `enabled` / `enableStreakRecord` and raises display thresholds to `999999`, hiding `StatsFooter` and calendar streak flames.

## Options

- **`silenceDailyReminders`** (`Boolean`, default: `true`): Blocks local daily streak reminders live.
- **`silenceRollcallPrompts`** (`Boolean`, default: `true`): Drops weekly Rollcall prompt nudges live without muting friends' posts.
- **`hideStreakCountersUi`** (`Boolean`, default: `false`): Hides streak counters in UI (`Restart` to apply).

## Notes

- Enabled by default (`default: true`), toggleable in **Akira Patches** (`Live` for notification silencing, `Restart` for UI counter hiding).
