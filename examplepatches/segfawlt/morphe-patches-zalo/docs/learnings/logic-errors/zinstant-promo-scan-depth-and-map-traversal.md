---
title: Compiled Zinstant Dynamic Templates Hide UI Text From Reflective Field Scans
category: logic-errors
module: extensions/extension/src/main/java/com/zing/zalo/patch/ZaloTweaks.java
tags: [zalo, zinstant, reflection, zstyle]
problem_type: logic-error
date: 2026-12-10
last_updated: 2026-12-10
---

# Compiled Zinstant Dynamic Templates Hide UI Text From Reflective Field Scans

## Problem

Reflectively walking `Lwyw;` / `Lmfw;` fields (even down to depth 5 with Base64 decoding and `Map`/`JSONObject` traversal) still left `"zStyle – Nổi bật trên Zalo"` (`Hình nền và nhạc cho cuộc gọi Zalo`) visible in the Me tab on live hardware.

## Symptoms

- User screenshot confirmed `"zStyle – Nổi bật trên Zalo"` rendered despite `Hide Me tab promo items` and reflective Zinstant string/Base64 token matching being active.
- Inspecting `Lh2q;->invokeSuspend` (`26.11.02`) showed `features@tabme@dynamicZinstants` populates `Lxyw.c` (`Lzyw.a` cache) with `Lwyw` -> `Lmfw` (`ZinstantData` `Lklw;` + `ZinstantAPIInfo` `Lplw;`), which hold numeric `zinstantdata_id` / CDN bundle metadata rather than human-readable `"zStyle"` UI text (which lives inside compiled binary Zinstant templates).

## What Didn't Work

1. Scanning `QUICK_ACTION` or dynamic `Lxyw.c` models reflectively for `"zstyle"` / `"nổi bật trên zalo"` strings or Base64 JSON text.
2. Filtering inside `Lxyw.c.iterator()` after `Lxyw.c.isEmpty()` already ran, which risked leaving an orphaned `Lzo7`/`Lyk7` section divider.

## Solution

Deleted the 240-line reflective promo scanner and replaced the `TabMeView.P6` dynamic section's `Lxyw.c.isEmpty()` check directly with `ZaloTweaks.isTabMeDynamicSectionEmpty(ArrayList<?> items)`:

```java
public static boolean isTabMeDynamicSectionEmpty(ArrayList<?> items) {
    return hideMeZStyle() || items == null || items.isEmpty();
}
```

## Why This Works

All core Me-tab entries (`PROFILE`, `QR_WALLET`, `SAVED_MESSAGE` = Cloud của tôi, `TOOL_STORAGE`, `ACCOUNT`, `PRIVACY`) are static `TabMeView` rows, whereas `"zStyle – Nổi bật trên Zalo"` is injected as a `features@tabme@dynamicZinstants` section (`Lzyw.a` -> `Lxyw.c`). Short-circuiting `isEmpty()` skips both the `LayoutZinstantTabMe` card and its surrounding section divider in one instruction (`BUILD SUCCESSFUL` + 3-way Morphe `--validate` + `dexlib2` verified; on-device reinstall pending user confirmation).

## Prevention

Never rely on reflective string scanning to identify compiled `Zinstant` cards; gate at the section-model container (`isEmpty()`) or Zinstant template ID/route if finer granularity is ever needed.

## References

0
