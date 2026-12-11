# Learnings Index

Indexed catalog of durable lessons captured by the `compound` skill. Check entries with relevant
tags before non-trivial work.

## build-errors/

- [Stacked Nezumi Builds Run NativeSignaturePatch via dependsOn Under Exclusive Mode](./build-errors/stacked-nezumi-native-signature-dependency-collision.md) — Omit local `Bypass native signature check` when stacking with `nezumi-patches-1.10.0.mpp`, because Nezumi patches auto-run `Native signature fix` on `libnative_utils.so@0x2a3f4` via `dependsOn`. `#morphe #nezumi #companion-mode #native`

## platform-issues/

- [Interleaved ADRP and ADD Break Consecutive AArch64 Scans](./platform-issues/aarch64-interleaved-adrp-add-pattern-scan.md) — Scan a 1–4 instruction window between `ADRP` and `ADD` when locating `"java/lang/System"` in `libnative_utils.so`. `#aarch64 #native #pattern-scan`
- [UIAutomator Null Character Crash on Live Messages Tab](./platform-issues/uiautomator-null-char-crash-on-live-chat-list.md) — Fall back to filtered `dumpsys activity top` on `Tin nhắn` when Android `KXmlSerializer` chokes on `U+0`. `#android #uiautomator #testing`
- [Detect Zalo In-App Theme via ListItemSetting Instead of System Night Mode](./platform-issues/zalo-in-app-theme-detection-via-list-item.md) — Probe `ListItemSetting` title text luminance instead of `UI_MODE_NIGHT_MASK` so extension dialogs match Zalo's live theme. `#zalo #android #dark-mode #ui`

## logic-errors/

- [Morphe Fingerprint Filters Enforce Exact Bytecode Order](./logic-errors/morphe-fingerprint-filter-order-and-messages-boxes.md) — Order `BizBox` before `MediaBox` after `3`/`4` literals in `Lleg;->D` filters. `#morphe #fingerprint #messages`
- [Morphe addFreeRegisters Clones MutableMethod and Invalidates Pre-Captured Labels](./logic-errors/morphe-add-free-registers-clone-invalidates-labels.md) — Unpack `(clonedMethod, added)` before resolving `ExternalLabel` targets or `added`-offset insertion points. `#morphe #bytecode #registers #external-label`
- [Compiled Zinstant Dynamic Templates Hide UI Text From Reflective Field Scans](./logic-errors/zinstant-promo-scan-depth-and-map-traversal.md) — Gate dynamic Zinstant sections at `Lxyw.c.isEmpty()` instead of reflectively scanning binary templates for display text. `#zalo #zinstant #reflection #zstyle`

## architecture-patterns/

- [Clamp Piggybacked Seen Flag on Delivery Acknowledgements](./architecture-patterns/zalo-piggybacked-delivery-ack-seen-clamp.md) — Guard `Lkqv;->e` (`SeenAckFingerprint`) alongside `xbn.d`/`xbn.i` to close the delivery-ACK seen leak without touching message delete. `#privacy #seen-status #socket`
- [Version-Agnostic Official Account Detection and Dual-Mode Filtering](./architecture-patterns/version-agnostic-oa-detection-and-filtering.md) — Dynamically resolve `t1 & 1`, `ProfileManager`, exact `ignore noti: ` string, `TabMsgContextMenuView` hooks, and always exclude My Cloud `68386082`. `#zalo #official-accounts #fingerprinting #context-menu`
- [Gate Zalo Tweaks UI Toggles Behind Patch-Active Flags](./architecture-patterns/gate-tweaks-ui-toggles-by-patch-active-flags.md) — Wire `is*PatchActive()` stubs at patch time and prefer our Media/Biz Box patch in companion mode to avoid dead switches. `#zalo #companion-mode #ui #flags`
- [Filter TabMeView Static Items and Gate Dynamic Section isEmpty](./architecture-patterns/tab-me-item-key-filtering-before-divider-cleanup.md) — Filter static `TabMeView.P6` `add(Object)Z` keys, short-circuit `Lxyw.c.isEmpty()`, and latch `TabMeView.i7()Z` (`features@tabme@fullzins@enable`) to fall back from `TabMeZinstantView` to native `RecyclerView`. `#zalo #tabme #zbusiness #zcloud #zstyle #bytecode`

## Pending Terms

- `SeenAck`: Socket-layer acknowledgement dispatcher (`Lkqv;->e` on 26.11.02) sending both pure read receipts (`0x6b`/`0xcb`) and delivery ACKs carrying a piggybacked `seen` boolean.

## Promote Candidates

Lessons referenced 3+ times. Promotion is a user decision.
