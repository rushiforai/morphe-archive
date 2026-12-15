# Save Instants

A standalone [Morphe](https://github.com/MorpheApp) patch for Instagram. It keeps the Instants you
receive on your phone while you view them, and adds a **Save Instants** page to Instagram's own
Settings and activity screen where you can browse them, download them and choose whose Instants to
keep.

It started as a patch inside a personal fork of [HushGram](https://github.com/SysAdminDoc/HushGram)
and was split out so it can be installed on its own, next to upstream HushGram or without it, with no
fork to keep in sync.

## What it does

* Adds a **Save Instants** row at the top of *Settings and activity*. It opens a small menu:
  * **Save Instants** turns capture on or off. Capture starts off.
  * **Keep Instants offline** automatically saves private media copies when capture is on. You can
    also keep individual Instants offline from the vault.
  * **Saved Instants** has grid and list views, search, grouping, favorites, and storage cleanup.
    Long-press to select Instants for bulk offline saving, gallery downloads, or deletion. Age
    cleanup and storage trimming preserve favorites.
  * **Capture Instants from** limits capture to the usernames you enter. An empty list includes everyone.
  * **Export vault backup** and **Restore vault backup** move saved Instants between installations.
  * **Licenses** shows the open-source notices.
* A round **download button over Instagram's Instants viewer**, left of its grid icon, saves the Instant on
  screen in one tap. It is best effort: where an Instagram build changes the viewer, the patch still applies
  without it, warns in the patch log, and the menu row says it is unavailable. It can be switched off in the menu.
* **Gallery button on Instants camera** adds a picker for photos and videos of up to 6.5 seconds.
  Turn it on in Save Instants, pick your media in the camera, then tap the shutter for a photo
  or hold it for a video. Long-press the gallery button to clear the selection. The patch finds
  the camera hooks by their bytecode structure and marks the switch unavailable if they change.
  The feature is adapted from [Meta Patches](https://github.com/hemk651/meta-patches).
* While capture is on, an Instant you view is recorded. Nothing is captured from Instants you don't open.
* **Download** saves to `Pictures/Instants` or `Movies/Instants` in your gallery.

## Keep your vault through a reinstall

Before uninstalling Instagram or clearing its app data, open **Save Instants → Export vault backup**
and save the ZIP in Downloads or another location in Files. Export includes offline media, senders,
dates, and favorites. It tries to fetch media for entries that only have a link and reports how many
entries have media in the ZIP. Keep a fresh backup after capturing more Instants.

On the new installation, open **Save Instants → Restore vault backup** and select the ZIP. Restore
merges with any Instants already in the vault. Entries whose links had expired before export can
still show their saved metadata.

## Add it to Morphe

**On your Android phone, open this link and tap *Open in Morphe*:**

### [Add Save Instants to Morphe](https://morphe.software/add-source?github=AAK1767/SaveInstants)

That adds this repository as a patch source, so Morphe Manager can also offer you each new version.

If the link doesn't open Manager, add the source by hand, either way:

* In Morphe Manager, **Settings > Sources**, add `AAK1767/SaveInstants`; or
* use the source URL `https://raw.githubusercontent.com/AAK1767/SaveInstants/main/patches-bundle.json`.

Then:

1. Pick your Instagram APK (the supported version is below).
2. Select the **Save Instants** patch and tap **Patch**.
3. Install the result, then open Instagram's **Settings and activity**: the **Save Instants** row is at the top.

Notes:

* **Morphe Manager 2.6.0.** This bundle is built on Morphe patcher 2.4.0, which is what the stable Manager 2.6.0
  bundles. A Manager that bundles an older patcher will refuse it.
* **Install over stock Instagram:** Android won't put a patched app over the original, so uninstall the stock
  one first. Keep Manager's signing key after your first patch (back it up), because every update has to be signed
  with the same key to install over the last.
* **Shows as "unnamed" or "couldn't find the patch metadata"?** The repository needs `patches-list.json` and a
  GitHub release carrying `patches-<version>.mpp`; see *Releasing* in [docs/UPDATING.md](docs/UPDATING.md).
  Meanwhile you can build the bundle yourself (below) and load it in Manager as a local bundle.

The newest supported Instagram build is **458.0.0.58.163** (arm64-v8a, build **386421780**).
See [patches-list.json](patches-list.json) for all listed builds and [docs/UPDATING.md](docs/UPDATING.md)
for how to check another build.

## Building

Needs a JDK (21 or newer), the Android SDK (path in `local.properties`, `sdk.dir=...`) and Python 3.

```powershell
.\scripts\build.ps1            # wiring check, unit tests, then the bundle
.\scripts\build.ps1 -Offline   # same, from the local Gradle cache
```

The bundle is written to `patches\build\libs\patches-<version>.mpp`.

Morphe's Gradle plugin refuses to configure without GitHub credentials for its package registry.
`build.ps1` sets placeholder values, which is enough once the dependencies are cached. On a machine
with an empty cache, use a real token (`GITHUB_ACTOR` / `GITHUB_TOKEN`).

## Layout

```
patches/        the Kotlin patch (what is changed in Instagram)
  .../saveinstants/   the patch: media bridges, Instant hook, settings row, extension hookup
  .../misc/extension/ HushGram's bytecode-search helpers (kept identical to upstream)
  .../util/           HushGram's register-safety utilities (kept identical to upstream)
extensions/instagram/   the Java that runs inside Instagram (vault, pages, saving)
scripts/        build.ps1, patch-apk.ps1, check-wiring.py, dex.ps1 (search Instagram's code, no jadx needed)
docs/UPDATING.md        keeping it working on new Instagram versions
```

## Differences from the HushGram fork it came from

* One patch, one menu; no other HushGram setting is needed or present.
* English only (HushGram's translation table was not carried over).
* Downloads use a deliberately small saver: one file per Instant into the gallery, named
  `instant_<user>_<time>_<id>`. HushGram's quality choice, folder templates and DASH joining are not part of it.
* The capture database keeps its original name, `hushgram_instants.db`, so Instants captured by the
  old fork are still there after switching.

## License

GNU General Public License v3.0, with the additional Section 7 terms that apply to Morphe-derived
projects. See [LICENSE](LICENSE) and [NOTICE](NOTICE). This project is built on HushGram, Hushfacebook,
hushfeed and Piko, whose notices are reproduced in NOTICE and shown in the app under
*Save Instants > Licenses*.

Save Instants is an unofficial modification and is not affiliated with or endorsed by Instagram or Meta.
