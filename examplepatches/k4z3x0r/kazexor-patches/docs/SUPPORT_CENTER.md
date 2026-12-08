# Global In-App Support & Feedback Center (`Aurora X0R v3.0`)

Every one of the **14 patched applications** in KazeXor Patches ships an identical, privacy-preserving, 38-language & RTL-aware **In-App Support & Feedback Center** accessible directly from the top-level Aurora Settings Hub and About modal.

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

## Automated Verification (`scripts/support_center_gate.py --strict`)
CI enforces exact endpoint integrity, zero fabricated Telegram links, full 16-category redactor coverage, and 14/14 app wiring (`Chess`, `Discord`, `Facebook`, `Instagram`, `Locket`, `Maps`, `Messenger`, `Netflix`, `Photos`, `SoundCloud`, `Spotify`, `Threads`, `Tinder`, `Zalo`).
