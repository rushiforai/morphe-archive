# Troubleshooting

Common issues and confirmed workarounds for Bettercord Patches.

## Startup crash: `AppState` TurboModule not found (`#74`, `#76`)

**Symptom:** Discord crashes immediately on launch before Bettercord initializes (`AppState` TurboModule not found), often with 32-bit `lib/arm` libraries installed on a 64-bit (`arm64-v8a`) device.

**Workaround:**
1. Download the Discord `.apkx` bundle instead of a split `.apkm` if possible.
2. In **Morphe Manager**, enable **"Optimize for device architecture"** before patching.
3. Perform a clean install (or clean mount for root users) of the newly patched APK.

## Bettercord section or saved settings disappear after restart (`#67`, `#82`)

**Symptom:** After restarting Discord, the Bettercord section disappears from Settings or customizations appear reset.

**Likely causes:**
- **Project Phoenix switch:** Discord can switch into its new Rust-based **Phoenix** UI on restart, which replaces React Native so classic Bettercord screens cannot load. Clearing app data temporarily returns to classic Discord, or enable the opt-in **Stay on classic Discord** patch (off by default so Phoenix Runtime & Hub stays unlocked).
- **Older builds (`v0.0.14-beta.3` or earlier):** An older `global.__c()` bug could wipe Metro's module map and clear logs on restart. Update to `v0.0.14-beta.4` or newer.

## Display Name Style fonts not showing (`#50`)

**Symptom:** Custom Display Name Style fonts fall back to the regular Discord UI font in the You bar or profile sheet.

**Fix / Checklist:**
1. Update to **`lab58` / `v0.0.14-beta.6`** or newer (fixes `cleanUsernamesPrimaryInfo` stripping `pendingDisplayNameStyles` when `cleanUsernamesFlair` is on).
2. Check **Hide profile cosmetics → Display name fonts** — older builds may have persisted `hideCosmeticsDisplayNameFonts: true` inside `bettercord-settings.json`. Toggle it **OFF** if Hide Profile Cosmetics is enabled.
3. If using **System Font**, custom Display Name Style fonts are skipped automatically; check `BettercordFont` lines in the Troubleshooting report if a specific font is still overridden.

## Missing or quiet voice channel join/leave SFX on sideloaded builds (`#88`)

**Why:** Sideloaded `.apkm` / `.xapk` builds can lose or muffle stock VC join/leave cues on some ROMs (even without Bettercord patches).

**Workaround:** Enable **Voice Options** to adjust join/leave chimes and leave soundboard cues, or attach a fresh **Troubleshooting report** if testing a custom SFX build.

## Quest Web Runners / desktop quests skipped (`#81`, `#57`)

**Symptom:** Certain quests do not auto-complete or show store errors.

**Why:** Under **Quest Safe Mode**, desktop-only tasks (e.g. `PLAY_ON_DESKTOP`, `PLAY_ON_DESKTOP_V2`, `STREAM_ON_DESKTOP`, `STREAM_ON_DESKTOP_V2`) are intentionally skipped to reduce account-flag / auto-logout risk. Only safe mobile-compatible tasks run when Safe Mode is enabled.

## Patched Discord hangs on first boot (`#77`)

**Workaround:**
1. Try patching cleanly with the latest stable Morphe Manager (`2.12.0+`).
2. If it still hangs, temporarily disable **Remove Anything > Your Profile > Quests banner** and re-patch.
3. Include a fresh **Troubleshooting report** from inside Bettercord settings if filing an issue so stale logs from older versions don't obscure the crash.
