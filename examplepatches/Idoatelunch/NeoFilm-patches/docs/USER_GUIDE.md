# FilmCraft v1.3.0 — User Guide

This guide explains exactly where to find, configure, and verify the FilmCraft v1.3.0 features inside **NeoFilm — Vintage Film Camera** (`com.zerodev.neofilm` v`1.6.5`).

---

## Quick Overview: In-App FilmCraft Settings

The eight customization features are designed to coexist. Everyday FilmCraft settings can be changed in-app without rebuilding the app. Color Lab, Analog imperfections, Free-only mode, Remember zoom and Remember flash have off switches. Camera feedback and export settings are adjustable; the settings panel and hardware diagnostics are not switchable effects.

- **Exact Navigation Path:** `NeoFilm → Settings (gear icon) → FILMCRAFT → ◈ FilmCraft (✦ OPEN)`
  - The dedicated **FILMCRAFT** card appears right at the top of NeoFilm's Settings modal (immediately above **CAPTURE ENGINE**) with a distinctive `◈` emblem and NeoFilm amber `✦ OPEN` pill.
- **How Patch Options & In-App Settings Work Together:**
  - Morphe patch-time options act as **initial defaults** only.
  - Once you change a setting in-app, your choice is saved in FilmCraft's isolated `filmcraft_neofilm_prefs` store and **persists across app restarts** without being overwritten on launch.
  - Sections for any patch you did **not** apply in Morphe Manager are **automatically hidden**.
  - Resetting FilmCraft settings (**About FilmCraft → RESET FILMCRAFT SETTINGS TO DEFAULTS**) reverts only FilmCraft settings back to patch-time defaults — it **never** erases your NeoFilm photos, custom film recipes, export sequence counter, or NeoFilm app settings.

---

## Feature 1: In-App FilmCraft Settings (`FilmCraft settings`)

- **Exact Navigation Path:** `NeoFilm → Settings → FILMCRAFT → ◈ FilmCraft`
- **Available Controls:** Displays every category below whose corresponding patch is installed, plus **About FilmCraft** (always shown):
  - **FilmCraft version:** `v1.3.0`
  - **Compatible NeoFilm:** `v1.6.5 (Build 52)`
  - **Installed patches:** Dynamically lists every FilmCraft patch compiled into your APK.
  - **Reset FilmCraft settings to defaults:** Opens a confirmation prompt and removes only FilmCraft setting keys from `filmcraft_neofilm_prefs`.
- **Default Values:** Displays current live values (initially equal to Morphe patch-time defaults).
- **Immediate vs Restart:** Opening/closing settings and resetting settings take effect **immediately** (individual category timing badges are shown in each section header).

---

## Feature 2: Camera Feedback (`Customize camera feedback`)

- **Exact Navigation Path:** `NeoFilm → Settings → FilmCraft → CAMERA FEEDBACK`
- **Available Settings & Defaults:**

| Setting | Range / Choices | Default | What It Changes |
|---|---|---|---|
| **Shutter volume** | `0%` – `100%` slider | `75%` | Scales playback volume of shutter capture, preview, and reload sounds in `SoundManagerImpl`. |
| **Shutter pitch** | `50%` – `150%` slider | `100%` | Changes `SoundPool` playback speed/pitch (`85%` = deeper mechanical click, `115%` = crisper/faster). |
| **Reload sound** | Switch (`ON` / `OFF`) | `ON` (`disableReloadSound=false`) | Controls whether the film-roll reload audio plays when switching film stocks. |
| **Haptic feedback style** | `DEFAULT`, `LIGHT`, `HEAVY`, `OFF` | `DEFAULT` | Customizes tactile vibration strength on shutter presses and mechanical controls. Tapping a style plays an immediate preview pulse. |

- **Immediate vs Restart:** **Applies immediately** on the very next shutter tap or film switch.

---

## Feature 3: Photo Export (`Custom export filenames`)

- **Exact Navigation Path:** `NeoFilm → Settings → FilmCraft → PHOTO EXPORT`
- **Available Settings & Defaults:**

| Setting | Range / Choices | Default | What It Changes |
|---|---|---|---|
| **Custom filename template** | Text input + tap-to-insert placeholder chips | `NeoFilm_{date}_{time}_{preset}_{seq}` | Sets filename format for Camera, Pro capture, RAW DNG, Darkroom, Studio, and Collage exports. |
| **Live example filename preview** | Read-only live preview | Dynamic preview (e.g. `NeoFilm_20261126_155012_N_Classic_0001.jpg`) | Previews the exact rendered filename as you type without incrementing `{seq}`. |
| **Filename placeholder reference** | Interactive chips + legend | 12 tokens | Tap any chip to insert `{date}`, `{time}`, `{yyyy}`, `{MM}`, `{dd}`, `{HH}`, `{mm}`, `{ss}`, `{preset}`, `{seq}`, `{source}`, or `{ts}` at the cursor. |
| **Export album** | Text input + quick chips (`Pictures/NeoFilm`, `DCIM/NeoFilm`, `Pictures/FilmRoll`) | `Pictures/NeoFilm` | Sets Android MediaStore `RELATIVE_PATH`. Must begin with `Pictures/` or `DCIM/` (invalid paths are rejected with a warning). |
| **JPEG quality** | `70%` – `100%` slider | `95%` | Controls `Bitmap.compress(JPEG, quality)` across Camera, Darkroom, and Studio JPEG exports. |

- **Immediate vs Restart:** **Applies immediately** on the very next photo capture or Darkroom/Studio/Collage export.

---

## Feature 4: Camera Preferences (`Remember camera preferences`)

- **Exact Navigation Path:** `NeoFilm → Settings → FilmCraft → CAMERA PREFERENCES`
- **Available Settings & Defaults:**

| Setting | Range / Choices | Default | What It Changes |
|---|---|---|---|
| **Remember zoom** | Switch (`ON` / `OFF`) | `ON` | Saves your last zoom ratio and restores it at app launch (clamped safely to active lens bounds). Disabling clears any previously saved zoom value. |
| **Remember flash** | Switch (`ON` / `OFF`) | `ON` | Saves your flash toggle state and restores it at app launch (automatically ignored on lenses without flash). Disabling clears any previously saved flash state. |

- **Immediate vs Restart:** Toggling either switch affects **saving immediately**; **initial startup restoration applies on the next cold app launch**. (NeoFilm's built-in **Settings → About & Support → Reset All Settings** also clears saved zoom/flash cleanly.)

---

## Feature 5: Camera Hardware Diagnostics (`Camera hardware info`)

- **Exact Navigation Paths:**
  - `NeoFilm → Settings → FilmCraft → CAMERA HARDWARE` (**OPEN HARDWARE DIAGNOSTICS** & **COPY HARDWARE REPORT** buttons)
  - `NeoFilm → Settings → ABOUT & SUPPORT → VERSION` (subtitle shows `v1.6.5  •  Camera Info`)
- **Available Controls:**
  - **OPEN HARDWARE DIAGNOSTICS:** Opens the read-only `Camera2` hardware diagnostics modal showing real device sensors, logical/physical lens IDs, focal lengths, apertures, sensor sizes, OIS/EIS modes, RAW (`DNG`) & manual control capabilities, ISO/shutter speed ranges, max JPEG/RAW resolutions, and Android Camera2 Extensions.
  - **COPY HARDWARE REPORT:** Copies the full formatted diagnostics report directly to the Android clipboard and displays a confirmation toast.
- **Default Values:** Read-only hardware query (no synthetic spoofing).
- **Immediate vs Restart:** **Applies immediately.**

---

## Feature 6: Analog Imperfections (`Analog imperfections`)

- **Exact Navigation Path:** `NeoFilm → Settings → FilmCraft → ANALOG IMPERFECTIONS`
- **Available Settings & Defaults:**

| Setting | Range / Choices | Default | What It Changes |
|---|---|---|---|
| **Enable analog imperfections** | Master switch (`ON` / `OFF`) | `ON` | Globally turns all organic analog post-processing on or off. |
| **Intensity** | `0%` – `100%` slider | `50%` | Master strength of all enabled analog effects. `0%` disables output. |
| **Color drift** | Switch (`ON` / `OFF`) | `ON` | Adds subtle per-shot warm amber, cool cyan-green, soft rose, or archival paper emulsion shift. |
| **Organic dust** | Switch (`ON` / `OFF`) | `ON` | Adds resolution-scaled micro-dust specks, delicate cellulose lint fibers, and occasional subtle film-transport hairlines (at >=45% intensity). |
| **Edge patina** | Switch (`ON` / `OFF`) | `ON` | Adds asymmetric warm edge light-seal patina along one edge/corner. |
| **Optical vignette** | Switch (`ON` / `OFF`) | `ON` | Adds subtle off-center vintage rangefinder corner falloff. |
| **Randomize every render** | Switch (`ON` / `OFF`) | `OFF` | When `OFF`, each shot's imperfections stay deterministic per timestamp/seed across Darkroom re-renders while varying shot-to-shot. When `ON`, regenerates fresh aging on every Darkroom preview or export. |

- **Immediate vs Restart:** **Applies immediately** on the next captured photo or Darkroom edit/export. (Small thumbnail swatches `<160px` are automatically skipped to keep pickers crisp; effects run pre-border so Polaroid/film frame borders stay clean.)

---

## Feature 7: Free-Only Mode (`Free-only mode`)

- **Exact Navigation Path:** `NeoFilm → Settings → FilmCraft → FREE-ONLY MODE`
- **Entitlements:** Free-only mode observes NeoFilm's real subscription state. It pauses automatically when NeoFilm reports a legitimate Pro entitlement. **Restore Purchases** remains visible under `NeoFilm → Settings → ABOUT & SUPPORT`. Play Billing availability depends on the installation and signing key.
- **Available Settings & Defaults (All enabled by default for non-Pro users):**

| Setting | Default | What It Changes |
|---|---|---|
| **Enable Free-only mode** | `ON` | Master toggle for all Free-only mode UI decluttering rules below. |
| **Hide Pro promotional popups** | `ON` | Suppresses automatic onboarding paywall pushes and unsolicited paywall popups from Camera, Darkroom, and Studio while keeping onboarding-to-camera navigation intact. |
| **Hide upgrade banners** | `ON` | Hides the large `NEOFILM PRO / UPGRADE NOW` upgrade banner card at the top of Settings. |
| **Hide locked film presets** | `ON` | Filters Pro-locked film stocks and empty mood tabs out of both the **Camera Film Selector** and **Darkroom Film Picker**, leaving only usable free stocks and your custom recipes. |
| **Hide unavailable Recipe Lab controls** | `ON` | Hides the Pro-only **Import LUT** button in the Film/Recipe drawer header and hides the Recipe Lab **SAVE** button once you have already used your 1 free custom recipe slot (keeping `SAVE` visible when you have 0 custom recipes). |
| **Hide unavailable Darkroom features** | `ON` | Hides the Pro-only **Import .CUBE LUT** option from Darkroom's overflow menu while keeping Share, Photo Info, Copy/Paste Edits, Save as Preset, and Reset Edits intact. |
| **Hide prominent upgrade buttons** | `ON` | Hides Pro-only **Custom Stamp** in Settings → Storage & Export and hides locked Pro tiles in Settings → Hardware & Finish (Body Finish, Shutter Button, LCD Counter) and Settings → Sound & Haptics (Shutter Sound Profile). |
| **Remove redundant premium badges** | `ON` | Removes `R.drawable.pro` crown/badge icons across Camera, Film Selector, Darkroom, Studio, and Settings, plus gold `PRO` text pills. |
| **Remove empty spaces** | `ON` | Collapses adjacent spacers, dividers (such as the Custom Stamp divider), and empty carousel slots so no blank gaps or empty cards remain. |

- **Immediate vs Restart:** **Reopen the screen or restart NeoFilm** after toggling Free-only mode options so cached Jetpack Compose lists and remembered UI state refresh everywhere. (Popup suppression and badge/banner checks take effect immediately on next composition or trigger.)

---

## Feature 8: FilmCraft Color Lab

Enable the optional **FilmCraft Color Lab** patch in Morphe. It includes the FilmCraft Settings entry. Open **NeoFilm → Settings → FilmCraft → COLOR LAB** and pick a look.

| Look | Effect |
|---|---|
| Amber Dusk | Warm amber midtones with gentle contrast |
| Rain Glass | Cool blues and stronger contrast |
| Soft Jade | Soft contrast and green midtones |
| Dune Print | Muted colors with a warm, soft finish |
| Silver Salt | High-contrast monochrome at 100% strength and neutral warmth |

Open **NeoFilm → Camera → Select Film → FilmCraft**, or **NeoFilm → Darkroom → film picker → FilmCraft** (grid or strip). Pick a canister to select its look. The canister color shows the grade on a common gray sample. NeoFilm’s cards display a film code and color swatch. The photograph itself is previewed in Camera or Darkroom. Selecting an official stock returns that screen to its native rendering.

Open **NeoFilm → Settings → FilmCraft → Color Lab** for the master switch, **Show FilmCraft filters in native film selectors**, **Film look**, **Strength**, **Warmth**, and **Fade**. Strength blends the grade from its neutral starting point, warmth changes the midtone color, and fade lifts blacks. NeoFilm’s **LUT intensity** control scales the selected stock’s LUT independently. Preview rendering may differ slightly between Android versions.

Hiding the stocks removes the category and its cards from the pickers. Disabling Color Lab also requests Original in an active Camera or Darkroom using a FilmCraft stock. **Reset Color Lab settings** restores visibility, the master switch and the patch-time look and strength, with neutral warmth and fade. It preserves all three recipe slots.

Use **Save recipe** and **Load recipe** to store and recall up to three sets of Color Lab controls. Each saved slot shows its film look, strength, warmth, and fade. **Load recipe** lists occupied slots by their original numbers. **Save recipe** lists all three slots and asks before replacing a saved one. These slots are stored on the device. Reset FilmCraft Settings restores the current controls to patch-time defaults and keeps the saved recipes.

## Installation compatibility

FilmCraft v1.3.0 targets NeoFilm 1.6.5 only. The application's signing identity can affect startup and legitimate purchases. See [installation notes](INSTALLATION.md).

## Analog aging profiles

Open **NeoFilm → Settings → FilmCraft → Analog imperfections**. Start with Authentic at 50% master intensity. Reset FilmCraft Settings restores that recommendation. Existing saved master intensity is retained until changed or reset. An explicit Morphe intensity choice applies on first use when there is no saved intensity. Choose Subtle for the earlier look or Expired film for heavier aging. Master intensity scales the entire pass. Each effect also has its own toggle and percentage. Set a percentage to zero to omit that effect. Randomize every render generates fresh aging. Existing saved Analog overrides retain Subtle at migration.

![Synthetic comparison of profiles and isolated effects](images/analog-profiles.png)

The top four panels compare the original and all three profiles. The bottom four isolate individual effects using Expired film. All use the same synthetic scene, fixed seed and 100% intensity, rasterized on the JVM.

Open **NeoFilm → Settings → FilmCraft → Updates & Compatibility** for the installed version, support status, official Play listing, FilmCraft releases and compatibility documentation.
