# Google Voice Patches for Morphe

Use Google Voice natively with **Morphe MicroG 8.0.2+** (`app.morphe.android.gms`), as your default phone app with an always-on 4-tier 911 emergency call override, automatic call recording, and Shizuku-assisted **Call Reliability** setup so incoming calls ring and record reliably without battery-draining polling loops.

## Add to Morphe Manager

Add this patch source: `https://github.com/deltaxsingh/Voice-Patches`

*(If the repository is set to private, download the `.mpp` bundle directly from the **Releases** tab and import it into Morphe Manager.)*

## Patches

| Patch | What it does |
| --- | --- |
| **GmsCore support** | Targets **Morphe MicroG 8** (`app.morphe.android.gms`, [morphe.software/microg](https://morphe.software/microg)) instead of Google Play Services so the re-signed app can sign in and receive FCM pushes. Removes legacy `app.revanced.*` metadata/queries, ties Firebase's cached push-token version to Morphe MicroG 8's `firstInstallTime` (Morphe PR #7036) so upgrading or reinstalling MicroG refreshes tokens immediately, guards Android 14+ `CallStyle` foreground-service crashes, optionally spoofs GNP/Chime headers if present, and prompts once per 24h if Morphe MicroG 8 is missing. Installs as `app.morphe.googlevoice` (configurable via `packageName`), next to the original. |
| **Patch settings** | Adds an in-app **Patch settings** screen (inside Voice **≡ → Settings** and via long-pressing the Voice app icon) with the **Call Reliability & Morphe MicroG 8 Health Dashboard**, **One-tap Call Reliability Setup (Shizuku)** (exempts both Patched Voice & Morphe MicroG 8, grants core call runtime permissions, clears Google Voice's *"Check your settings"* banner, applies Xiaomi HyperOS `10008`/`10021`/`MILLET`/`aurogon` exemptions, and cleans up old v1.0.15/16 Stock Voice mutes), zero-polling **Native Force-Stop Watchdog**, passive **Auto-reapply drifted exemptions on open**, **Revert all reliability exemptions**, **Clean up old v1.0.11 / MicroG 7 exemptions**, a Stock Voice co-install warning, test emergency number editor, live Call recording / Debug log switches, and **Grant all permissions (Shizuku)** with a live per-permission & AppOps audit (catching partial `PHONE`-group grants). |
| **Default phone app** | Lets Voice be selected in **Settings > Apps > Default apps > Phone app**, opens Voice when tapping phone numbers, provides a basic in-call UI for carrier calls, and overrides 911 / emergency numbers with an **always-on** 4-tier escalation chain so emergency calls never loop back into Voice. Option: `testEmergencyNumber` (blank by default) — can also be set or cleared live anytime in **Patch settings**. |
| **Call recording** | Automatically records incoming and outgoing Patched Voice calls (both sides) to `Recordings/Voice calls/` as `.m4a`, named with contact/number, timestamp, and direction. Works for Wi-Fi / mobile data VoIP calls (not carrier-routed calls) and can be toggled live in **Patch settings**. |
| **Debug log** *(off until enabled in Patch settings)* | Live-toggleable logcat & push capture to `Downloads/morphe-voice-logcat-<time>.txt`, starting with a runtime permission/AppOps snapshot header. When Shizuku is running and authorized (auto-upgrades from `own-uid` once Shizuku attaches after a cold start), captures unified logs across Voice, `MorpheReliability`, `MorpheMicroGSupport`, Morphe MicroG 8 GCM (`McsService`, `GmsGcmTrigger`), Voice/MicroG-scoped HyperOS freezer/autostart/system events (`BroadcastQueueInjector`, `GreezeManager`, `SwipeUpClean`, `ActivityManager`, `Telecom`, `PermissionManager`, `AppOps`), and full crash stack traces with OEM/GMS spam filtered. Starts OFF by default (`startEnabled = false`). |
| **Developer: Emergency tier controls** *(off by default)* | For developers/testers only. Unlocks master and per-tier (Tiers 1–3) switches inside **Patch settings** to test individual 911 fallback tiers. Leave off for normal daily use so all 4 emergency tiers stay hard-locked ON at all times. |

> **Removed in v1.0.17:** `Stock Voice relay` (replaced by native-first **Call Reliability** for Patched Voice + Morphe MicroG `8.0.2+` and the simplified **Native Watchdog** inside **Patch settings**). Earlier removed: `MicroG RE keep-alive` and `Incoming call fix` (`extensions/callfix/`). No periodic `AlarmManager` polling or `SYSTEM_ALERT_WINDOW` overlay prompts remain.

## Compatibility & Testing

- **Required GmsCore:** **Morphe MicroG 8.0.2+** (`app.morphe.android.gms`) — download from [MorpheApp/morphe-microg releases](https://github.com/MorpheApp/morphe-microg/releases/latest) (recommended: `8.0.2` or newer for `McsService` `remoteMessaging` foreground-service fix, Xiaomi HyperOS support, and Voice GMS services).
- **Target app:** Google Voice `2026.11.29.1036548152` and `2026.11.01.1014278023` (APKM from APKMirror, plus experimental universal target)
- **Tested on:** Xiaomi 17 (HyperOS / Android 17) & Samsung Galaxy Tab S8 (One UI / Android 16)

## Setting Up Native Call Reliability

1. Install **Morphe MicroG 8.0.2+** (`app.morphe.android.gms`) from [MorpheApp/morphe-microg releases](https://github.com/MorpheApp/morphe-microg/releases/latest) and sign in to your Google account.
2. Open **Patch settings** (Voice **≡ → Settings → Patch settings**, or long-press the Voice app icon).
3. With **Shizuku** running and authorized, tap **One-tap Call Reliability Setup (Shizuku)**. In one tap this:
   - Exempts **both** Patched Voice (`app.morphe.googlevoice`) and Morphe MicroG 8 (`app.morphe.android.gms`) from Doze, standby limits, hibernation, and permission auto-revoke; grants `POST_NOTIFICATIONS`, `WAKE_LOCK`, `START_FOREGROUND`, `USE_FULL_SCREEN_INTENT`, and `SCHEDULE_EXACT_ALARM`; and clears the *"Check your settings, you may not be receiving phone calls"* banner.
   - On **Xiaomi HyperOS**, also sets appops `10008` (Background Autostart) and `10021` (background pop-up windows) for both packages and surgically adds them to `MILLET_NO_RESTRICT_APP`, `com.miui.game.allowlist`, and `aurogon_enable` (`broadcastctrl`).
   - Reverts any leftover v1.0.15/16 Stock Voice mutes (`PLAY_AUDIO`, `VIBRATE`, `USE_FULL_SCREEN_INTENT`) and Notification Access listener.
   - Starts the zero-polling **Native Force-Stop Watchdog** (watches `am_proc_died` only: revives Patched Voice if `stopped=true` and Morphe MicroG 8 if stopped or its `:persistent` process dies).
   - Enables passive **Auto-reapply drifted exemptions on open** (zero background polling; checks only on app open or Shizuku reconnect).
4. **Device-specific checklist:**
   - **Xiaomi / HyperOS:** Confirm **Background autostart** is ON and **Battery** is **No restrictions** in App Info for both Patched Voice and Morphe MicroG 8, and lock Patched Voice in Recents.
   - **Samsung One UI:** Keep both Patched Voice and Morphe MicroG 8 out of **Sleeping / Deep sleeping apps** (**Settings → Battery → Background usage limits**) and set Battery to **Unrestricted**.
5. **Stock Google Voice:** Once native Patched Voice ringing is verified, sign out of or uninstall stock Google Voice so 100% of calls ring and record in Patched Voice.
6. **Full reversibility:** Tap **Revert all reliability exemptions** anytime to stop the watchdog, disable auto-reapply, restore all overridden Android/HyperOS settings for both packages, and leave all other apps untouched.

## Migrating from v1.0.11 / MicroG 7

1. Install **Morphe MicroG 8.0.2+** (`app.morphe.android.gms`) and sign in to your Google account.
2. Patch and install the updated Google Voice APK (it automatically clears legacy `app.revanced.*` metadata and invalidates cached Firebase push tokens tied to MicroG 7).
3. If you previously used `MicroG RE keep-alive` in v1.0.11, open **Patch settings** and tap **Clean up old v1.0.11 / MicroG 7 exemptions** (with Shizuku running) to revert old Doze, appops, standby-bucket, and Xiaomi HyperOS per-app whitelists for `app.revanced.android.gms` and old keys while preserving current exemptions.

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
- **Extensions & updates:** Maintained by **deltaxsingh** with **Google Gemini** (Morphe MicroG 8.0.2+ cutover + PR #7036 push-token invalidation, native-first **Call Reliability** setup with dual-package + HyperOS freezer/autostart exemptions and passive drift check, zero-polling **Native Force-Stop Watchdog**, `CallStyle` crash guard, auto-upgrading unified Shizuku Debug log capture, in-app **Patch settings** health dashboard & legacy v1.0.11 cleanup, always-on 4-tier 911 emergency call override + opt-in developer tier controls, zero-dependency Shizuku bridge, `app.morphe.googlevoice` package/log relabeling, and `2026.11.29.1036548152` support).
- Licensed under the **GNU General Public License v3.0** — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
