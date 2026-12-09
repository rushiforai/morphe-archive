# Global In-App Support & Diagnostics Center (`Aurora X0R v3.5`)

Every one of the **15 patched applications** in KazeXor Patches (including **CapCut X0R**) ships an identical, privacy-preserving, **53-language & 4-RTL-aware** **Smart Support & Diagnostics Center** accessible directly from the top-level Aurora Settings Hub and About modal.

## Verified Support Channels (`AuroraSupportConfig.java`)
- **GitHub Issues (Bug Reports & Feature Requests)**: `https://github.com/k4z3x0r/kazexor-patches/issues` (new issue composer at `/issues/new`, zero embedded GitHub tokens or credentials).
- **GitHub Project & Releases**: `https://github.com/k4z3x0r/kazexor-patches`
- **Direct Developer Email**: `nguyenngocanhtuwork@gmail.com` via Android `Intent.ACTION_SENDTO` (`mailto:`) with structured subjects:
  - `[Patch Bug Report] <App> (<Version>) — <Summary>`
  - `[Feature Request] <App> (<Version>) — <Summary>`
  - `[Translation Issue] <App> (<Version>) — <Summary>`
- **Telegram Support**: Intentionally unconfigured (`TELEGRAM_SUPPORT_URL = ""`) because no public official Telegram group, channel, handle, or bot is published in this repository. The UI truthfully renders *"No official Telegram channel configured in this build"* and **never** fabricates placeholder links.

## User Workflows & Fallbacks
1. **Report a Bug / Request a Feature**:
   - 13 localized issue categories (`App crash`, `Startup failure`, `Login or account issue`, `Feature not working`, `Patch conflict`, `Performance or lag`, `Settings issue`, `Translation or RTL issue`, `Android compatibility`, `UI or animation glitch`, `Install or clone issue`, `Update or version issue`, `Other`).
   - Explicit **Public GitHub Visibility Warning** displayed before submission.
   - Live **Editable Diagnostic Preview** synced with 3 independent user opt-in toggles (`App/Device metadata`, `Patch count & non-sensitive flags`, `Redacted last error excerpt`).
2. **Safe URL-Length Fallback**:
   - GitHub issue URLs are capped at `3,800` chars (`AuroraSupportConfig.MAX_GITHUB_URL_LENGTH`).
   - Longer reports automatically copy the full sanitized Markdown to the clipboard (marked `EXTRA_IS_SENSITIVE` on Android 13+) and open the pre-titled GitHub new-issue page with an explicit user toast.
3. **Zero Silent Email / Clean No-Client Fallback**:
   - Email reports always open the user's own email composer for explicit review — never transmitted silently in the background.
   - If no email client or browser is installed, the recipient/link and sanitized report are copied safely to the clipboard with a clear notification.

## 3. Smart Diagnostics, Crash Recovery & Export (`AuroraDiagnosticReport.java` v3.5)
- **Persistent Redacted Error History Ring (20 entries):** Records fatal/non-fatal errors after passing every line through $O(N)$ `AuroraRedactor`.
- **Previous-Session Crash Recovery:** Chained `UncaughtExceptionHandler` + outlined API 30+ `Api30ExitReasons` (`ApplicationExitInfo`) surfaces a previous-crash recovery banner on next launch without risking verification errors on Android 7–10.
- **Multi-Format Export & Deletion:** Supports structured **TXT**, **JSON**, and **ZIP** export (with explicit Android 18 `FLAG_GRANT_READ_URI_PERMISSION` compliance), plus 1-tap **Delete All Saved Diagnostic Reports** and **Safe Recovery Mode** toggle (`KEY_SAFE_RECOVERY`), plus interactive built-in Troubleshooting Guide.

## Automated Verification (`scripts/support_center_gate.py --strict`)
CI enforces exact endpoint integrity, zero fabricated Telegram links, full 16-category redactor coverage, and **15/15** app wiring (`CapCut`, `Chess`, `Discord`, `Facebook`, `Instagram`, `Locket`, `Maps`, `Messenger`, `Netflix`, `Photos`, `SoundCloud`, `Spotify`, `Threads`, `Tinder`, `Zalo`).
