# Engineering Checkpoint — Messenger 225-Patch Suite & iOS 27.3 RC Liquid Glass Call Island (2026-12-14)

## Summary
Completed and device-verified **Patch #225 (`iOS Liquid Glass incoming call island`)** alongside the full **iOS 27.3 RC Liquid Glass** Messenger UI suite (`MessengerGlassTabBar`, `MessengerChatGlass`, `MessengerCallIslandOverlay`, `BlurBehindMenus`, `SlideChatTransitions`, `SwipeBetweenTabs`, `ScreenRefreshRate` 120Hz) on Meta Messenger `com.facebook.orca` `590.0.0.61.199` (isolated clone `com.facebook.orca.x0r`).

## Key Engineering Changes
- **[MessengerCallIslandOverlay.java](file:///c:/Users/KazeLAB/Documents/GitHub/zaxor-patches/extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerCallIslandOverlay.java)**:
  - 100% clean-room non-root `TYPE_APPLICATION_OVERLAY` iOS 27.3 RC Expandable Liquid Glass Dynamic Call Island (`LiquidGlassCapsuleLayout` with `SweepGradient` rotating specular rim, caustic highlights, Android 12+ `FLAG_BLUR_BEHIND` 44dp backdrop blur, `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS`, real caller photo via `@TargetApi(28)` `Person.getIcon()`, CallKit-style `MessengerMiniBadgeView`, 5-bar animated `IosWaveformView`, SF-Symbols-style vector `IosPhoneGlyphView` Accept/Decline/Video buttons, expanding emerald `CallRingRippleView`, and swipe-down expanded iOS 27 call card).
  - Replaces legacy Android `CallStyle` foreground notification with an `IMPORTANCE_MIN` (`1`) `CATEGORY_SERVICE` silent placeholder (`zaxor_ios_call_island_min`) so VoIP foreground services stay alive while suppressing duplicate Android/HyperOS call cards.
  - Prevents post-Accept/Decline re-pop via `ACTION_COOLDOWN_MS = 6_000L` and immediate dismiss on `android.callType == 2` (`CALL_TYPE_ONGOING`), plus `@TargetApi(34)` `ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED` for reliable Android 14/15 `PendingIntent.send()`.
- **[MessengerWaveNPatches.kt](file:///c:/Users/KazeLAB/Documents/GitHub/zaxor-patches/patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/MessengerWaveNPatches.kt)**:
  - Bytecode hooks (zero hardcoded `LX/*` or hex IDs) on `Service.startForeground`, `NotificationManager.notify`, `NotificationManager.cancel`, and `Service.stopForeground` with `move-result-object` notification replacement for `x0rIosCallIslandPatch`.

## Verification Results
| Check | Status | Evidence |
| :--- | :---: | :--- |
| Full Gradle (`:extensions:messenger:test`, `:patches:test`, `:patches:checkAndroidApi`, `:patches:build`, `:patches:generatePatchesList`) | **PASS** | `BUILD SUCCESSFUL in 19s` |
| `python scripts/provenance_attribution_gate.py --strict` | **PASS** | `status=PASS sources=1305 modified_by=0 patches=748 errors=0 warnings=0` |
| Morphe CLI `patch --validate` (`com.facebook.orca` `590.0.0.61.199` + Clone) | **PASS** | `220/220` applied in `54.6s`, `Applied: iOS Liquid Glass incoming call island` |
| `apksigner verify --print-certs build/messenger-x0r-225-patched.apk` | **PASS** | `CN=Morphe`, Cert SHA-256 `9740dbe3d7f20a4c47c50219ecf6051cb33d4e7fb7d5c35f58177bc3478e053c` |
| Patched APK SHA-256 | **RECORDED** | `B26CD76A17A10DC6570749F228FB6E7CAB4DDC8AB109E325BD2ED61BE10AA2DB` |
| Real-Device Smoke & Live UI Battery (`com.facebook.orca.x0r`) | **PASS** | `PID 29714` stable across launch, inbox scroll, chat open/scroll, back slide (`SAME_PID=True`, `applied=220, safeMode=false`, `0` `AndroidRuntime:E`, `0` `FATAL EXCEPTION`, `0` `VerifyError`, `0` ANR) |
| Real-Device Live Incoming Call Island Test | **PASS** | Verified live call trigger, `zaxor_ios_call_island_min` silent placeholder, `Call Island firing ACCEPT` -> `CALL_TYPE_ONGOING (2)` WebRTC audio established |

## Device & Environment Notes
- **Test Device**: Xiaomi 12T Pro (`22081212G`, `diting`), Android 15 (API 35), Root `4.2.0-rc3-81-gd5e9e025:KernelSU`.
- **Non-Root Compliance**: Zero root or Xposed dependencies in any patch or extension class; rooted testing on `49d8c506` verifies runtime behavior on Android 15 but does not replace independent stock non-root device verification (per `AGENTS.md` Rule 15).
