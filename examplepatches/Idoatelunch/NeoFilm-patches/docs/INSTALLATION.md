# Getting started with FilmCraft v1.4.0

Released December 6, 2026. FilmCraft is an unofficial Morphe-compatible patch collection; it is not a standalone camera app and does not distribute NeoFilm itself.

## Requirements

- Android 8.0 (API 26) or newer. Some controls, such as MediaStore relative album selection (Android 10+) and Camera2 Extensions diagnostics (Android 12+), depend on the Android API and hardware.
- An authorized installation of NeoFilm — Vintage Film Camera, package `com.zerodev.neofilm`, and appropriate distribution permissions.
- A supported exact NeoFilm version and build:

| NeoFilm | Version code | FilmCraft v1.4.0 |
|---|---:|---|
| 1.6.5 | 52 | Supported |
| 1.6.6 | 53 | Supported |
| 1.7.1 | 55 | Supported |

Other versions/builds, including versions between those listed, are not supported. The release catalog declares these targets for all eight public photography patches. It does not establish device testing for all CPU architectures or Android versions.

Use the [official FilmCraft v1.4.0 release](https://github.com/Idoatelunch/NeoFilm-patches/releases/tag/v1.4.0) for the released patch bundle `patches-1.4.0.mpp`. One bundle targets all three versions; no separate version-specific FilmCraft download is required. The NeoFilm input is identified as XAPK in the [release catalog](https://github.com/Idoatelunch/NeoFilm-patches/blob/v1.4.0/patches-list.json). Consult your authorized distributor and [Morphe](https://github.com/MorpheApp) for supported installation procedures. Do not substitute a random modified APK for the authorized input.

## Protect your data before changing an installation

Export or otherwise back up any important photos, unfinished edits and film recipes before installing, upgrading or returning to stock NeoFilm. Also preserve any FilmCraft settings/recipe information you need. The three Color Lab recipe slots are local app data, not a backup service.

Android requires the same signing identity for an in-place update. Switching signing identities may require uninstalling the app, which can remove app-private data. Clearing app storage can have the same consequence. Exported shared-gallery photos may remain, but do not rely on that as your backup. A same-key in-place upgrade was reported to preserve data for the v1.3.0 baseline; the v1.4.0 per-target upgrade/data-preservation checklist is not separately logged. Do not assume a particular upgrade path is safe merely because its target is supported.

Existing NeoFilm Pro/VIP purchases and Restore Purchases may not work in re-signed installations. FilmCraft includes a required internal PairIP startup compatibility dependency, applied automatically with its public photography patches; it is not a separate selectable feature. The changed signing identity can affect Google Play licensing and billing. FilmCraft does not grant NeoFilm Pro or VIP entitlements. If legitimate purchases are important to you, confirm support with the publisher or authorized distributor before changing your installation.

## After authorized installation

1. Confirm that the installed NeoFilm version/build matches the table above and that the application starts normally.
2. Open **NeoFilm → Settings → FILMCRAFT → FilmCraft**. The card is immediately before Capture Engine. Older targets show **◈ FilmCraft / ✦ OPEN**; 1.7.1 uses **FilmCraft / OPEN**.
3. Open **Updates & Compatibility**. Verify **FilmCraft version** is 1.4.0, **Installed NeoFilm** matches your version/build and **Compatibility** says Supported. This is a package/version/build match, not a complete device self-test.
4. Configure the installed photography features. Keep the FilmCraft settings patch installed if you want the in-app panel. Color Lab is optional and off by default in the patch catalog; its patch includes FilmCraft settings as a dependency. Other uninstalled feature sections will not appear.
5. For hardware diagnostics, use **FilmCraft → Camera hardware** if installed. The additional shortcut is **Settings → About & Support → VERSION** on 1.6.5/1.6.6, and the **NEOFILM version footer** at the bottom of Settings on 1.7.1.

In-app changes persist across restarts; the FilmCraft-only reset does not reset NeoFilm's own settings or remove exported photos, saved Color Lab recipes or the export sequence counter. It restores most patch-time defaults, with Analog specifically returning to Authentic/50% master/100% individual levels. It does not protect against uninstalling or clearing storage. See the [user guide](USER_GUIDE.md) for defaults, navigation and timing.

## Troubleshooting

- **Unsupported / Unverified:** Check the exact package, version and build, and use the release's supported targets. Do not assume a newer NeoFilm version is compatible.
- **No FilmCraft card:** Confirm the settings patch was included. Color Lab includes that dependency, but other feature patches need not install the panel automatically.
- **Missing feature section:** Check that the relevant patch is installed using About FilmCraft → Installed patches. Reopen the screen if a native UI list has not refreshed.
- **Camera information shortcut missing:** Check the installed hardware patch and the version-specific navigation above.
- **App fails to start, update fails, or purchase/restore fails:** Check version and signing compatibility and consult the publisher or authorized distributor. Do not uninstall or clear app data before protecting your data.
- **Unexpected photo export behavior:** Check the filename preview, Android version and album validity. Test a disposable photo first. JPEG quality is not a RAW quality control and does not apply to all export paths.

The maintainer reported successful device testing for all three release targets, but the full per-feature checklist and purchase/restore behavior are not separately verified. See [compatibility](COMPATIBILITY.md) and [testing](TESTING.md).

When reporting a problem, include your exact NeoFilm version/build, FilmCraft version, device, Android version, Morphe version if relevant, installed patches, steps to reproduce and the exact error. Do not upload proprietary APK/XAPK files, signing keys, private photos, personal data or unredacted logs containing such information.

## Returning to stock NeoFilm

Back up your photos, edits, recipes and any other important app data before changing installations. Follow NeoFilm's [official Google Play listing](https://play.google.com/store/apps/details?id=com.zerodev.neofilm) or the publisher's authorized installation guidance. A signing-identity change can require uninstalling the current app and may remove app-private data. Restoring purchases or local recipes is not guaranteed simply by returning to stock.

[FilmCraft releases](https://github.com/Idoatelunch/NeoFilm-patches/releases) · [User guide](USER_GUIDE.md) · [Compatibility](COMPATIBILITY.md)
