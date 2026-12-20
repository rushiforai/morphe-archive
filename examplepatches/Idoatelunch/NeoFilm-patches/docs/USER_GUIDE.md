# Craft user guide — FilmCraft

For Spotify, see the separate [SongCraft user guide](SONGCRAFT.md). Craft v1.5.0 retains the FilmCraft v1.4.0 photography feature set (originally released December 6, 2026); the unfinished NeoFilm improvements are not included in v1.5.0. FilmCraft is an independent collection of eight photography and customization patches for NeoFilm — Vintage Film Camera (`com.zerodev.neofilm`). This guide covers NeoFilm 1.6.5 (build 52), 1.6.6 (build 53) and 1.7.1 (build 55), on Android 8.0 or newer.

The controls and navigation below are based on the [v1.4.0 source and release](https://github.com/Idoatelunch/Craft/tree/v1.4.0). The maintainer reported successful personal-device testing on all three targets; individual feature/device combinations were not separately recorded. See [compatibility](COMPATIBILITY.md) and [testing](TESTING.md) for the distinction between supported targets, automated checks and reported device results.

## Getting to FilmCraft

Open **NeoFilm → Settings (gear) → FILMCRAFT → FilmCraft**. The card is inserted immediately before **CAPTURE ENGINE**.

| NeoFilm | FilmCraft entry | Additional hardware diagnostics shortcut |
|---|---|---|
| 1.6.5 (52) | **◈ FilmCraft**, **✦ OPEN** badge | Settings → About & Support → **VERSION** |
| 1.6.6 (53) | **◈ FilmCraft**, **✦ OPEN** badge | Settings → About & Support → **VERSION** |
| 1.7.1 (55) | **FilmCraft**, **OPEN** badge | Scroll to the bottom of Settings and tap **NEOFILM v1.7.1 · Camera Info** |

The hardware shortcut appears only if **Camera hardware info** is installed. Native settings styling can differ by version. The FilmCraft **CAMERA HARDWARE** section works independently of the additional shortcut when the settings and hardware patches are installed.

Keep **FilmCraft settings** enabled in Morphe to access the in-app panel. The eight patches are designed to coexist; **FilmCraft Color Lab** is optional and is not selected by default (it also brings in the settings patch). Uninstalled feature sections are hidden.

## 1. FilmCraft settings

Patch-time options supply initial defaults; saved in-app settings take priority and persist across launches in FilmCraft's own `filmcraft_neofilm_prefs` store. The settings panel is not itself an on/off effect.

- **Updates & Compatibility:** Shows the installed NeoFilm version/build, FilmCraft version, all three supported targets and compatibility status. See the section below for the reminder option.
- **About FilmCraft:** Lists the installed FilmCraft patches, and offers **RESET FILMCRAFT SETTINGS TO DEFAULTS** with confirmation.
- Reset restores most controls to their patch-time defaults. Analog specifically returns to Authentic, 50% master intensity and 100% individual effect levels; the update reminder option returns to off. Color Lab returns to its initial look/strength with neutral warmth and fade, and its switches return to on.
- Reset preserves exported photos, NeoFilm's own settings and custom film recipes, the three saved Color Lab recipe slots and the persistent export sequence counter. It is not the same as uninstalling, clearing app data or NeoFilm's **Reset All Settings**. Back up your work before changing installations; see [installation](INSTALLATION.md).

Individual timing badges indicate whether changes apply on the next action/render or require reopening/restarting. After a reset, check the affected screen and reopen it if necessary.

## 2. Camera feedback

**Settings → FilmCraft → CAMERA FEEDBACK** (requires `Customize camera feedback`).

| Setting | Choices | Standard default | Effect |
|---|---|---|---|
| Shutter volume | 0–100% | 75% | Scales hooked shutter, preview and reload audio playback. |
| Shutter pitch | 50–150% | 100% | Changes playback rate/pitch; lower values sound deeper/slower. |
| Reload sound | On/off | On | Mutes or enables the film-roll reload sound. |
| Haptic feedback style | Default, Light, Heavy, Off | Default | Changes hooked mechanical haptics; selecting a style previews it. |

Changes apply on the next relevant action. Haptic feedback uses Android feedback constants, not an arbitrary vibration amplitude; actual feel and availability depend on Android version, system settings and hardware. Off disables the custom mechanical haptic path, not every vibration on the phone.

## 3. Photo export

**Settings → FilmCraft → PHOTO EXPORT** (requires `Custom export filenames`).

| Setting | Choices | Standard default |
|---|---|---|
| Filename template | Text and 12 placeholder chips | `NeoFilm_{date}_{time}_{preset}_{seq}` |
| Live filename preview | Read-only example | Updates as you type; does not consume a sequence number |
| Export album | `Pictures/…` or `DCIM/…`; preset chips | `Pictures/NeoFilm` |
| JPEG quality | 70–100% | 95% |

Available placeholders:

| Token | Meaning |
|---|---|
| `{date}`, `{time}` | Date (`yyyyMMdd`) and time (`HHmmss`) |
| `{yyyy}`, `{MM}`, `{dd}` | Year, month, day |
| `{HH}`, `{mm}`, `{ss}` | Hour, minute, second |
| `{preset}` | Sanitized active film name/ID; fallback `Original` |
| `{seq}` | Persistent, zero-padded export sequence (e.g. `0001`) |
| `{source}` | Export source, e.g. `CAM`, `RAW`, `DARKROOM`, `EXPORT`, `COLLAGE` |
| `{ts}` | Unix timestamp in milliseconds |

Example: `NeoFilm_20261206_155012_N_Classic_0001.jpg`. This is illustrative, not a device test. Names are sanitized and exporters add the appropriate file extension. The preview uses a camera-style example, not a guarantee of the exact next export source or time.

The hooks cover gallery export (Camera/Pro, Darkroom and Studio), direct Camera JPEG, RAW DNG and Collage naming/album paths. NeoFilm 1.6.5 uses the older gallery exporter; 1.6.6 and 1.7.1 use modular exporters, including RAW and Studio paths. The 1.7.1 RAW path delegates to the modular exporter. The UI is the same on all supported versions.

Album selection changes the MediaStore relative directory on **Android 10+** (API 29+); older Android versions may use NeoFilm's legacy storage behavior. Examples: `Pictures/NeoFilm`, `DCIM/NeoFilm`, `Pictures/FilmRoll`. Invalid paths are rejected/sanitized; use a real subfolder and avoid `..`, backslashes and repeated slashes. Existing exports are not moved.

JPEG quality applies to the hooked gallery JPEG encoder; it does not change DNG/RAW quality, and is not guaranteed for direct JPEG/Collage paths or every Studio export format. There is no separate master off switch. Changes affect future exports, not existing files. The per-path filename, album, compression and metadata regression checks are listed in [testing](TESTING.md); EXIF/GPS preservation and exact sequence behavior across all exporters have not been separately documented on each target.

## 4. Camera preferences

**Settings → FilmCraft → CAMERA PREFERENCES** (requires `Remember camera preferences`).

| Setting | Standard default | Effect |
|---|---|---|
| Remember zoom | On | Save the last zoom ratio and restore it on cold launch, respecting active lens limits. |
| Remember flash | On | Save flash state and restore it on cold launch when the lens supports flash. |

Saving changes immediately; restoration happens on the next cold launch. Turning a switch off clears its saved value. NeoFilm's own **Reset All Settings** action also clears remembered zoom/flash values. Do not confuse that action with the FilmCraft-only reset. Find NeoFilm's reset in its native Settings (About & Support on the older layout).

## 5. Camera hardware diagnostics

Requires `Camera hardware info`.

- All three versions: **Settings → FilmCraft → CAMERA HARDWARE → OPEN HARDWARE DIAGNOSTICS** or **COPY HARDWARE REPORT**.
- 1.6.5 and 1.6.6: **Settings → About & Support → VERSION** (the version subtitle includes `• Camera Info`).
- 1.7.1: the old VERSION row is replaced by the version text in the **Settings footer**. Scroll down and tap **NEOFILM v1.7.1 · Camera Info**.

The read-only report queries Android Camera2 for available cameras, logical/physical lens information, focal lengths, apertures, sensor sizes, stabilization, RAW/manual capabilities, ISO/exposure ranges and output resolutions where exposed by the device. Camera2 Extensions are queried on API 31+; other fields are also Android- and hardware-dependent. Missing values do not imply broken hardware. This feature does not spoof sensors or enable unsupported capabilities.

Copying a report places it on the Android clipboard; review it before sharing because it includes device/app information. No restart is needed.

## 6. Analog imperfections

**Settings → FilmCraft → ANALOG IMPERFECTIONS** (requires `Analog imperfections`).

| Setting | Choices | Standard default | Effect |
|---|---|---|---|
| Enable analog imperfections | On/off | On | Master switch for organic aging. |
| Profile | Subtle / Authentic / Expired film | Authentic | Changes overall aging character and strength; Subtle is the earlier look, Expired film is stronger. |
| Intensity | 0–100% | 50% | Master strength; zero omits the aging pass. |
| Color drift | On/off + 0–100% individual intensity | On / 100% | Emulsion color shifts (warm, cool, rose or archival). |
| Organic dust | On/off + 0–100% individual intensity | On / 100% | Resolution-scaled dust and fibers; stronger settings can introduce hairlines. |
| Edge patina | On/off + 0–100% individual intensity | On / 100% | Asymmetric warm edge discoloration. |
| Optical vignette | On/off + 0–100% individual intensity | On / 100% | Subtle off-center corner falloff. |
| Randomize every render | On/off | Off | Regenerates aging on each Darkroom preview/export instead of deterministic per-shot seeds. |

Each effect's level is scaled by the master intensity and profile; 0% or its off switch omits that effect. A fresh installation starts with Authentic unless existing settings are migrated. A previously saved Analog intensity is retained; an explicit patch-time intensity is used if no saved value exists. Legacy overrides with no stored profile migrate to Subtle. The FilmCraft global reset sets Authentic, master 50%, individual levels 100%, with toggle defaults as configured at patch time.

The aging pass runs on hooked photo/Darkroom renders before frame borders; images with either dimension below 160 px are skipped. With randomization off, the seed is intended to keep aging stable for the same shot; with it on, successive previews and exports may differ. Changes apply on the next relevant render, not retroactively to exported files.

![Synthetic comparison of profiles and isolated effects](images/analog-profiles.png)

The image compares a synthetic scene with the three profiles and individual effects at 100% intensity and fixed seed in a JVM rendering test; it is not a real-device photo comparison. The 1.7.1 rendering hook was adapted to NeoFilm's optical post-pass structure. Individual GPU/CPU render branches have not been separately logged as tested on every target.

## 7. Free-only mode

**Settings → FilmCraft → FREE-ONLY MODE** (requires `Free-only mode`). This feature hides unavailable premium UI; it does not grant or fake paid entitlements. Its decluttering rules pause when NeoFilm reports a real Pro entitlement. Restore Purchases remains outside the hiding rules; signing and installation conditions may affect purchase functionality.

| Setting | Intended behavior when enabled for a non-Pro user |
|---|---|
| Enable Free-only mode | Master toggle for the eight rules below. |
| Hide Pro promotional popups | Suppresses automatic/onboarding and unsolicited paywall navigation while preserving onboarding-to-camera navigation. |
| Hide upgrade banners | Hides the prominent NeoFilm Pro upgrade card in Settings. |
| Hide locked film presets | Filters locked film stocks and now-empty moods in Camera and Darkroom selectors; preserves free/custom recipes. |
| Hide unavailable Recipe Lab controls | Hides Pro-only Import LUT and hides SAVE after the one free native custom recipe slot is used. |
| Hide unavailable Darkroom features | Hides Pro-only Import .CUBE LUT; leaves unrelated menu actions intact. |
| Hide prominent upgrade buttons | Hides locked Custom Stamp and premium body finish, shutter button, LCD counter and shutter sound style controls where hooked. |
| Remove redundant premium badges | Hides hooked crown/badge graphics and gold PRO pills. |
| Remove empty spaces | Collapses associated spacers, dividers and empty carousel slots where hooked. |

All nine switches are on by standard default. Reopen the affected screen or restart NeoFilm after changes to refresh cached Compose lists; some gates apply on the next composition/action. The native style carousel layout changed in 1.7.1, and the implementation was adapted accordingly. A completely gap-free UI in every screen or full purchase restoration is not independently established.

## 8. FilmCraft Color Lab

Enable the optional **FilmCraft Color Lab** patch in Morphe (off by default in the patch catalog). Open **Settings → FilmCraft → COLOR LAB**. The FilmCraft settings dependency is included automatically.

| Look | Character |
|---|---|
| Amber Dusk | Warm amber midtones with gentle contrast |
| Rain Glass | Cool blues and stronger contrast |
| Soft Jade | Soft contrast and green midtones |
| Dune Print | Muted colors with a warm, soft finish |
| Silver Salt | High-contrast monochrome at 100% strength and neutral warmth |

In Camera, open the film selector → **FilmCraft**. In Darkroom, open the film picker (grid or strip) → **FilmCraft**. Select a canister to use its original LUT look. Canister colors are representative swatches; view the actual image in Camera or Darkroom. Choosing an official stock returns that screen to its native rendering.

| Control | Range / standard initial value |
|---|---|
| Enable Color Lab | On/off; on when installed |
| Show FilmCraft filters in native film selectors | On/off; on |
| Film look | Off or one of five looks; Off by default |
| Strength | 0–100%; 75% |
| Warmth | −100 to +100; 0 |
| Fade | 0–100%; 0% |

The default master switch being on does not mean a grade is active: choose a look first. Strength blends from the neutral starting point, warmth shifts midtones, fade lifts blacks. Native LUT intensity independently scales the selected stock's LUT. Changes apply on the next render; preview and export appearance can vary with device/render path.

Hiding the native FilmCraft filters removes the category/cards from the pickers rather than acting as the master effect switch. Turning Color Lab off requests Original in active Camera or Darkroom views using a FilmCraft stock. Reopen the picker if the list has not refreshed.

**Save recipe** stores the current look, strength, warmth and fade in one of three local FilmCraft slots, asking before overwriting. **Load recipe** lists occupied slots with their original numbers. These are distinct from NeoFilm's native Recipe Lab slots. **Reset Color Lab settings** restores the master switch, visibility and active controls to defaults without deleting the saved recipes; the global FilmCraft reset also preserves those slots. Recipe persistence does not guarantee survival of clearing data or uninstalling.

## Updates & Compatibility

Included with **FilmCraft settings**, not a ninth selectable patch. Open **Settings → FilmCraft → UPDATES & COMPATIBILITY** to see installed NeoFilm, FilmCraft version, supported builds, compatibility status and links to NeoFilm on Google Play, FilmCraft releases and compatibility documentation.

**Remind once per version** is off by default. When on, after tapping Later on an optional NeoFilm update prompt, FilmCraft can skip repeat automatic optional notices for the same dismissal key. It is designed to retain manual update checks, new-version notices, required/immediate update flows, active downloads and pending installation prompts. It is not a blanket update blocker and does not classify update security: NeoFilm supplies no security-release classification metadata. Leave it off if you prefer repeated optional reminders. Reset FilmCraft settings turns it off again.

The exact timed dismissal, manual-check and Play update state scenarios are checklist items, not separately recorded device results for every target. The in-app compatibility documentation link in v1.4.0 points to the repository's `dev` branch; the [release-tagged compatibility page](https://github.com/Idoatelunch/Craft/blob/v1.4.0/docs/COMPATIBILITY.md) is the original snapshot, and [the maintained compatibility page](COMPATIBILITY.md) contains the current documentation.

## Further help

- [Installation and data protection](INSTALLATION.md)
- [Compatibility and verification](COMPATIBILITY.md)
- [Testing checklist](TESTING.md)
- [FilmCraft v1.4.0 release](https://github.com/Idoatelunch/Craft/releases/tag/v1.4.0)

For bug reports, include the exact NeoFilm version/build, FilmCraft version, Android version, device, enabled patches and steps to reproduce. Do not share proprietary APKs, signing keys, private photos or personal data.
