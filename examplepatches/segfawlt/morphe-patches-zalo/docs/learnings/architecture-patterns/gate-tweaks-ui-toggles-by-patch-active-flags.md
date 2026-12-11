---
title: Gate Zalo Tweaks UI Toggles Behind Patch-Active Flags
category: architecture-patterns
module: extensions/extension/src/main/java/com/zing/zalo/patch/ZaloTweaksUI.java
tags: [zalo, companion-mode, ui, flags]
problem_type: design-decision
date: 2026-12-10
---

# Gate Zalo Tweaks UI Toggles Behind Patch-Active Flags

## Context

When stacking this bundle in Companion mode with Nezumi `v1.10.0`, disabling `Hide Media Box & Business Box` while keeping Nezumi's `Hide Media Box in Messages` / `Hide Business Box in Messages` left `Tùy chỉnh Zalo` rendering active-looking **ON** switches whose extension hooks were never wired into `MessagesListBuilder`. Meanwhile, Nezumi's `MessagesTab.isMediaBoxHidden` and `isBusinessBoxHidden` default to `false` in `NezumiPrefs`, so both boxes remained visible in Messages despite showing **ON** in `Zalo Tweaks`.

## Guidance

1. Expose a patch-time boolean stub (`is<Feature>PatchActive()`) returning `false` by default in `ZaloTweaks` / `ZaloOABlocker`.
2. Have each toggleable patch rewrite its corresponding `is<Feature>PatchActive()Z` body to `const/4 v0, 0x1; return v0` inside `execute`.
3. Guard section headers, dividers, and toggle rows in `ZaloTweaksUI` behind those flags (updating `showDivider` on preceding rows dynamically so no trailing hairline remains).
4. In Companion mode, prefer keeping this bundle's `Hide Media Box & Business Box` enabled and disabling Nezumi's box patches so `Tùy chỉnh Zalo` controls the active hooks directly.

## Why This Matters

Users can cleanly mix patches between bundles without encountering misleading dummy toggles, and inactive sections collapse cleanly instead of leaving orphaned dividers.

## When to Apply

Apply to any new patch whose feature adds switches or actions inside `ZaloTweaksUI` (such as `Block Official Accounts`, `Hide zStyle OA`, `Hide Media Box & Business Box`, and `Hide zBusiness in Me tab`).

## Examples

- `ZaloTweaks.isZStylePatchActive()`, `isMediaAndBizBoxPatchActive()`, `isZBusinessPatchActive()` wired in `HideMessagesBoxesPatch.kt` and `HideZBusinessPatch.kt` and read in `ZaloTweaksUI.java`.
- `ZaloOABlocker.isPatchActive()` wired in `BlockOfficialAccountsPatch.kt`.

## References

0
