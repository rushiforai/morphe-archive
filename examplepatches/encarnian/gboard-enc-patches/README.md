# Encarnian Gboard Patches Suite

<p align="center">
  <a href="https://morphe.software/add-source?github=encarnian/gboard-enc-patches"><img alt="Add to Morphe" src="https://img.shields.io/badge/Morphe-Add%20Source-00A8FF?style=for-the-badge"></a>
  <img alt="Gboard" src="https://img.shields.io/badge/Target-Gboard-4285F4?style=for-the-badge">
  <img alt="License" src="https://img.shields.io/badge/License-GPLv3-green?style=for-the-badge">
</p>

A standalone, Morphe-compatible bytecode and resource patch suite for **Gboard** (`com.google.android.inputmethod.latin`), with 100% dynamic bytecode discovery across Gboard `18.8.3`, `18.0.3`, and future builds.

All selected patches are consolidated cleanly inside a native multi-page **Encarnian Patches** hub right in Gboard's main settings menu — 100% immune to `Package Rename` and designed to stack cleanly alongside third-party Gboard patch bundles.

### Included Patches (Independently Selectable)

1. **Encarnian Frosted Glass**: Real-time behind-keyboard Gaussian blur on Android 12+ (including ColorOS / HyperOS / Pixel) ported from [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) (`v5.1.0`, GPLv3) — featuring `BackgroundBlurDrawable` + repackaged `HiddenApiBypass`, `CopyImageView` software-canvas safety, blur strength (`1–100`), independent background & keycap transparency controls, Seamless Navigation Bar, and native integration with our seamless top toolbar clearance fix, asymmetric rounded panel corners (`0–80 dp`), and Custom Keyboard Colors.
2. **Custom Keyboard Colors**: Full HSV Color Wheel + Hex `#RRGGBB` customization for keyboard background, toolbar/header, letter keys, modifier keys, spacebar, Enter/action key, and key labels/icons — injected natively into Gboard's style engine and synced live (with alpha preservation & one-tap reset) so Frosted Glass blur and transparency stack cleanly on top.
3. **Rounded Keyboard Panel + Toolbar Clearance**: Customizable top/bottom rounded keyboard corners (`0–80 dp`) with true hardware child clipping and seamless `.keyboard-header-area` top toolbar clearance (`0–48 dp` extra + auto scaling) so curved top corners sit cleanly above toolbar icons with zero transparency seam.
4. **Modern Keypress Haptics**: Enables crisp Android `VibrationEffect` primitives (`PRIMITIVE_CLICK`) on supported API 30+ devices with a live toggle, hooked conflict-free so it stacks cleanly alongside other vibration intensity patches.
5. **Backspace Repeat Haptic Feedback**: Continuous native tactile feedback pulses while holding down backspace during repeated deletion, with working styles at any Gboard vibration slider level, custom strength (`1–100`), repeat interval throttle, and smart empty-text suppression.
6. **Glide Trail Customization**: Samsung Keyboard / Keys Cafe style glide typing trail customization — HSV Color Wheel + Hex input, dynamic Rainbow RGB with cycle speed, opacity, fade duration, thickness, and smooth tapered length (resilient against Gboard theme resets).
7. **Disable One-Handed Mode on Long-Press Enter**: Prevents long-pressing the Enter key from switching into one-handed mode while keeping toolbar and settings one-handed mode intact.
8. **Enter Key Tasker Event**: Broadcasts an Android Intent event (`dev.custom.gboard.ENTER_PRESSED`) to Tasker whenever the Enter or bottom-right IME Action key is pressed.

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
   - *(Tip: If stacking with `jasonwu1994/Gboard-patches`, untick Jason's **"Rounded Keyboard Panel"** and **"Frosted Glass"** while keeping our **"Rounded Keyboard Panel + Toolbar Clearance"** and **"Encarnian Frosted Glass"** ticked. All other patches — including `Package Rename`, `Keypress Vibration Intensity Control`, and `Second Toolbar Row` — stack cleanly with zero class collisions!)*

3. **Configure in Gboard**:
   - Open Gboard Settings -> **Encarnian Patches**.
   - Only category cards for patches you ticked are shown, each opening its own clean native settings sub-page with a **Try keyboard** quick test box at the bottom.

---

## ⚡ Patch Details

### 1. Encarnian Frosted Glass
- **Proven Engine**: Ported from [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) (`v5.1.0`, GPLv3) with collision-free repackaged LSPosed `HiddenApiBypass`, hardware-accelerated `BackgroundBlurDrawable`, Xiaomi/HyperOS RenderNode fallback, `CopyImageView` crash protection, hide-animation delay, and first-frame commit redraw.
- **Controls** (*Encarnian Patches -> Frosted Glass*):
  - **Enable Frosted Glass**: Live master toggle.
  - **Blur strength (`1–100`)**: Smooth slider with quick presets (maps linearly to `1–160 px` radius).
  - **Custom background transparency (`0–100%`)**: Toggle + slider (on by default at `55%` so blur works immediately on stock Gboard themes and Custom Keyboard Colors; toggle off to follow a transparent theme ZIP).
  - **Custom keycap transparency (`0–100%`)**: Independent toggle + slider while keeping letters & icons crisp at 100%.
  - **Seamless navigation bar**: Extends live frosted blur & custom background color behind the system navigation bar (dynamically hooked on both Gboard `18.8.3` and `18.0.3`).
- **Seamless Integration**: Directly reads exact corner geometry from our Rounded Keyboard Panel (supporting asymmetric top-only & distinct top/bottom corners up to `80 dp`) and spans the raised `.keyboard-header-area` flush to `y = 0` with zero horizontal seam.

### 2. Custom Keyboard Colors
- **8 Customizable Slots**: Keyboard background, Toolbar/header, Letter keys, Modifier & function keys, Spacebar, Enter/action key, Key text & icons, and Enter/action icon — each with an HSV Color Wheel, `#RRGGBB` hex input, brightness slider, presets, and one-tap **Reset to Theme**.
- **Live Frosted Glass Compatibility**: Preserves Frosted Glass alpha on every surface & keycap drawable (including Material 3 keycaps, `TranslucentKeytopDrawable`, and `RippleDrawable` tint wrappers) and syncs Seamless Navigation Bar color automatically.

### 3. Rounded Keyboard Panel + Toolbar Clearance
- **Corner Radii**: Top (`0–80 dp`, default `24 dp`) and Bottom (`0–80 dp`, default `0 dp`), applied live with hardware `ViewOutlineProvider` clipping.
- **Seamless Top Toolbar Clearance**: Applies top clearance directly inside `.keyboard-header-area` (auto-scaled with top corner radius + `0–48 dp` extra height slider) so curved top corners clear toolbar icons without exposing a two-tone horizontal strip.

### 4. Modern Keypress Haptics & Backspace Repeat Haptic Feedback
- Activates Android's `VibrationEffect.Composition` (`PRIMITIVE_CLICK`) gate dynamically inside `PressEffectPlayerImpl` while preserving `SDK_INT >= 30` and hardware capability checks.
- Backspace repeat haptics support **Match Gboard keypress**, **Light crisp tick**, **Subtle release**, and **Custom strength (`1–100`)** at any Gboard vibration slider level, plus repeat interval throttle (`0–150 ms`) and smart empty-field suppression.

### 5. Glide Trail Customization
- Interactive HSV Color Wheel + Hex input, dynamic Rainbow RGB + cycle speed (`400–8000 ms`), Opacity (`10–100%`), Fade Duration (`200–4000 ms`), Width (`2–40 dp`), and Length & Tail Retention (`5–100 pts`).

### 6. Enter Key & Automation
- **Disable One-Handed Mode on Long-Press Enter**: Clears `SHOW_ONE_HANDED_MODE_SWITCH` (`0x800000000L`) for long-press Enter while keeping toolbar/settings one-handed mode intact.
- **Enter Key Tasker Event**: Broadcasts `dev.custom.gboard.ENTER_PRESSED` (`%package`, `%action_type`, `%key_code`, `%text_before`, `%timestamp`).

---

## 🛠️ Building Locally

```bash
git clone https://github.com/encarnian/gboard-enc-patches.git
cd gboard-enc-patches
./build.sh
```

Compiled outputs are written to `dist/`:
- `dist/patches-2.3.1.mpp`: Release bundle for Morphe Manager.
- `dist/gboard-backspace-haptics.jar`: Standard JAR copy.

---

## Credits & License
Licensed under **GNU General Public License v3.0 (GPLv3)**.
- Frosted Glass & Seamless Navigation Bar runtime ported from [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) (`v5.1.0`, GPLv3) by **jasonwu1994**.
- Hidden API exemption utility adapted from [LSPosed/AndroidHiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass) (`v4.3`, Apache License 2.0).
