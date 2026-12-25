# Getting started with Craft

Craft is an unofficial Morphe-compatible patch collection. The [v1.5.0 unified bundle](https://github.com/Idoatelunch/Craft/releases/tag/v1.5.0), published December 19, 2026, targets NeoFilm (FilmCraft) and Spotify (SongCraft); it does not distribute either original app. The FilmCraft feature baseline is v1.4.0, released December 6, 2026.

## Moving from FilmCraft to Craft

The existing GitHub repository was renamed from `Idoatelunch/NeoFilm-patches` to [`Idoatelunch/Craft`](https://github.com/Idoatelunch/Craft). Historical releases and tags remain in the same repository. Existing installed patched apps are not automatically changed.

Existing Morphe sources were reported to update automatically after the rename, and the updated community catalog is available. If your source already loads v1.5.0 and shows both apps, you do not need to add it again. Old raw GitHub metadata URLs may stop working in the future; if your source shows **Metadata N/A** or remains on v1.4.0, follow these migration steps:

1. Open Morphe and add the **Craft — Creative Patches** source from its catalog or use [Add Craft to Morphe](https://morphe.software/add-source?github=Idoatelunch/Craft). You can also enter `Idoatelunch/Craft` using Morphe's remote-source controls.
2. Confirm that the source loads v1.5.0 and lists both NeoFilm and Spotify.
3. If **Bring new apps** is disabled, open the source's **Apps** list and enable Spotify (which may show a **New** badge).
4. Remove the old FilmCraft / NeoFilm-patches source only after confirming that the replacement works. Do not uninstall NeoFilm or clear its data to migrate a source.

## FilmCraft requirements

- Android 8.0 (API 26) or newer. Some controls, such as MediaStore relative album selection (Android 10+) and Camera2 Extensions diagnostics (Android 12+), depend on the Android API and hardware.
- An authorized installation of NeoFilm — Vintage Film Camera, package `com.zerodev.neofilm`, and appropriate distribution permissions.
- A supported exact NeoFilm version and build:

| NeoFilm | Version code | Craft v1.5.0 / FilmCraft v1.4.0 |
|---|---:|---|
| 1.6.5 | 52 | Supported |
| 1.6.6 | 53 | Supported |
| 1.7.1 | 55 | Supported |

Other versions/builds, including versions between those listed, are not supported. The release catalog declares these targets for all eight public photography patches. It does not establish device testing for all CPU architectures or Android versions.

Use [Add Craft to Morphe](https://morphe.software/add-source?github=Idoatelunch/Craft) to add the remote source, or download the published unified v1.5.0 bundle [`patches-1.5.0.mpp`](https://github.com/Idoatelunch/Craft/releases/download/v1.5.0/patches-1.5.0.mpp) from [Craft releases](https://github.com/Idoatelunch/Craft/releases). The earlier [FilmCraft v1.4.0 release](https://github.com/Idoatelunch/Craft/releases/tag/v1.4.0) contains `patches-1.4.0.mpp` for NeoFilm only. Both releases retain the three listed NeoFilm targets; no separate version-specific FilmCraft download is required. The NeoFilm input is identified as XAPK in the [release catalog](https://github.com/Idoatelunch/Craft/blob/v1.4.0/patches-list.json). Consult your authorized distributor and [Morphe](https://github.com/MorpheApp) for supported installation procedures. Do not substitute a random modified APK for the authorized input.

## Protect your data before changing an installation

Export or otherwise back up any important photos, unfinished edits and film recipes before installing, upgrading or returning to stock NeoFilm. Also preserve any FilmCraft settings/recipe information you need. The three Color Lab recipe slots are local app data, not a backup service.

Android requires the same signing identity for an in-place update. Switching signing identities may require uninstalling the app, which can remove app-private data. Clearing app storage can have the same consequence. Exported shared-gallery photos may remain, but do not rely on that as your backup. A same-key in-place upgrade was reported to preserve data for the v1.3.0 baseline; the v1.4.0 per-target upgrade/data-preservation checklist is not separately logged. Do not assume a particular upgrade path is safe merely because its target is supported.

Existing NeoFilm Pro/VIP purchases and Restore Purchases may not work in re-signed installations. FilmCraft includes a required internal PairIP startup compatibility dependency, applied automatically with its public photography patches; it is not a separate selectable feature. The changed signing identity can affect Google Play licensing and billing. FilmCraft does not grant NeoFilm Pro or VIP entitlements. If legitimate purchases are important to you, confirm support with the publisher or authorized distributor before changing your installation.

## After authorized installation

1. Confirm that the installed NeoFilm version/build matches the table above and that the application starts normally.
2. Open **NeoFilm → Settings → FILMCRAFT → FilmCraft**. The card is immediately before Capture Engine. Older targets show **◈ FilmCraft / ✦ OPEN**; 1.7.1 uses **FilmCraft / OPEN**.
3. Open **Updates & Compatibility**. Verify **FilmCraft version** matches the installed bundle's version, **Installed NeoFilm** matches your version/build and **Compatibility** says Supported. This is a package/version/build match, not a complete device self-test.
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

[Craft releases](https://github.com/Idoatelunch/Craft/releases) · [User guide](USER_GUIDE.md) · [Compatibility](COMPATIBILITY.md)

## SongCraft installation considerations

- Use the exact authorized Spotify `9.2.4.2644` APK (build `148916300`) with ARM64-v8a support on Android 7.0/API 24 or newer; newer Spotify versions and 32-bit or x86-only devices are not supported by this release.
- In Morphe, use the published Craft v1.5.0 bundle. The downloader patch is on by default, the separate dev clone patch is off by default. The optional clone uses `com.spotify.music.filmcraftdev` rather than the original Spotify package.
- Protect important local files, settings and app data before switching signing identities; uninstalling or clearing storage may erase app-private data. Stock Spotify's own offline cache is not portable local audio. The clone has independent app data; it is not an account protection guarantee.
- Modified Spotify installations can affect account access. Use authorized testing arrangements and comply with service terms. Do not assume your important or Premium account is safe in a modified installation.
- SongCraft has no bundled audio sources. Use only audio and provider extensions you have the right to use. The audio-read permission enables local playback; third-party extension code and network services are not audited or guaranteed by Craft.

See [SongCraft usage and limitations](SONGCRAFT.md) and [compatibility](COMPATIBILITY.md).
