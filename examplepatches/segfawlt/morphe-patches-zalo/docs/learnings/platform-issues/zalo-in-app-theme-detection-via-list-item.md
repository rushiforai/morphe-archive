---
title: Detect Zalo In-App Theme via ListItemSetting Instead of System Night Mode
category: platform-issues
module: extensions/extension/src/main/java/com/zing/zalo/patch/ZaloTweaksUI.java
tags: [zalo, android, dark-mode, ui]
problem_type: logic-error
date: 2026-12-10
---

# Detect Zalo In-App Theme via ListItemSetting Instead of System Night Mode

## Problem

Custom extension dialogs (`ZaloTweaksUI`, `ZaloOABlockerUI`, `ZaloUpdateDialog`, `ZaloRestartTracker`) rendered dark backgrounds and light text while Zalo's own `ListItemSetting` rows remained white when Android system dark mode was enabled alongside Zalo's in-app Light theme.

## Symptoms

- `ZaloTweaksUI.isDarkMode(ctx)` checked `Configuration.uiMode & Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES`.
- Zalo maintains its own in-app theme preference (`SettingDarkModeView`) independently of Android's system night-mode flag, causing mixed light/dark surfaces inside the same settings screen.

## What Didn't Work

Relying on `Configuration.uiMode` or duplicating hardcoded colors without reading Zalo's active theme state.

## Solution

Probe Zalo's own `ListItemSetting` widget dynamically in `ZaloTweaksUI.isDarkMode(Context)` and derive all extension dialogs from a shared `ThemePalette`:

```java
ListItemSetting probe = new ListItemSetting(ctx);
probe.onFinishInflate();
TextView tv = findFirstTextView(probe);
if (tv != null) {
    int c = tv.getCurrentTextColor();
    float lum = (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) / 255f;
    return lum > 0.55f;
}
```

Fall back to `UI_MODE_NIGHT_MASK` only if `ListItemSetting` lookup fails. Also apply `styleSystemBars` on fullscreen dialogs so status/navigation bar icons match the resolved light/dark background.

## Why This Works

`ListItemSetting` resolves Zalo's active in-app theme resources during `onFinishInflate()` without requiring obfuscated `SettingDarkModeView` fingerprints. Light-mode title text has low luminance (`< 0.55`), while dark-mode title text has high luminance (`> 0.55`), keeping custom headers, dividers, and popups aligned with native rows even if the user toggles Zalo's theme without restarting.

## Prevention

Never use `Configuration.uiMode` alone to style injected Zalo views or dialogs; always resolve through `ZaloTweaksUI.ThemePalette.of(ctx)`.

## References

0
