# Volume zoom & self-timer

**Patch name:** `Volume zoom & self-timer` · **Default:** `ON` · **In-App Settings:** `Live` (under **CAMERA & MEDIA**)

Makes the hardware Volume Up / Down keys on the live camera viewfinder configurable (**Stock shutter** by default, with live switching to custom zoom stops, smooth `±0.5×` zoom, or normal Android media volume), and adds a live customizable `1–60 s` camera self-timer with an animated viewfinder countdown HUD.

## How it works

1. **Volume rocker (`VolumeButtonModule.handleKeyEvent` + `useVolumeKeys` + `Home`):**
   - **Stock shutter** *(default)* — Preserves stock Locket tap-photo / hold-video volume shutter behavior until you choose another mode.
   - **Zoom stops (custom)** — Volume Up / Down steps through your configured `Extended zoom tap stops` (e.g. `0.5× ↔ 1× ↔ 2× ↔ 3×`, clamped to `[device.minZoom, device.maxZoom]`) via `zoom.set(withTiming(target, { duration: 150 }))`, keeping both the Nitro camera lens and Locket's zoom pill in sync.
   - **Smooth zoom (±0.5×)** — Volume Up / Down steps zoom smoothly by `±0.5×` (supports holding the key to keep stepping).
   - **System volume** — Stops Locket from consuming volume keys so Android controls media volume normally.
2. **Camera self-timer (`CaptureSendButton` + `Home` + `LocketBridgeDispatcher` + `LocketGridDrawable`):**
   - Works in both **Photo mode** and **Video mode** (tap-to-record):
     - In **Photo mode**, tapping the shutter (or Volume shutter) runs your configured `1–60 s` countdown while keeping the viewfinder live (`PRECAPTURE`) and fires the latest photo capture at `0`.
     - In **Video mode**, tapping the shutter when idle runs your configured `1–60 s` countdown before morphing the shutter to the red recording square and starting the border progress bar for the **full** `maximumDuration` (`15 / 30 / 60 s`). Tapping while recording stops immediately with zero delay, and press-and-hold (`>= 300 ms`) records immediately while held.
   - Syncs the selected timer duration live via `VolumeKeyEvent` (`{ type: "timer", value: sec }`), and drives the countdown fire from Android's monotonic `Handler` synchronized with `LocketGridDrawable` so the latest zoom/lens/flash state is always used.
   - Appears inside the unified collapsible `^` viewfinder drawer in the bottom-right corner (`right: 24dp, bottom: 17dp`, expanding upward along the right edge below the Zoom pill): tap the Timer icon to cycle `Off → 3s → 5s → 10s` merged with your last custom timer duration (e.g. `7s` or `15s`) in ascending order live, or hold (`450 ms`) to toggle between `Off` and your custom duration (`3s` if none). Controlled live by both **Viewfinder timer button** and the master **Viewfinder icons** toggle.
   - Draws a 60 fps gold countdown ring and bold centered digit on `PreviewView.getOverlay()` (never appears in photos or videos, works even when grid lines are off). Re-tapping the shutter, switching Photo ↔ Video, tapping the viewfinder Timer icon, scrolling to History, or backgrounding cancels both the countdown timer and HUD cleanly.

## Options

| Option | Type | Default | Apply | Description |
| :--- | :--- | :--- | :--- | :--- |
| `volumeKeyAction` / **Volume rocker action** | Preset choice | `shutter` (`Stock shutter`) | **Live** | `Stock shutter`, `Zoom stops (custom)`, `Smooth zoom (±0.5×)`, or `System volume` |
| `selfTimerSec` / **Camera self-timer** | Integer (`0–60 s`) | `0` (`Off`) | **Live** | Presets (`Off`, `2 s`, `3 s`, `5 s`, `10 s`, `15 s`) or any custom whole-second countdown (`1–60 s`) |
| `showTimerQuickToggle` / **Viewfinder timer button** | Boolean | `true` | **Live** | Show or hide the self-timer icon inside the collapsible `^` viewfinder drawer |
