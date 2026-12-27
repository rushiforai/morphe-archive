# Security Policy

## Supported Versions

Only the latest stable release (`main`, currently `v0.0.14` for Discord `359.24 - Stable`) and active `dev` pre-releases receive fixes.

## Reporting a Vulnerability

If you discover a security issue in Bettercord patches, extensions, or signing scripts (such as accidental token leakage, unsafe intent handling, or bundle-signing flaws), please **do not** open a public issue with exploit details.

Instead, report it privately via **GitHub Security Advisories** (`Security → Advisories → Report a vulnerability` on this repository). Include:

- Affected Bettercord version and Discord APK version
- Steps to reproduce or affected file/hook
- Potential impact

## User Safety Reminders

- Never paste Discord tokens, passwords, keystores, or private messages into public issues or Discussions.
- Verify bundle signatures against [`morphe-signing.pub`](morphe-signing.pub) (`MorpheSig1` Ed25519).
