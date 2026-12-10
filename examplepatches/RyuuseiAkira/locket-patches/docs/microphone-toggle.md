# Microphone toggle

**Patch name:** `Microphone toggle` · **Default:** `ON` · **In-App Settings:** `Live` (under **CAMERA & MEDIA**)

Unlocks real microphone audio capture on in-app camera video recordings and adds a live quick-toggle microphone button right inside the frosted viewfinder drawer.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`Lcom/margelo/nitro/camera/VideoOutputOptions;->getEnableAudio()Ljava/lang/Boolean;`) + `LocketMicrophone` + `LocketGridDrawable` / `LocketLifecycle`

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Show viewfinder mic button** | `showMicQuickToggle` | `true` | Displays the quick microphone mute/unmute icon inside the camera viewfinder drawer (also toggleable live under **Akira Patches → MASTER → Viewfinder icons**) |

## How it works

1. **Permission-safe camera recording audio hook (`VideoOutputOptions.getEnableAudio()`):**
   - Stock Android Locket declares `android.permission.RECORD_AUDIO` in `AndroidManifest.xml` and wires CameraX `PendingRecording.withAudioEnabled()` inside `HybridCameraVideoOutput`, but hardcodes `enableAudio: false` when starting video capture from `Home`.
   - This patch replaces `VideoOutputOptions.getEnableAudio()Ljava/lang/Boolean;` with a call to `LocketMicrophone.audioEnabled()`.
   - When **Microphone toggle** is applied, active (not paused), and `Manifest.permission.RECORD_AUDIO` is granted, `audioEnabled()` returns `Boolean.TRUE` so CameraX records live microphone audio alongside video.
   - When disabled, paused, or lacking `RECORD_AUDIO` permission, `audioEnabled()` safely returns `Boolean.FALSE` (preventing CameraX `SecurityException` crashes) and prompts once on the first recording attempt without nagging if denied.
2. **Live viewfinder drawer mic button (`LocketGridDrawable`):**
   - Installs the shared viewfinder overlay and touch hooks (`ensurePreviewGridDrawableHooked` + `ensureMainActivityTouchHooked`) so the frosted camera drawer works even if Grid or Timer patches are not installed.
   - Displays a crisp monochrome microphone icon (gold when active + permission granted; muted white with a diagonal slash when off or missing permission) and refreshes immediately on `LocketLifecycle.onActivityResumed` after permission grants.
   - Tapping the drawer mic button toggles recording audio live for the next video (or triggers the `RECORD_AUDIO` permission dialog if not yet granted).
3. **Settings integration:**
   - Toggling **Microphone toggle** ON inside **Akira Patches → CAMERA & MEDIA** immediately requests `RECORD_AUDIO` permission if not yet granted.
   - The viewfinder drawer microphone icon can be shown or hidden independently live under **Akira Patches → MASTER → Viewfinder icons → Microphone button** (`lp_opt_mic_quick_toggle`).

## Attribution

Inspired by community Locket research and upstream implementations from [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) and [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0), hardened with fail-safe `RECORD_AUDIO` permission gating.
