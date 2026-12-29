# Episode: Vogelkop v1.7.0 runtime checks (2026-12-28)

## Context

- Confirm the merged v1.7.0 candidate against v1.6.1 before promotion.

## What happened

- Reproduced the download extension, catalog and host checks. Verified six disposable APK signatures and compared Stable 103 DEX and resource payloads.
- Modal guests booted without recoverable terminal app results. GitHub disabled starting or creating a Codespace.

## Outcome / handoff

- [Test evidence and recovery steps](../../../docs/v1.7.0-testing.md). Resume on a four-core Codespace. Collect patched GX and Stable startup, page callbacks, restart and crash evidence.
- No release, signing identity or Actions change.
