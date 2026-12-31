<p align="center">
  <img src="docs/assets/brand/banner.png" alt="Google Photonest — unofficial Morphe patch bundle for the Google Photos app" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/likhsout/google-photonest/releases/latest"><img src="https://img.shields.io/github/v/release/likhsout/google-photonest?label=release&color=F6A13A" alt="Latest release" /></a>
  <a href="https://github.com/likhsout/google-photonest/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/likhsout/google-photonest/ci.yml?branch=main&label=CI" alt="CI status" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-1F7A62" alt="GPL-3.0" /></a>
  <img src="https://img.shields.io/badge/Google%20Photos-8.0.0%20%E2%80%93%208.4.0-D9562B" alt="Google Photos 8.0.0 – 8.4.0" />
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=likhsout/google-photonest&name=Google%20Photonest">
    <img src=".github/assets/add-to-morphe.svg" alt="Add Google Photonest to Morphe Manager" height="52" />
  </a>
</p>

# Google Photonest

Google Photonest is a patch bundle for the Google Photos Android app, used with [Morphe Manager](https://morphe.software). You pick a stock Google Photos APK, choose the patches you want, and Morphe builds your patched copy on your own phone.

This repository ships source code and `.mpp` patch bundles only. It never ships a patched APK.

> **Unofficial.** Not a Google product, and not affiliated with or endorsed by Google, the Morphe project, Morphe Google Photos or GPhotos Ultimate. "Google" in the name only says which app it patches. It has no connection to Google Nest.

## What you get

Everything lives in one place inside the app: **Google Photos → Settings → Morphe Settings**.

| Area | What it does |
|---|---|
| **Backup & storage** | Device spoofing for Pixel backup behaviour, DCIM and folder backup control, a read-only Storage Rescue planner, and a Storage & Library card that shows device free space and, on request, estimated cloud and library totals from the local Photos database |
| **Network** | Optional full-speed background transfer with 1 h / 3 h timed boosts, a schedule window and Wi-Fi, charging and thermal guards |
| **Library & timeline** | Timeline folder filter, external storage and USB media scanner, Library Power smart views, date-drift preview and manifest export |
| **Privacy** | Telemetry and analytics removal, share-link and EXIF/GPS scrubbing |
| **Interface** | Dynamic color switch, AMOLED dark theme, floating tab bar, custom branding, Comfort & Cleanup declutter filters |
| **Tools** | Google Photos toolkit, flag manager with snapshots and diff, backup health ledger, AI model download helper |

Two rules the bundle follows:

- **Stock by default.** The add-on engines (full-speed network, backup health, Storage Rescue, Library Power, Comfort & Cleanup) are off until you turn them on, and do no background work while off.
- **Estimates are labelled as estimates.** Storage Rescue and the storage card are read-only. Nothing claims bytes were freed.

## Install

1. Tap **[Add to Morphe Manager](https://morphe.software/add-source?github=likhsout/google-photonest&name=Google%20Photonest)**, or in Morphe Manager go to **Settings → Sources** and add the GitHub repo `likhsout/google-photonest`.
2. Select a stock Google Photos APK (`8.0.0.1011730683` to `8.4.0`) and the patches you want.
3. Non-root: install [Morphe MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases) and keep **MicroG support** on. Root with real Play Services: turn **MicroG support** off.
4. Patch, install, then open **Google Photos → Settings → Morphe Settings**.

Morphe Manager reads [`patches-bundle.json`](patches-bundle.json) from `main`, so new releases show up there as updates.

**Package name.** The **MicroG support** patch has a preset list and a free-text **Custom package name** option. If the text field is filled in, it wins over the preset.

## Patches

<!-- PATCHES_START -->
Currently **`19` patches** across **1 package** — full details and options in [**`PATCHES.md`**](PATCHES.md). · **v2.0.0** (`main`)

| # | App | Patches | Versions | Package |
|---:|---|---:|---|---|
| 1 | [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 19 | `8.3.0.1032258758`, `8.0.0.1011730683` (stable)<br><sub>+ 9 experimental (`8.1`–`8.4`)</sub> | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
<!-- PATCHES_END -->

## What changed in this repository

Google Photonest continues GPhotos Ultimate from its `v1.2.2`. Added here so far:

- Morphe Settings regrouped into seven sections, with a search bar and a Settings / Toolkit / Queue switcher
- Storage & Library card
- Dynamic color switch
- Free-text custom package name option
- Fix: only the active timed-boost chip is highlighted
- Custom branding: "Icon style" option with the Photonest Original icon
- In-app icon switcher (added in `v1.9.0`; switching, Apply & Restart and the Recents entry were tried on one real phone (Photos 8.0.0, Android 17)): with Custom branding applied, Morphe Settings gets an **App icon** row that switches the launcher icon between nine extra pinwheel styles without re-patching (Android 8+). The launcher entry moves to a launcher alias, so an existing home-screen shortcut may need to be added again. While another icon is chosen the launch screen is plain and Photos' own top-bar pinwheel is hidden, because both are fixed when the app is patched (both were seen on that phone)
- Morphe Settings redesign (added in `v1.9.0`, tried on one real phone): categories are closed when you open the screen and show a one-line summary of what is on, **Favorites** holds up to 8 rows you pin by press-and-hold, and rarely used rows sit under **Advanced**. Categories you open stay open only until Google Photos is closed
- Fix: the Toolkit failed to open (found on a real phone)
- Fix: Morphe Settings no longer draws under the camera cut-out
- Fix: AI model seeding with custom package names of any length
- Fix: the "Decouple DCIM folders" switch is back in Morphe Settings (it was lost in an earlier merge)
- Fix: settings rows are hidden when their patch is not included
- Backup Health: "Not backed up" list (local items with no cloud copy, the likely reason) with retry through Photos' own Back up now scheduler. Off by default. The list has run on one real phone (Photos 8.3.0); the uploads a retry starts are not confirmed on a device yet. Each listed item also has an **Open** button that shows it in Google Photos' own viewer (added in `v1.9.0`, not yet tried on a device)
- Backup delay & guards (added in `v1.9.0`; the settings were opened on one real phone, the holding itself is not confirmed on a device): hold new photos and videos for 30 minutes to 24 hours before automatic backup, and optionally back up only on Wi-Fi or only while charging. Off by default. Backing up a single item by hand is not held, and held items upload the next time Photos checks for backup work, which can be later than the delay you pick
- Backup history (added in `v1.9.0`; the first day's entry was seen on one real phone, the chart and the retry follow-up are not confirmed on a device): with Backup Health on, a 30-day record kept on the device of how many items had no cloud copy on each day you opened Google Photos, a small bar chart of those counts, what became of each retry you started, and the names of retried items that are still waiting. The count is taken once shortly after Photos opens; nothing runs while Photos is closed
- "Decouple DCIM folders" now takes effect as soon as it is switched: items already indexed in DCIM subfolders are moved in or out of Camera and the library refreshes (checked on one real phone, Photos 8.3.0)
- Toolkit: the "Select Albums" list has a search box (shown from 7 albums) and lists ticked albums first
- Toolkit shortcut in albums: a Toolkit button in an album's top bar that opens the Toolkit with that album already ticked. **Off by default** — turn it on or off in Morphe Settings → Tools, AI & Diagnostics → "Toolkit shortcut in albums", then reopen the album. It is hidden while a single photo or video is open. Tried by the maintainer on a real device with Photos `8.0.0` and `8.4.0`; `8.1`–`8.3` not checked
- MicroG provider option (added in `v1.7.0`): `gms-provider` on **MicroG support** lets you choose between legacy MicroG-RE / ReVanced (`app.revanced`, default) and Morphe MicroG 8.0+ (`app.morphe`)
- Redesigned **About** section (added in `v1.10.0`): renamed from `About Morphe`, with a single-line version pill and tap-to-copy build summary, distinct icons, **Developer**, **GitHub Repository**, **Project Website**, **Report an Issue**, and a **Credits & License** dialog; **Export settings** and **Import settings** moved to **Advanced**
- Patch consolidation (added in `v2.0.0`): reduced from **22 to 19 patches** — `Flag Snapshots & Diff` and `Comfort & Cleanup` folded into **Phenotype flag manager**, and `Storage Rescue Planner` folded into **Backup Health & Pipeline Ledger** (all three stay **OFF by default** in Morphe Settings). Patched and confirmed working on one real phone (HONOR `DNY-NX9`, Android 17, Photos `8.0.0`)

Full history is in [CHANGELOG.md](CHANGELOG.md).

## How far it has been tested

| Check | Status for this repository |
|---|---|
| Offline regression suites (`tests/security`, `tests/fixes`, `tests/ultimate`) | Pass, run in CI on every push |
| Gradle build, JUnit, AnimalSniffer API 23 check | Pass in CI |
| Patch binding against real stock APKs | `v1.4.2` build passed on one stock APK, Google Photos `8.4.0.1038368332`. `8.0.0` and `8.3.0` not re-run here (last run by GPhotos Ultimate for its `v1.2.1`) |
| Emulator end-to-end | **Not re-run here.** Last run by GPhotos Ultimate for its `v1.2.1` (Android 10, Photos `8.0.0` and `8.3.0`) |

Treat the releases here as tested by automated suites, not yet on a device matrix. Informal use on one real phone found the Toolkit crash that was fixed in `v1.4.1`; the `v1.9.0` settings redesign and icon switcher were tried on the same phone, and its Custom branding changes were patched against stock `8.0.0`, `8.3.0` and `8.4.0`. Bug reports are welcome in [Issues](https://github.com/likhsout/google-photonest/issues).

## Verify a download

```bash
gh release download --repo likhsout/google-photonest --pattern 'patches-*.mpp' --pattern SHA256SUMS
sha256sum -c SHA256SUMS
gh attestation verify patches-*.mpp --repo likhsout/google-photonest
```

## Screens

These captures come from GPhotos Ultimate `v1.2.1` on an Android 10 emulator. The feature screens are unchanged here; the settings hub has since been regrouped.

| Backup health ledger | Comfort & Cleanup | Storage Rescue | Library Power |
| :---: | :---: | :---: | :---: |
| <img src="docs/assets/screenshots/emu-05-pipeline-ledger.png" width="200" alt="Backup health ledger" /> | <img src="docs/assets/screenshots/emu-06-comfort.png" width="200" alt="Comfort and Cleanup" /> | <img src="docs/assets/screenshots/emu-08-storage-rescue.png" width="200" alt="Storage Rescue planner" /> | <img src="docs/assets/screenshots/emu-09-library-power.png" width="200" alt="Library Power" /> |

## Build from source

```bash
sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh
./gradlew :patches:check :extensions:shared:library:testDebugUnitTest :patches:buildAndroid
```

The Gradle build needs GitHub Packages credentials (`GITHUB_ACTOR` / `GITHUB_TOKEN`). More in [COMMANDS.md](COMMANDS.md), [ARCHITECTURE.md](ARCHITECTURE.md), [docs/TESTING.md](docs/TESTING.md) and [docs/RELEASING.md](docs/RELEASING.md). Some of those documents still describe the GPhotos Ultimate `v1.2.1` state.

## Credits

Nearly all of the code in this bundle was written by the projects it descends from.

| Project | Role |
|---|---|
| [`mjyoke1111/gphotos-ultimate`](https://github.com/mjyoke1111/gphotos-ultimate) | Direct source (taken at `v1.2.2`): the add-on engines, tests, docs and release tooling |
| [`Akash-Sriram/morphe-google-photos`](https://github.com/Akash-Sriram/morphe-google-photos) | The 16-patch base, Morphe Settings and the toolkit |
| [`RookieEnough/De-Vanced`](https://github.com/RookieEnough/De-Vanced) | Original patching foundation |
| [Morphe](https://github.com/MorpheApp) | Patcher, Manager and MicroG-RE |

Who wrote what, and under which terms, is recorded in [NOTICE.md](NOTICE.md) and [ATTRIBUTION.md](ATTRIBUTION.md). If the bundle is useful to you, consider supporting [mjyoke1111](https://buymeacoffee.com/mjyoke1111), [Akash Sriram](https://github.com/Akash-Sriram) and [Morphe](https://github.com/MorpheApp).

## License

[GPL-3.0](LICENSE) with the additional Section 7 terms described in [NOTICE.md](NOTICE.md). Security reports: [SECURITY.md](SECURITY.md).
