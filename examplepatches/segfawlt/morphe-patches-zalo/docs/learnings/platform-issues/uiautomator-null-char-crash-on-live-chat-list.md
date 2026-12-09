---
title: UIAutomator Null Character Crash on Live Messages Tab
category: platform-issues
tags: [android, uiautomator, testing]
problem_type: bug-fix
date: 2026-12-02
---

# UIAutomator Null Character Crash on Live Messages Tab

## Problem

Running `adb shell uiautomator dump /sdcard/z_ui.xml` while Zalo (`com.zing.zalo`) sits on the live `Tin nhắn` chat list aborts with exit code `137` and produces an empty 0-byte file.

## Symptoms

`AccessibilityNodeInfoDumper.dumpNodeRec` throws `IllegalArgumentException: Illegal character (U+0)` inside Android's `KXmlSerializer` because live chat list nodes contain null characters, whereas Settings (`SettingV2View`) and `"Tùy chỉnh Zalo"` dialogs dump cleanly.

## What Didn't Work

Retrying `uiautomator dump` repeatedly on `Tin nhắn` without switching screens or changing inspection method.

## Solution

Use filtered `adb shell dumpsys activity top` View Hierarchy output on `Tin nhắn` to verify widget structure (`sliding_tabs` children and `ActionBarMenu` child bounds/positions), while keeping `uiautomator dump` for Settings (`Cá nhân` -> gear -> `SettingV2View`) and the `"Tùy chỉnh Zalo"` dialog. Note explicitly if `content-desc` on `Tin nhắn` remains unverified when `dumpsys activity top` omits it.

## Why This Works

`dumpsys activity top` serializes Android View objects directly rather than running `AccessibilityNodeInfo` through XML serialization (`KXmlSerializer`), bypassing the `U+0` crash while exposing view IDs, class names, visibility, and pixel bounds safely without printing private chat text.

## Prevention

For ADB UI verification scripts on messaging apps, check `SettingV2View`/dialogs with `uiautomator dump` and fall back to filtered `dumpsys activity top` view hierarchy on main chat-list screens rather than crashing on third-party message content.

## References

0
