# VibeGram Patches

An independently developed, modular Morphe patch suite for Telegram Android (`org.telegram.messenger`, verified target `13.4.6`, build `74211`).

> [!WARNING]
> **Telegram API Terms of Service & Account Risk**
> Features that suppress read receipts, online presence, or sponsored messages may conflict with Telegram's Terms of Service or API usage policies. Potential consequences include account limitations or `api_id` revocation. Review Telegram's terms and use these patches at your own risk.

## Included patches

| Patch | Bundle default | Toggle default | Summary |
|---|---|---|---|
| **VibeGram Settings** | On | — | Multi-level native settings hub (*Ghost Mode*, *Content*, *Appearance*, *About*) with live EN/RU localization, patch version, prefilled GitHub bug report, safe diagnostics copy, and live settings reset with confirmation dialog. |
| **AMOLED Theme** | On | On | True-black (`#000000`) AMOLED palette, `#0E0E0E` OLED cards, and pure-black chat wallpaper with a subtle neutral doodle pattern whenever a dark Telegram theme is active. |
| **Ghost Mode** | On | Off | Blocks outgoing read receipts, typing status, story views, and online status; pushes offline on enable and immediately restores online on disable; displays real last seen time in self profile; supports deferred sending (`10 / 15 / 30s`). |
| **Ghost Mode Indicator** | On | On *(when Ghost Mode is on)* | Independent patch adding a live `👻` indicator in Chats (`Telegram 👻`), Contacts, Settings, and self Profile without replacing custom emoji statuses. |
| **Hide Sponsored Messages** | On | On | Hides channel sponsored messages, video ads, and feed ads with a live toggle under *VibeGram Settings → Content*. |
| **Unlock Content Restrictions** | On | Off | Optionally removes `noforwards` copy/save limits and `FLAG_SECURE` screenshot locks in protected chats and channels while keeping Telegram's Passcode lock screen and Secret Chats protected. |
| **Hide Stories** | On | Off | Optionally hides the Stories shelf in Chats and avatar story rings under *VibeGram Settings → Content*. |
| **Anti-Delete** | On | Off | Optionally keeps deleted messages (yours and others') in non-secret chats and channels and marks them with a `🗑` indicator in the message bubble. |
| **Edit History** | On | Off | Optionally records local edit history for messages in non-secret chats and channels, marks edited messages with a `✎` indicator, and lets you browse saved versions. |
| **Custom API Credentials** | Off | — | Supplies custom `api_id` and `api_hash` locally as patcher options without embedding secrets in the bundle. |
| **VibeGram Build Check** | Off | — | Metadata-only no-op patch used to verify `.mpp` packaging. |

See [docs/CONTEXT.md](docs/CONTEXT.md) for verified readiness levels, [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for technical details, and [docs/VERSIONING.md](docs/VERSIONING.md) for the [SemVer 2.0.0](https://semver.org/) versioning policy.

## Installation (Morphe Manager)

1. Obtain an unmodified Telegram Android **`13.4.6` (build `74211`)** APK.
2. In **Morphe Manager → Settings → Sources**, add a remote source:
   - **Stable channel (`main`):**
     - Manifest URL: `https://raw.githubusercontent.com/AlexRahvalov/VibeGram-Patches/main/patches-bundle.json`
     - Repository URL: `https://github.com/AlexRahvalov/VibeGram-Patches`
   - **Pre-release channel (`dev`):** enable *Pre-release patches* and use:
     - Manifest URL: `https://raw.githubusercontent.com/AlexRahvalov/VibeGram-Patches/dev/patches-bundle.json`
     - Repository branch URL: `https://github.com/AlexRahvalov/VibeGram-Patches/tree/dev`
3. Refresh sources, select the Telegram `13.4.6 (74211)` APK, verify the desired patches (7 enabled by default), patch, and install.
4. Open **Telegram → Settings → VibeGram Settings** to configure toggles.

## Rollback

- **Disable a setting without repatching:** toggle the feature off in *VibeGram Settings*, or use *VibeGram Settings → About → Reset VibeGram settings*.
- **Remove a single patch:** repatch the original `13.4.6 (74211)` APK in Morphe Manager with that patch unchecked and install over the patched app.
- **Return to stock Telegram:** uninstall the patched build and install the official Telegram Android package from Google Play or telegram.org (standard re-signed APKs use a different signing key from official Telegram).

## Known limitations

- **Exact target build:** patches rely on verified DEX signatures for Telegram Android **`13.4.6` (build `74211`)**. Other versions or builds are untested and may fail patching cleanly.
- **Ghost Mode & already-opened chats:** messages opened locally while Ghost Mode is enabled remain unread on the server; disabling Ghost Mode restores normal read receipts for subsequent activity and immediately pushes online status.
- **Deferred Send scope:** intentionally skipped in Saved Messages, Secret Chats, bots, and manually scheduled messages. Offline queuing and media albums depend on Telegram's native scheduled-message queue.
- **Custom API Credentials:** verified at APK-patching level only; live login flow with custom credentials has not been separately tested.

## Project layout & CI

- `patches/` — Kotlin Morphe patch definitions.
- `extensions/` — Android extension (`extensions/extension.mpe`) and R8 keep rules (`extensions/proguard-rules.pro`).
- `stubs/telegram-api/` — compile-only stubs for Telegram `13.4.6 (74211)` (never packaged into `.mpe`).
- `scripts/verify_mpp.py` — automated `.mpp` integrity verifier (version, DEX classes, 0 stub leaks, 0 class collisions, `patches-list.json` generation).
- `.github/workflows/build-mpp.yml` — CI build, integrity verification, SHA-256 checksum, and artifact upload.
- `.github/workflows/release.yml` — two-job least-privilege SemVer release pipeline (`dev` builds only from `dev`, `stable` builds only from `main`, atomic draft release publication, automatic `main -> dev` sync).

Builds and tests run only in GitHub Actions. Do not run Gradle, `javac`, JUnit, or Android SDK locally.

## License

GNU General Public License, version 3.0 only (`GPL-3.0-only`). See [LICENSE](LICENSE). Third-party dependencies and external components may carry their own licenses.
