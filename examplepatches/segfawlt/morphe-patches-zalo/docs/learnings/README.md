# Learnings Index

Indexed catalog of durable lessons captured by the `compound` skill. Check entries with relevant
tags before non-trivial work.

## platform-issues/

- [Interleaved ADRP and ADD Break Consecutive AArch64 Scans](./platform-issues/aarch64-interleaved-adrp-add-pattern-scan.md) — Scan a 1–4 instruction window between `ADRP` and `ADD` when locating `"java/lang/System"` in `libnative_utils.so`. `#aarch64 #native #pattern-scan`
- [UIAutomator Null Character Crash on Live Messages Tab](./platform-issues/uiautomator-null-char-crash-on-live-chat-list.md) — Fall back to filtered `dumpsys activity top` on `Tin nhắn` when Android `KXmlSerializer` chokes on `U+0`. `#android #uiautomator #testing`

## logic-errors/

- [Morphe Fingerprint Filters Enforce Exact Bytecode Order](./logic-errors/morphe-fingerprint-filter-order-and-messages-boxes.md) — Order `BizBox` before `MediaBox` after `3`/`4` literals in `Lleg;->D` filters. `#morphe #fingerprint #messages`

## architecture-patterns/

- [Clamp Piggybacked Seen Flag on Delivery Acknowledgements](./architecture-patterns/zalo-piggybacked-delivery-ack-seen-clamp.md) — Guard `Lkqv;->e` (`SeenAckFingerprint`) alongside `xbn.d`/`xbn.i` to close the delivery-ACK seen leak without touching message delete. `#privacy #seen-status #socket`

## Pending Terms

- `SeenAck`: Socket-layer acknowledgement dispatcher (`Lkqv;->e` on 26.11.02) sending both pure read receipts (`0x6b`/`0xcb`) and delivery ACKs carrying a piggybacked `seen` boolean.

## Promote Candidates

Lessons referenced 3+ times. Promotion is a user decision.
