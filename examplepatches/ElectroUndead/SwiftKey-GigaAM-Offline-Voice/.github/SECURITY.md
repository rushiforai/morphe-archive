# Security Policy

## Scope

SwiftKey Reborn is an open-source Morphe patch suite. Official patch bundles (`.mpp`) are built from this repository and published only under [GitHub Releases](https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/releases).

## Privacy & Credentials

- Offline voice engines (`GigaAM v4`, `GigaAM-Dev`, `GigaAM Multilingual v2`, `TinyASR`, `GigaAM Ukrainian`) run 100% locally on device.
- Optional cloud ASR API keys (`Deepgram`, `Groq`, `ElevenLabs`) are stored privately in app `SharedPreferences` and are automatically excluded from ZIP backups (`ModBackup`).

## Reporting a Vulnerability

If you discover a security or privacy issue (e.g., ZIP traversal in backup/theme import, unintended data exposure, or unsafe IPC), please open a private security advisory via GitHub **Security -> Advisories -> Report a vulnerability** or contact the maintainer via [@swiftkey_reborn](https://t.me/swiftkey_reborn).
