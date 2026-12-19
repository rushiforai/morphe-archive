# Google Voice Patches for Morphe

Use Google Voice without Google Play Services sign-in problems, as your default phone app with an always-on 4-tier 911 emergency call override, automatic call recording, and Shizuku-assisted MicroG RE keep-alive for aggressive OEM ROMs like Xiaomi HyperOS.

## Add to Morphe Manager

Add this patch source: `https://github.com/deltaxsingh/Voice-Patches`

*(If the repository is set to private, download the `.mpp` bundle directly from the **Releases** tab and import it into Morphe Manager.)*

## Patches

| Patch | What it does |
| --- | --- |
| **Patch settings** | Adds an in-app **Patch settings** screen (inside Voice **≡ → Settings** and via long-pressing the Voice app icon) to set or clear a test emergency number, manage **MicroG RE keep-alive** (including a one-tap **Disable & revert all exemptions** rollback), live-toggle Incoming call fix / Call recording / Debug log with automatic permission checks, and inspect system status without repatching. |
| **GmsCore support** | Uses MicroG RE (install it from Morphe Manager) instead of Google Play Services so the re-signed app can sign in and receive FCM push notifications/calls. Installs as `app.morphe.googlevoice` (configurable via `packageName`), next to the original. |
| **Incoming call fix** | Makes incoming calls ring over MicroG RE by briefly displaying an invisible overlay when a call push arrives so Android allows Voice's foreground call service to start. Prompts for **Appear on top** (and **Notifications** on Android 13+) and can be toggled live in **Patch settings**. |
| **MicroG RE keep-alive** | Uses Shizuku (when running and authorized) to apply strictly **per-app** Doze, background (`RUN_IN_BACKGROUND` / `RUN_ANY_IN_BACKGROUND`), wakelock, foreground-service, and active standby-bucket exemptions to MicroG RE (`app.revanced.android.gms`) and Voice (`app.morphe.googlevoice`) only, appends only those two packages to Xiaomi HyperOS's per-app memory-freeze/network/low-latency whitelists (without affecting other apps), and periodically nudges MicroG RE's Cloud Messaging (`McsService`) so incoming call notifications stay reliable. Options: `heartbeatIntervalMinutes` (default `3`, range `1–60`) and `applyHyperOsWhitelist` (default `true`) — both adjustable live in **Patch settings**, plus a full **Disable & revert all exemptions** button to undo every OS/HyperOS exemption for battery testing. |
| **Default phone app** | Lets Voice be selected in **Settings > Apps > Default apps > Phone app**, opens Voice when tapping phone numbers, provides a basic in-call UI for carrier calls, and overrides 911 / emergency numbers with an **always-on** 4-tier escalation chain so emergency calls never loop back into Voice. Option: `testEmergencyNumber` (blank by default) — can also be set or cleared live anytime in **Patch settings**. |
| **Call recording** | Automatically records incoming and outgoing Voice calls (both sides) to `Recordings/Voice calls/` as `.m4a`, named with contact/number, timestamp, and direction. Works for Wi-Fi / mobile data VoIP calls (not carrier-routed calls) and can be toggled live in **Patch settings**. |
| **Debug log** *(off until enabled in Patch settings)* | Live-toggleable logcat & push capture to `Downloads/morphe-voice-logcat-<time>.txt` (tags: `MorpheVoiceLog`, `MorpheCallWake`, `MorpheCallRecorder`, `MorpheEmergency*`, `MorpheMicroGKeepAlive`). Included by default with `startEnabled = false` so it writes nothing until you flip it on inside **Patch settings**. |
| **Developer: Emergency tier controls** *(off by default)* | For developers/testers only. Unlocks master and per-tier (Tiers 1–3) switches inside **Patch settings** to test individual 911 fallback tiers. Leave off for normal daily use so all 4 emergency tiers stay hard-locked ON at all times. |

## Compatibility & Testing

- **Target app:** Google Voice `2026.11.29.1036548152` and `2026.11.01.1014278023` (APKM from APKMirror)
- **Tested on:** Xiaomi 17, Android 17 *(original upstream patches also tested on Galaxy S25, Android 17)*

## How the 911 Emergency Call Override Works

When Google Voice is set as the default phone app (`ROLE_DIALER`), its built-in emergency handoff fires `ACTION_DIAL` (`tel:911`), which Android would otherwise loop straight back into Voice. **Default phone app** intercepts emergency numbers at both Google Voice's internal emergency handler and `EmergencyDialActivity` (leaving `voicedialer.mpe` untouched) and runs a 4-tier escalation chain with a 4-second re-entrancy loop guard:

1. **Tier 1 — Native `TelecomManager.placeCall()`:** Places the emergency call directly over the cellular radio using Voice's `ROLE_DIALER` status and `CALL_PHONE` permission (no Shizuku or root needed).
2. **Tier 2 — Shizuku `CALL_PRIVILEGED` / `CALL_EMERGENCY`:** If Tier 1 fails or loops back and Shizuku is running & authorized, places the call directly via a zero-dependency Shizuku binder client.
3. **Tier 3 — Guarded Shizuku 5× Power-Button Emergency SOS:** If Tier 2 fails, triggers Android's 5× power-key Emergency SOS — strictly disabled for custom test numbers and only runs for real emergency numbers when `emergency_gesture_enabled` is confirmed enabled (`1`).
4. **Tier 4 — Preloaded Stock Phone / Emergency Dialer:** Always works without Shizuku (even after a reboot) by launching the preloaded OEM Phone or Emergency dialer pre-filled with the number while explicitly excluding both patched and stock Google Voice.

## After Installing

1. In **MicroG RE settings**, turn on **Cloud Messaging** and shorten the heartbeat interval (**Cloud Messaging > ⋮ > Advanced**) to **60–120 seconds** on both Wi-Fi and mobile data.
2. Open patched **Voice**, sign in, and allow **Appear on top** and **Phone (`CALL_PHONE`)** permissions when prompted.
3. Set patched **Voice** as the default phone app (**Settings > Apps > Default apps > Phone app**) so direct Tier 1 emergency call placement works.
4. *(Recommended, especially on Xiaomi HyperOS)* Start **Shizuku** and approve the Shizuku prompt when Voice launches — this enables both **MicroG RE keep-alive** (strictly scoped to MicroG RE and patched Voice) and the Shizuku 911 fallbacks.
5. Set battery saver to **No restrictions / Unrestricted** (and enable **Autostart** / **Display pop-up windows while running in the background** on HyperOS) for both patched Voice and MicroG RE.

## Safely Testing the 911 Override

Do **not** test with real `911`. Test safely in either of two ways:

- **In-app via Patch settings (recommended — no repatching or ADB needed):** Open **Patch settings** (Voice **≡ → Settings → Patch settings**, or long-press the Voice icon on your home screen), enter a safe non-emergency phone number under **Test emergency number**, and tap **Save test number**. Dial that number in Voice, then check **Last attempt** right in **Patch settings** (or toggle **Debug log capture** on for full logs) to confirm which tier handled it. Tier 3 (5× power SOS) is strictly blocked for custom test numbers. Tap **Clear** when done.
- **Testing individual tiers (developers/testers only):** Enable the off-by-default **Developer: Emergency tier controls** patch in Morphe Manager to unlock per-tier toggles (Tiers 1–3) inside **Patch settings**. Leave that patch off for normal daily use so all 4 tiers stay hard-locked ON.
- **With ADB:** Register a temporary test emergency number with `adb shell cmd phone emergency-number-test-mode -a <number>` and clear it afterward with `adb shell cmd phone emergency-number-test-mode -c`.

## Credits & License

- **Original project & idea:** Based on [gvoice-patches](https://github.com/abegumbo-ui/gvoice-patches) by **[abegumbo-ui](https://github.com/abegumbo-ui)**, who created the original Google Voice Morphe patches (`GmsCore support`, `Incoming call fix`, `Default phone app`, `Call recording`, and `Debug log`).
- **Extensions & updates:** Maintained by **deltaxsingh** with **Google Gemini** (in-app **Patch settings** menu with live toggles and test-number editor, always-on 4-tier 911 emergency call override + opt-in developer tier controls, zero-dependency Shizuku bridge, strictly per-app `MicroG RE keep-alive` watchdog + full exemption revert for HyperOS/aggressive OEM ROMs, MicroG RE FCM `REGISTRATION` push fix, `app.morphe.googlevoice` package/log relabeling, and `2026.11.29.1036548152` support).
- Licensed under the **GNU General Public License v3.0** — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
