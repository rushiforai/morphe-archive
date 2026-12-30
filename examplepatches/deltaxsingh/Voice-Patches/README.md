# Google Voice Patches for Morphe

Use Google Voice with **Morphe MicroG 8** (`app.morphe.android.gms`), as your default phone app with an always-on 4-tier 911 emergency call override, automatic call recording, and a zero-polling **Stock Voice relay** that piggybacks on stock Google Voice so incoming calls and notifications never miss.

## Add to Morphe Manager

Add this patch source: `https://github.com/deltaxsingh/Voice-Patches`

*(If the repository is set to private, download the `.mpp` bundle directly from the **Releases** tab and import it into Morphe Manager.)*

## Patches

| Patch | What it does |
| --- | --- |
| **GmsCore support** | Targets **Morphe MicroG 8** (`app.morphe.android.gms`, [morphe.software/microg](https://morphe.software/microg)) instead of Google Play Services so the re-signed app can sign in and receive FCM pushes. Removes legacy `app.revanced.*` metadata/queries, ties Firebase's cached push-token version to Morphe MicroG 8's `firstInstallTime` (Morphe PR #7036) so upgrading or reinstalling MicroG refreshes tokens immediately, optionally spoofs GNP/Chime headers if present, and prompts once per 24h if Morphe MicroG 8 is missing. Installs as `app.morphe.googlevoice` (configurable via `packageName`), next to the original. |
| **Stock Voice relay** *(default: on)* | Replaces legacy MicroG polling and overlay wake hacks with a zero-polling `NotificationListenerService` relay piggybacking on stock Google Voice (`com.google.android.apps.googlevoice`). Auto-activates whenever stock Voice is installed and Notification Access is granted. On an incoming call, it hides stock Voice immediately, wakes Patched Voice + nudges Morphe MicroG 8 so Patched Voice rings natively (preserving **Call recording**), and falls back after a configurable delay (**default 2s**; `Instant 0s / 1s / 2s / 3s`) to a looping `CallStyle` notification + full-screen lockscreen UI forwarding Answer/Decline to stock Voice. Texts, voicemails, and missed calls are mirrored at `0ms` as Patched Voice notifications and automatically removed if Patched Voice posts a native match. |
| **Patch settings** | Adds an in-app **Patch settings** screen (inside Voice **≡ → Settings** and via long-pressing the Voice app icon) with the **Stock Voice Relay & Morphe MicroG 8 Health Card**, fallback delay picker, opt-in strict Shizuku audio mute, one-tap Shizuku Relay setup, **Restore Stock Voice defaults**, **Clean up old v1.0.11 / MicroG 7 exemptions**, test emergency number editor, live Call recording / Debug log switches, and permission status checks. |
| **Default phone app** | Lets Voice be selected in **Settings > Apps > Default apps > Phone app**, opens Voice when tapping phone numbers, provides a basic in-call UI for carrier calls, and overrides 911 / emergency numbers with an **always-on** 4-tier escalation chain so emergency calls never loop back into Voice. Option: `testEmergencyNumber` (blank by default) — can also be set or cleared live anytime in **Patch settings**. |
| **Call recording** | Automatically records incoming and outgoing Patched Voice calls (both sides) to `Recordings/Voice calls/` as `.m4a`, named with contact/number, timestamp, and direction. Works for Wi-Fi / mobile data VoIP calls (not carrier-routed calls or calls answered via the Stock Voice fallback) and can be toggled live in **Patch settings**. |
| **Debug log** *(off until enabled in Patch settings)* | Live-toggleable logcat & push capture to `Downloads/morphe-voice-logcat-<time>.txt`. When Shizuku is running and authorized, captures unified logs across Voice, `MorpheStockRelay`, `MorpheMicroGSupport`, and Morphe MicroG 8 GCM (`Morphe`, `GmsGcm`, `googlevoice`, `VoipConnection`, `FirebaseMessaging`, `CallForeground`); otherwise falls back cleanly to own-UID logcat. Starts OFF by default (`startEnabled = false`). |
| **Developer: Emergency tier controls** *(off by default)* | For developers/testers only. Unlocks master and per-tier (Tiers 1–3) switches inside **Patch settings** to test individual 911 fallback tiers. Leave off for normal daily use so all 4 emergency tiers stay hard-locked ON at all times. |

> **Removed in this release:** `MicroG RE keep-alive` and `Incoming call fix` (`extensions/callfix/`). No periodic `AlarmManager` polling or `SYSTEM_ALERT_WINDOW` overlay prompts remain.

## Compatibility & Testing

- **Required GmsCore:** **Morphe MicroG 8** (`app.morphe.android.gms`) — download from [https://morphe.software/microg](https://morphe.software/microg)
- **Target app:** Google Voice `2026.11.29.1036548152` and `2026.11.01.1014278023` (APKM from APKMirror, plus experimental universal target)
- **Tested on:** Xiaomi 17, Android 17 *(original upstream patches also tested on Galaxy S25, Android 17)*

## Migrating from v1.0.11 / MicroG 7

1. Install **Morphe MicroG 8** (`app.morphe.android.gms`) from [https://morphe.software/microg](https://morphe.software/microg) and sign in to your Google account.
2. Patch and install the updated Google Voice APK (it automatically clears legacy `app.revanced.*` metadata and invalidates cached Firebase push tokens tied to MicroG 7).
3. If you previously used `MicroG RE keep-alive` in v1.0.11, open **Patch settings** and tap **Clean up old v1.0.11 / MicroG 7 exemptions** (with Shizuku running) to revert old Doze, appops, standby-bucket, and Xiaomi HyperOS per-app whitelists for `app.revanced.android.gms` and `app.morphe.googlevoice` only.

## Setting Up Stock Voice Relay

1. Keep **stock Google Voice** (`com.google.android.apps.googlevoice`) installed and signed in alongside patched **Voice**.
2. Open **Patch settings** (Voice **≡ → Settings → Patch settings**, or long-press the Voice app icon):
   - Tap **One-tap Shizuku Relay setup** *(if Shizuku is running & authorized)* to grant Notification Access and apply safe `USE_FULL_SCREEN_INTENT` rules (`ignore` on stock Voice, `allow` on patched Voice) — or grant Notification Access manually when prompted.
   - Tap **Stock Voice channels** and set stock Google Voice's incoming call, text, and voicemail notification channels to **Silent**. This safe-by-default silencing works across reboots even before Shizuku starts.
   - *(Optional)* Enable **Strict Shizuku audio/vibration mute** if you also want `PLAY_AUDIO` and `VIBRATE` set to `ignore` on stock Voice (automatically restored to `allow` right before answering a fallback call and re-muted when the call ends).
   - Tap **Test Relay call UI** to preview the lockscreen `CallStyle` ringtone and full-screen incoming call screen.
3. Choose your **Fallback wait before Stock Voice ring** (`Instant 0s`, `1s`, `2s` default, or `3s`). Leaving it at `2s` gives Patched Voice + Morphe MicroG 8 a quick head start so answered calls stay inside Patched Voice with Call recording whenever possible, while guaranteeing zero missed calls via stock Voice's live Answer/Decline actions.
4. To undo Stock Voice appops and Notification Access anytime, tap **Restore Stock Voice defaults** in **Patch settings**.

## How the 911 Emergency Call Override Works

When Google Voice is set as the default phone app (`ROLE_DIALER`), its built-in emergency handoff fires `ACTION_DIAL` (`tel:911`), which Android would otherwise loop straight back into Voice. **Default phone app** intercepts emergency numbers at both Google Voice's internal emergency handler and `EmergencyDialActivity` (leaving `voicedialer.mpe` untouched) and runs a 4-tier escalation chain with a 4-second re-entrancy loop guard:

1. **Tier 1 — Native `TelecomManager.placeCall()`:** Places the emergency call directly over the cellular radio using Voice's `ROLE_DIALER` status and `CALL_PHONE` permission (no Shizuku or root needed).
2. **Tier 2 — Shizuku `CALL_PRIVILEGED` / `CALL_EMERGENCY`:** If Tier 1 fails or loops back and Shizuku is running & authorized, places the call directly via a zero-dependency Shizuku binder client.
3. **Tier 3 — Guarded Shizuku 5× Power-Button Emergency SOS:** If Tier 2 fails, triggers Android's 5× power-key Emergency SOS — strictly disabled for custom test numbers and only runs for real emergency numbers when `emergency_gesture_enabled` is confirmed enabled (`1`).
4. **Tier 4 — Preloaded Stock Phone / Emergency Dialer:** Always works without Shizuku (even after a reboot) by launching the preloaded OEM Phone or Emergency dialer pre-filled with the number while explicitly excluding both patched and stock Google Voice.

## Safely Testing the 911 Override

Do **not** test with real `911`. Test safely in either of two ways:

- **In-app via Patch settings (recommended — no repatching or ADB needed):** Open **Patch settings**, enter a safe non-emergency phone number under **Test emergency number**, and tap **Save test number**. Dial that number in Voice, then check **Last attempt** right in **Patch settings** (or toggle **Debug log capture** on for full logs) to confirm which tier handled it. Tier 3 (5× power SOS) is strictly blocked for custom test numbers. Tap **Clear** when done.
- **Testing individual tiers (developers/testers only):** Enable the off-by-default **Developer: Emergency tier controls** patch in Morphe Manager to unlock per-tier toggles (Tiers 1–3) inside **Patch settings**. Leave that patch off for normal daily use so all 4 tiers stay hard-locked ON.
- **With ADB:** Register a temporary test emergency number with `adb shell cmd phone emergency-number-test-mode -a <number>` and clear it afterward with `adb shell cmd phone emergency-number-test-mode -c`.

## Credits & License

- **Original project & idea:** Based on [gvoice-patches](https://github.com/abegumbo-ui/gvoice-patches) by **[abegumbo-ui](https://github.com/abegumbo-ui)**, who created the original Google Voice Morphe patches (`GmsCore support`, `Incoming call fix`, `Default phone app`, `Call recording`, and `Debug log`).
- **Extensions & updates:** Maintained by **deltaxsingh** with **Google Gemini** (Morphe MicroG 8 cutover + PR #7036 push-token invalidation, zero-polling **Stock Voice relay** with `CallStyle` fallback & 0ms mirroring, unified Shizuku Debug log capture, in-app **Patch settings** health card & legacy v1.0.11 cleanup, always-on 4-tier 911 emergency call override + opt-in developer tier controls, zero-dependency Shizuku bridge, `app.morphe.googlevoice` package/log relabeling, and `2026.11.29.1036548152` support).
- Licensed under the **GNU General Public License v3.0** — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
