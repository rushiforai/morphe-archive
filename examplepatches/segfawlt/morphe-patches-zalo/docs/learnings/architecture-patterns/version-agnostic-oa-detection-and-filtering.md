---
title: Version-Agnostic Official Account Detection and Dual-Mode Filtering
category: architecture-patterns
module: extensions/extension/src/main/java/com/zing/zalo/patch/ZaloOABlocker.java
tags: [zalo, official-accounts, fingerprinting, context-menu]
problem_type: design-decision
date: 2026-12-10
---

# Version-Agnostic Official Account Detection and Dual-Mode Filtering

## Context

Zalo rotates obfuscated class and method names across adjacent releases (`26.11.01` vs `26.11.02`): the `ContactProfile` Official Account bitflag `(t1 & 1) == 1` moves from `B2()Z` (`26.11.01`) to `D2()Z` (`26.11.02`), `ProfileManager`'s cached lookup moves from `Lhuj;->l` to `Lu0k;->l`, and `ConversationContextMenuView` swaps menu model/item classes (`Lpup;`/`Ll7j;`/`Lo7j;`/`Lc76;` vs `La3q;`/`Lvdj;`/`Lydj;`/`Lka6;`). Hardcoding obfuscated symbols breaks across versions and prevents companion stacking cleanly.

## Guidance

Resolve every obfuscated OA signal dynamically at patch time and drive filtering through version-stable hooks into `ZaloOABlocker`:

1. **Structural OA Flag & Profile Cache:** Match the unique non-static, non-private `()Z` method on `ContactProfile` matching `iget ContactProfile->t1:I; const/4 1; and-int/2addr; if-ne`, and locate `ProfileManager` via `"ProfileManager: getConversationProfile ownerId invalid"` to wire its `(String)ContactProfile` static lookup.
2. **Exact Notification Signature & Trailing Space:** Match `ChatNotificationEntry` using exact strings `"checkShowNotificationInternal ignore noti: "` (note the required trailing space) and `"Skip noti for msg ("`, and assert non-static non-wide parameters within `6..15` registers before calling `ZaloOABlocker.shouldSuppressNotification`.
3. **Mandatory Hard Exclusions (My Cloud & Groups):** Always exclude empty/null UIDs, `group_*`, self UID, and `"68386082"` (Truyền File / My Cloud) before checking OA status or recording discovered OAs, so `"Hide all OAs except allowlist"` mode never hides My Cloud.
4. **Scoped Long-Press Context Menu Hook:** Inject into `ConversationContextMenuView` (`PopoverView` builder `W6` and dismiss dispatcher `r5`), guard runtime calls with `menuView.getClass().getName().endsWith("TabMsgContextMenuView")` so `CloudMediaThreadListContextMenuView` is untouched, and branch handled custom menu IDs directly to `r5`'s `if-eqz` dismiss target (`G4` cleanup) so stock `e0` never executes.

## Why This Matters

- Allows one patch bundle to pass validation on both `26.11.01` (standalone and companion-stacked with Nezumi) and `26.11.02` without version-specific branches.
- Protects My Cloud (`68386082`) and cloud media context menus from collateral hiding when users enable global allowlist filtering.

## When to Apply

Apply whenever hooking Zalo Official Account classification, incoming chat notification suppression, or `ConversationContextMenuView` extensions across multiple Zalo versions.

## Examples

- Verified in `BlockOfficialAccountsPatch.kt` (`oaFlagMethod`, `profileManagerGetConversationFingerprint`, `chatNotificationEntryFingerprint`, `ConversationContextMenuView` `W6`/`r5`) and `ZaloOABlocker.java` (`isExcludedUid`, `detectOfficialAndRecord`, `maybeAddContextMenuItem`, `handleContextMenuClick`).
- Pairs cleanly on `MessagesListBuilder.a` with [Morphe Fingerprint Filters Enforce Exact Bytecode Order](../logic-errors/morphe-fingerprint-filter-order-and-messages-boxes.md).

## References

0
