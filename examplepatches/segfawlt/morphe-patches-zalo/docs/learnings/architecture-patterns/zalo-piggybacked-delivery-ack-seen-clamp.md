---
title: Clamp Piggybacked Seen Flag on Delivery Acknowledgements
category: architecture-patterns
module: patches/src/main/kotlin/io/github/segfawlt/zalo/patches/privacy/HideSeenStatusPatch.kt
tags: [privacy, seen-status, socket]
problem_type: design-decision
date: 2026-12-02
---

# Clamp Piggybacked Seen Flag on Delivery Acknowledgements

## Context

Blocking only `xbn.d(pc)` and `xbn.i(ArrayList, boolean)` (`sendSeenToServer`) stops standalone read receipts and cleans offline `seenmessagestatus_v2` SQLite rows, preventing retroactive flushes when toggling Hide my Seen off. However, comparing against `Nezumi-2711/morphe-patches` and tracing Zalo `26.11.02` smali (`a84` -> `n8n` -> `cfg` -> `Lkqv;->e`) revealed a second socket path.

## Guidance

Combine two complementary layers without hooking the message-delete method (`Lkqv;->c` on `26.11.02` / `Ltgv;->c` on `26.11.01`, which corrupts message deletions):
1. Keep upstream `xbn.d` and `xbn.i` gates (`sendSeenToServerFingerprint`) to drop dedicated seen jobs and mark `seenmessagestatus_v2` rows processed immediately.
2. Prepend a clamp at index `0` of `SeenAckFingerprint` (`Lkqv;->e(List, Z, I, I, Callback)V`) that clears `p2 = 0` whenever `p2 != 0` and `ZaloTweaks.hideMySeen()` is enabled.

## Why This Matters

Delivery acknowledgements (`0x66`/`0xca`/`0x2781`/`0x27e5`) piggyback a `seen` boolean (`p2`) directly through `Lkqv;->e`, bypassing `xbn`. Without the `Lkqv;->e` clamp, delivery ACKs still leak read state; conversely, without `xbn.d`/`xbn.i`, offline queued rows accumulate in `seenmessagestatus_v2`.

## When to Apply

Apply to any privacy toggle blocking Zalo outgoing receipts: verify both the persistence queue (`xbn`) and the socket ACK multiplexer (`Lkqv;->e`), never mutating the neighboring `10309/205/10305/118` deletion method.

## Examples

See [HideSeenStatusPatch.kt](../../patches/src/main/kotlin/io/github/segfawlt/zalo/patches/privacy/HideSeenStatusPatch.kt) Gates 1, 2, and 4 (`seenAckFingerprint`).

## References

0
