# Gmail Feedback Update #02 — Triage, Root Causes & Verified Fixes (2026-12-14)

## 1. `[ZALO-NEW-06]` P1 HIGH — Call Confirmation `WindowManager$BadTokenException` in Chat Bubbles (`FIXED`)
- **Root Cause:** `ZaloUi.confirm(Context, ...)` passed the raw `Context` straight to `new Dialog(context)` + `dialog.show()` without unwrapping `Activity` or falling back to `ZaloEnv.topActivity(context)`. In Chat Bubbles (non-Activity/detached token), `Dialog.show()` threw `BadTokenException`, and `CallConfirmation.interceptChatAction(...)` caught it and returned `false` (allowing the call to proceed unconfirmed).
- **Fix:**
  - `extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/ZaloUi.java`: Unwrap `Activity` and fall back to `ZaloEnv.topActivity(context)` before creating `Dialog`; catch `BadTokenException`/`IllegalStateException` and return `null` safely.
  - `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/CallConfirmation.java`: Added duplicate-dialog guard (`activeDialogRef`); if `ZaloUi.confirm(...)` returns `null`, block the unconfirmed call (`return true`) and show a localized `Toast` instructing the user to open the full chat window.

## 2. `[ZALO-NEW-07]` P2 UI — Extra Blank Space in Timeline Below `Quan tâm | Khác` (`FIXED`)
- **Root Cause:** In `LiquidGlassNav.computeFullBleedScrollerPaddingTop(...)`, when a scroller started at `pagerTop` beneath an already-shifted native tab header (`pageHeaderBottom > pagerTop + actionBarOverlap`), `safeOrig + actionBarOverlap` double-counted top padding; and `padTopToClear(...)` discarded `state[0]` when `current != state[1]` across tab switches, causing repeated padding accumulation.
- **Fix:** `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/LiquidGlassNav.java`: Use `Math.max(safeOrig, clearanceFromScrollerTop)` when `pageHeaderBottom > pagerTop + actionBarOverlap`, and preserve `state[0]` whenever `current >= state[0] + topOverlap`.

## 3. `[ZALO-NEW-08]` P1 — Call Confirmation in Contacts Tab (`TRACKED / BACKLOG`)
- **Status:** Zalo's Contacts tab classes in `26.12.01` are R8-obfuscated; requires dedicated clean-room DEX fingerprint analysis of the Contacts tab call dispatcher (avoiding hardcoded `LX/*` pins per `AGENTS.md`). Tracked for dedicated fingerprint pass.

## 4. `[MAP-NEW-01]` P1 HIGH — Google Maps Aurora Missing X0R Settings Hub (`FIXED`)
- **Root Cause:** `MapsActivity` is a single-Activity app hosting Settings inside a Fragment/Sheet, so `isLikelySettingsScreen(activity, "settings", "preference")` never matched while `FLOATING_PILL` defaulted to `false`.
- **Fix:** `extensions/maps/src/main/java/app/zaxor/extension/maps/MapsX0RRuntime.java`: Added visible Settings header detection (`Settings`/`Cài đặt`/`Nastavení`/`Preferences`/`Navigation settings`) inside `MapsActivity` + 650ms post-resume re-check + 1-time discovery `Toast` on first launch when `FLOATING_PILL == false`.

## 5. `[MSG-NEW-02]` P1 HIGH — Messenger Recalled Photo Not Preserved (`FIXED`)
- **Root Cause:** `MessengerRecalledMessageKeeper.java` only invoked `MessengerRecalledVaultStore.archiveMediaAsync(snap, false)` for local paths (`/`, `file://`, `content://`), skipping incoming remote `https://` photo URLs (`TYPE_PHOTO`) before the sender unsent them.
- **Fix:** `extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerRecalledMessageKeeper.java`: Enabled capped background pre-archiving (`archiveMediaAsync(snap, true)`) for `TYPE_PHOTO` `https://` attachments when `RECALLED_MESSAGE_VAULT` + `isRecalledMediaArchiveEnabled()` are active.

## 6. Verification
- `:extensions:zalo:testDebugUnitTest :patches:assemble :patches:test :patches:checkAndroidApi`: **PASS** (`BUILD SUCCESSFUL`).
- `provenance_attribution_gate.py --strict`, `bytecode_safety_gate.py --strict`, `portfolio_quality_gate.py`: **PASS**.
- Real-device (`49d8c506`, Xiaomi `22081212G`, Android 15): Patched, signed, installed & verified `Maps X0R` (`com.google.android.apps.maps.x0r`) and `Zalo Clone` (`com.zing.zalo.clone`) with `0` FATAL / `0` VerifyError. Logged-in interactive tests (Chat Bubbles on Android 17, Timeline tab switch, Messenger photo recall) remain `MANUAL_TEST_REQUIRED`.
