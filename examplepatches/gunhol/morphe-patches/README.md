# Gunhol Patches

A small personal collection of Android patches for use with **Morphe Manager**.
Focused changes, exact app versions, and no injected third-party mod code.

[Latest release](https://github.com/gunhol/morphe-patches/releases/latest) ·
[Changelog](CHANGELOG.md) · [License](LICENSE)

## Patches

**4 patches · 4 apps · stable channel**

| App | Supported version | Patch | Android |
| --- | --- | --- | --- |
| **bergfex/Ski** | `4.13.0` · code `358`, `4.20.0` · code `468`, `4.21.4` · code `481` | Local Pro access | 10+ · API 29 |
| **Drops: Language Learning Games** | `39.18` · code `110391800`, `39.23` · code `110392301` | Local premium access, no ads | 8.0+ · API 26 |
| **Moneta** | `1.4.0` · code `179178627`, `1.4.1` · code `179645989` | Local Plus access, license-check removal | 10+ · API 29 |
| **Slopes: Ski & Snowboard** | `2026.16` · code `2821`, `2026.19` · code `3662` | Local premium access | 8.0+ · API 26 |

### bergfex/Ski

- Package: `com.bergfex.mobile.android`.
- Patch: **Unlock premium** — selects the app's local Subscription Pro status.
- The existing upgrade notice in settings is deliberately left unchanged.
- [Technical notes](docs/bergfex-4.13.0-development.md) ·
  [4.20.0 notes](docs/bergfex-4.20.0-development.md) ·
  [4.21.4 notes](docs/bergfex-4.21.4-development.md).

### Drops

- Package: `com.languagedrops.drops.international`.
- Patch: **Drops premium without ads** — enables local premium/word-collection
  gates and skips ad loading through the app's own switches.
- Device confirmation: recognized premium status, golden Drop indicator, and no
  Premium purchase tab. Includes the Manager asset-persistence fix.
- [Technical notes](docs/drops-39.18-development.md) ·
  [39.23 notes](docs/drops-39.23-development.md).

### Moneta

- Package: `currency.converter.moneta`.
- Patches: **Unlock Plus** — forces the app's local premium views (cached
  flag, live subject publication, premium load result) — and its internal
  PairIP license-check removal dependency.
- Purchases, restore, and server account state are unchanged. Device
  confirmation: Plus features unlocked (full asset catalog, camera price
  scanning) on a re-signed install. Arm64 merged-universal input required.
- Ported from hooman's 1.2.2 patches. [Technical notes](docs/moneta-1.4.0-development.md) ·
  [1.4.1 notes](docs/moneta-1.4.1-development.md).

### Slopes

- Package: `com.consumedbycode.slopes`.
- Patch: **Unlock premium** — forces the app's local pass-status gates
  (perpetual expiration instant, active-pass and has-any-pass checks).
- Device confirmation: premium status recognized on 2026.19. Server-synced
  features may still require a real entitlement.
- [Technical notes](docs/slopes-2026.19-development.md).

Only the listed builds are supported. Drops 39.0 was a comparison reference;
bergfex 4.7.1 is no longer a target. Parcels was dropped: its 4.0.0 rewrite
gates tracking behind a server-verified Play Integrity attestation, which a
re-signed install cannot pass.

## Use With Morphe Manager

1. Add this repository as a remote patch source:
   `https://github.com/gunhol/morphe-patches`.
2. Refresh the source, select a clean supported APK or bundle, and enable the
   named patch before patching.
3. Install the output using your existing Manager signing key. Do not uninstall
   an existing app or clear its data merely to resolve a signing conflict.

**Stable:** the default `main` source. No prerelease setting is needed for the
apps listed here. **Experimental:** future test builds remain on `dev` and require
prerelease support to be enabled.

APKs and signing keys are not distributed with these patch releases. Supply your
own clean inputs; do not patch the third-party mod used as a comparison reference.

## Limits And Troubleshooting

- A local feature unlock is **not a purchase or server-side subscription**.
  Remotely enforced features can still require a real entitlement.
- A remaining purchase label does not establish whether a patch applied. Check
  the selected patch, detailed Manager log, and actual output when diagnosing.
- Re-signing can prevent updating an official installation in place. Preserve
  your application data and signing key.
- When reporting a problem, include the app version/code, source release,
  APK/bundle type, and relevant patch log. Redact credentials and account details.

## Project

- [`patches/`](patches/src/main/kotlin/app) — Kotlin patch implementations.
- [`scripts/`](scripts) — local regression checks.
- [`docs/`](docs) — app-specific development notes and historical investigations.
- [`AGENTS.md`](AGENTS.md) — contributor/agent instructions, builds, validation,
  and release maintenance.

Based on the official Morphe patches template. Not affiliated with Morphe or the
application vendors. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
