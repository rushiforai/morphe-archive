# Encarnian Gboard Patches Suite

<p align="center">
  <a href="https://morphe.software/add-source?github=encarnian/gboard-enc-patches"><img alt="Add to Morphe" src="https://img.shields.io/badge/Morphe-Add%20Source-00A8FF?style=for-the-badge"></a>
  <img alt="Gboard" src="https://img.shields.io/badge/Target-Gboard-4285F4?style=for-the-badge">
  <img alt="License" src="https://img.shields.io/badge/License-GPLv3-green?style=for-the-badge">
</p>

A standalone, Morphe-compatible bytecode and resource patch suite for **Gboard** (`com.google.android.inputmethod.latin`), with 100% dynamic bytecode discovery across Gboard `18.8.3`, `18.0.3`, and future builds.

All selected patches are consolidated cleanly inside a native **Encarnian Patches** hub right in Gboard's main settings menu — 100% immune to `Package Rename` and designed to stack cleanly alongside third-party Gboard patch bundles.

### Included Patches (Independently Selectable)

1. **Modern Keypress Haptics**: Enables crisp Android `VibrationEffect` primitives (`PRIMITIVE_CLICK`) on supported API 30+ devices with a live toggle, hooked conflict-free so it stacks cleanly alongside other vibration intensity patches.
2. **Backspace Repeat Haptic Feedback**: Continuous native tactile feedback pulses while holding down backspace during repeated deletion, with working styles at any Gboard vibration slider level, custom strength (`1–100`), repeat interval throttle, and smart empty-text suppression.
3. **Glide Trail Customization**: Samsung Keyboard / Keys Cafe style glide typing trail customization — HSV Color Wheel + Hex input, dynamic Rainbow RGB with cycle speed, opacity, fade duration, thickness, and smooth tapered length (resilient against Gboard theme resets).
4. **Rounded Keyboard Panel + Toolbar Clearance**: Customizable top/bottom rounded keyboard corners (`0–80 dp`) with true hardware child clipping, instant live updates, and automatic top toolbar clearance + manual extra toolbar height (`0–48 dp`) so curved top corners sit cleanly above toolbar icons instead of curving behind or stepping around them.
5. **Disable One-Handed Mode on Long-Press Enter**: Prevents long-pressing the Enter key from switching into one-handed mode while keeping toolbar and settings one-handed mode intact.
6. **Enter Key Tasker Event**: Broadcasts an Android Intent event (`dev.custom.gboard.ENTER_PRESSED`) to Tasker whenever the Enter or bottom-right IME Action key is pressed.

---

## 📱 Quick Setup: Use in Morphe App

1. **Add Repository Source**:
   - Open **Morphe** on your phone.
   - Go to **Settings** -> **Sources**.
   - Tap **Add Source** and enter:
     ```
     https://github.com/encarnian/gboard-enc-patches
     ```
   - Alternatively, tap the **Add to Morphe** badge above from your Android browser.

2. **Patch Gboard**:
   - In Morphe, navigate to the **Patcher** tab and select **Gboard** (`18.8.3` or `18.0.3`).
   - Select any combination of patches and tap **Patch**.
   - *(Tip: If stacking with `jasonwu1994/Gboard-patches`, untick his "Rounded Keyboard Panel" when using our "Rounded Keyboard Panel + Toolbar Clearance" patch so rounding and toolbar clearance stay in sync. All other patches — including `Package Rename` and `Keypress Vibration Intensity Control` — stack cleanly!)*

3. **Configure in Gboard**:
   - Open Gboard Settings -> **Encarnian Patches**.
   - Only categories for patches you ticked are shown, plus a **Try keyboard** quick test box at the bottom.

---

## ⚡ Patch Details

### 1. Modern Keypress Haptics
- Activates Android's `VibrationEffect.Composition` (`PRIMITIVE_CLICK`) gate (`vibration_effect_min_sdk`) dynamically inside `PressEffectPlayerImpl` while preserving `SDK_INT >= 30` and hardware `areAllPrimitivesSupported()` checks.
- Live-toggleable in *Encarnian Patches -> Haptics*.

### 2. Backspace Repeat Haptic Feedback
- Hooks Gboard's repeat key dispatch pipeline and native `PressEffectPlayer`.
- **Styles**:
  - **Match Gboard keypress**: Follows Gboard's vibration strength slider.
  - **Light crisp tick**: Direct `TEXT_HANDLE_MOVE` haptic pulse (works at any Gboard slider value).
  - **Subtle release**: Direct `KEYBOARD_RELEASE` haptic pulse (works at any Gboard slider value).
  - **Custom strength (`1–100`)**: `%` primitive intensity when modern haptics are active, or `ms` duration otherwise (default `35`), with live test pulse button.
- **Repeat Interval Throttle**: `0–150 ms` minimum spacing between pulses.
- **Smart suppression**: Silences repeat haptics at the start of an empty field with no selection, while still vibrating in terminals, WebViews, and password fields.

### 3. Glide Trail Customization
- **Interactive HSV Color Wheel + Hex Input**: Light/Dark adaptive color picker with live tapered preview, `#RRGGBB` input, brightness slider, quick presets, and "Reset to Theme".
- **Rainbow RGB + Speed**: Cycles full HSV spectrum (`400–8000 ms` loop).
- **Sliders**: Opacity (`10–100%`), Fade Duration (`200–4000 ms`), Width (`2–40 dp`), Length & Tail Retention (`5–100 pts`).

### 4. Rounded Keyboard Panel + Toolbar Clearance
- **Corner Radii**: Top (`0–80 dp`, default `24 dp`) and Bottom (`0–80 dp`, default `0 dp`), applied live with hardware `ViewOutlineProvider` clipping so child toolbars/headers never protrude past the rounded corners.
- **Auto Top Toolbar Clearance**: Automatically adds top clearance inside `KeyboardHolder` proportional to your top corner radius (`~11 dp` at `24 dp`, `~22 dp` at `48 dp`, `~29 dp` at `64 dp`) so rounded top corners curve smoothly above toolbar icons (and second toolbar rows) without clipping behind them.
- **Extra Top Toolbar Height**: `0–48 dp` manual clearance slider that stacks on top of Auto clearance (and also works standalone if you disable rounding).

### 5. Disable One-Handed Mode on Long-Press Enter
- Dynamically clears Gboard's `SHOW_ONE_HANDED_MODE_SWITCH` (`0x800000000L`) keyboard-state bit for long-press Enter when toggled on under *Encarnian Patches -> Enter Key*.
- One-handed mode remains usable via the top toolbar or Gboard settings.

### 6. Enter Key Tasker Event
- Broadcasts `dev.custom.gboard.ENTER_PRESSED` whenever Enter (`66`), Numpad Enter (`160`), or IME Action (`-10018`) is pressed.
- Tasker extras: `%package`, `%action_type` (`ENTER`, `SEND`, `SEARCH`, `GO`, `DONE`, `NEXT`), `%key_code`, `%text_before` (up to 100 chars), `%timestamp`.

---

## 🛠️ Building Locally

```bash
git clone https://github.com/encarnian/gboard-enc-patches.git
cd gboard-enc-patches
./build.sh
```

Compiled outputs are written to `dist/`:
- `dist/patches-2.1.2.mpp`: Release bundle for Morphe Manager.
- `dist/gboard-backspace-haptics.jar`: Standard JAR copy.
