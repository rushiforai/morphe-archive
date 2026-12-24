# Google Photos patches

Google Photos patches for use with [Morphe](https://morphe.software): unlimited backup, GmsCore (MicroG) support, a storage toolkit, a true-black theme, a timeline folder filter and custom branding.

[![Build](https://img.shields.io/github/actions/workflow/status/Airstrike200/google-photos-patches/build.yml?style=for-the-badge&label=build)](https://github.com/Airstrike200/google-photos-patches/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/Airstrike200/google-photos-patches?style=for-the-badge&label=release)](https://github.com/Airstrike200/google-photos-patches/releases/latest)
[![License: GPLv3](https://img.shields.io/badge/License-GPLv3-green?style=for-the-badge)](LICENSE)

This is a Google Photos–only fork of [kasimeka/morphe-patches](https://github.com/kasimeka/morphe-patches) v1.3.1. See [Changes from upstream](#changes-from-upstream).

## Install

1. Publish this repository and a release (see [Publishing a release](#publishing-a-release)).
2. In Morphe Manager, add `https://github.com/Airstrike200/google-photos-patches` as a remote source, or tap [this link](https://morphe.software/add-source?github=Airstrike200/google-photos-patches) on a device that has Morphe Manager.

The repository root carries the bundle metadata Morphe Manager reads: [`patches-bundle.json`](patches-bundle.json) (version, download URL, release date) and [`patches-list.json`](patches-list.json) (every patch, its options and compatible versions). The release workflow regenerates both.

## Patches

### Google Photos (`com.google.android.apps.photos` · `8.3.0.1032258758`)

Morphe Settings is pulled in automatically whenever a patch needs it.

| Patch | Default | Options | What it does |
|---|:---:|---|---|
| **Unlimited backup** | ON | `default-profile` (`auto` / `pixel-xl` / `pixel-5` / `original`) | Pixel XL/5 bytecode spoofing, Exynos `MediaFormat` fix, Made for You & local creation downloads (`Pictures/Google Photos`). |
| **GmsCore support** | ON | `package-name` (`app.morphe.android.apps.photos`, official, clone, custom) | Non-root MicroG/GmsCore support, push routing, dynamic links, avatar sync, Story fonts, Play Store update blocker, and AI/ML model auto-downloader (toggle in Morphe Settings). Disable for rooted Play Services installs. |
| **Storage toolkit** | ON | — | Free up Google storage, Find duplicates, resumable export queue (details below). |
| **AMOLED dark theme** | ON | — | True `#000000` dark surfaces. |
| **Timeline folder filter** | OFF | — | Allowlist/hide local folders in the main grid (defaults to stock Photos visibility). |
| **Custom branding** | OFF | `app-name`, `change-icon` (`true`) | Custom app label and icons. |

### Storage toolkit

Open it from **Morphe Settings → Storage**.

- **Free up Google storage** — *Photos*: everything that uses storage, one album, or files in a phone folder. *Action*: **Free up storage** (keep a copy on the phone, re-upload it free, then trash the original that used storage) or **Save copies to this phone** (downloads to `Pictures/GooglePhotos_Export`, nothing is deleted).
- **Keep on the copy** — **Favourite**, **Archive** and **Albums** are carried onto the re-uploaded copy so favourites, archived items and album membership survive a free-up.
- **Find duplicates**, **Backup profile**, **AI models**, **Diagnostics**, **Clear duplicate previews**, **Reset saved creations**, **Reset saved stories**, and the **export queue**.

Real Pixel 8/9 Pro users need to switch *Backup Storage Profile* to **Original device** temporarily for cloud Video Boost. *"Free up space"* percentage shows local `/data` usage, not cloud quota.

## Version 1.4.5: stuck re-uploads (Folder source)

Found testing 1.4.3 with the Folder source on 13 files: 8 were queued and `Verify pass` stayed at `waiting=8, uploads={REQUESTED=8}` for 30 minutes. Photos held an upload request for each file but never started an upload. Not yet tested on a device; the cause is not confirmed, so this release both works around the likely ones and logs what Photos knows.

- **Stale requests are asked for again.** A request Photos has not turned into an upload within 5 minutes is withdrawn and requested again by the next pass, up to 3 times per file. The log says so (`Photos did not start N requested uploads within 5 minutes; asking again`). A request left over from an earlier run on the same content (re-upload keys are deterministic) is cleared this way. If a file is still not started after the retries, `Verify pass` adds `still not started after 3 retries=N`.
- **Waiting files are rescanned.** Before, only the export folder was rescanned after the first pass, so a Folder source file Photos had missed was never rescanned again. Now every verify pass asks Android to rescan the files that have no upload yet, wherever they are (at most every 2 minutes), and the Folder source rescans just the files it changed.
- **Per-file upload detail.** For files that are not uploading, the log gets one `Upload detail <name>` line every 5 minutes (and whenever a request is retried): the file's size on disk and in MediaStore, which dedup key Photos' local row for the file holds (`new key`, `old key, not hashed again yet`, `none`), whether the new key has a local row, its backup item, open and cancelled requests, and cloud rows for the new key. Search `Upload detail`.
- Includes everything in 1.4.4.

## Version 1.4.4: clear the queue, clearer confirmations, Folder source fixes

Found while testing 1.4.3 with the Folder source on a 13-file folder (Photos 8.3.0.1032258758, Android 15). Not yet tested on a device.

- **Clear queue.** The Export queue page has a new "Clear queue" row. *Clear finished items* removes items that have nothing left to do (original trashed, original or copy gone, copy kept because the original could not be carried over). *Clear everything* stops the run and empties the queue, after a confirmation: items still waiting for their upload or trash are no longer watched, so their originals are not trashed. Copies already saved are never touched.
- **Confirmations follow the switch.** The Safe Offload confirmation now has a line 6 that says whether local files are left alone, moved to Android's trash once their copy is confirmed, or (switch on, Media management not allowed) left alone because access is missing. The Folder confirmation names the *cloud* original as the one that goes to the Photos trash, and says "Trash local originals" does not apply there, because the Folder source changes files in place and has no separate local original.
- **Folder source names.** Its rows were all called `photo_0.jpg`; they now use the file's own name.
- **Folder source logging.** It logged nothing. It now logs how many files were found, how many have a cloud original using storage, each file it skips and why, and each file it queues. Search `Folder offload`.

## Version 1.4.3: trash local originals (optional)

Found on the third device test (Photos 8.3.0.1032258758, Android 15): the 1.4.2 run worked end to end (trash step, favourite/album carry-over, dates, HEIC names), but the local original files stayed on the phone next to the restored copies, and three of eight were moved to Android's trash by something other than the patch about five minutes after the cloud originals were trashed (most likely Photos syncing the cloud trash).

- **New switch, off by default: "Trash local originals"** on the Free up Google storage page. After a copy is confirmed in the cloud with no storage charged and its cloud original is in Photos' trash, the local file the copy was made from goes to **Android's trash** (kept about 30 days, restorable from the gallery). Nothing is deleted outright.
- It only touches a file the copy was actually made from. An item that had to be downloaded (no usable local file) has no local original recorded and is never touched. The file is left alone if its size changed since it was copied, or if the copy itself is no longer on the phone. The copy stays in the original folder.
- Android lets an app trash files it did not create only with **Media management** access. Turning the switch on opens that system page for Photos; without it the log says so and nothing is touched.
- New log lines (search `Local original`): one per item with the outcome (`Trashed`, `AlreadyTrashed`, `NeedsPermission`, `Failed(...)`, or why it was kept), and `Local originals: N of M still on the phone, in Android's trash [...], gone [...]` whenever that picture changes, so a local file that Photos or the user trashes later shows up with a time.
- The Folder source works on the files in place (it stamps and re-uploads them), so this switch does not apply to it.

Not verified on a device yet: whether Android accepts the trash without a prompt once Media management is allowed for Photos.

## Version 1.4.2: two-hour date shift

Found on the second device test. Photos stores an item's `capture_timestamp` as wall-clock time written as if it were UTC; the real instant is `utc_timestamp`, and `timezone_offset` is the difference. On a device in Cairo every logged item had `capture = utc + 7,200,000 ms`. The toolkit used the stored value as UTC, so a copy without an embedded date (a WhatsApp image) was stamped and dated 2 hours late (2:45 AM became 4:45 AM).

- The stored time is converted to the real instant with the offset column, then the gap to `utc_timestamp`. If neither exists the old behaviour is kept.
- The embedded EXIF time is written as the wall-clock time Photos shows, with that item's own offset.
- Safe Offload now logs a `Verify pass:` line whenever what it is waiting on changes (upload states and how many copies are confirmed in the cloud).

Known: running Safe Offload again on items whose copies were exported before makes byte-identical copies with the same dedup key. If those copies were deleted from Photos, Photos may not upload them again and the item waits (the original stays untouched). Use items that were never exported to test.

## Version 1.4.1: fixes from the first device test

Found on Photos 8.3.0.1032258758 (Android 15). Not yet re-tested on a device.

- **Trash step and favourite/archive carry-over.** Both need Photos' "all features for move to trash" request. The patch looked for it by a class name (`pte`) from an older Photos build, which no longer exists, so every carry-over ended with "Photos could not load the copy" and no original was ever trashed. The patch now finds that class in the APK it patches, and keeps the old name only as a fallback. Albums were never affected.
- **HEIC originals.** Photos reports the cloud copy's type (JPEG) for a HEIC original, so it was saved as `name.heic.jpg`. The copy's type and extension now come from the file's own bytes.
- **Diagnostics.** The log now says which step failed when the trash request cannot be found, and lists the stored time columns of the first few exported items.
- **Not fixed yet.** WhatsApp images (no embedded time zone) came back 2 hours late (Cairo's UTC offset). The new log lines show the stored values so the cause can be confirmed.

## Original dates are kept on re-uploaded copies

Version 1.4.0 fixes copies coming back dated with the moment they were downloaded.

**Cause.** Photos shows an item's own capture date, but that date is not always inside the file. If it came from the file's modified time or filename (for example after fixing dates with an external date-fixer app), the downloaded original has no embedded date. Three things then left the copy dated with "now":

1. The pipeline only wrote Photos' date into a file when it came from a fallback source, never when it was Photos' own capture date.
2. Exports were written through MediaStore with a bare commit, so the new file kept a modified time of "now". (The same repo's creations exporter already restored the date after committing; the toolkit export did not.)
3. The steps that rewrite a file (re-upload tag, Safe Offload stamp) replaced it and reset its modified time again.

**Fix.**

- Photos' capture date is written into the copy when the copy is rewritten anyway (re-upload tag, Safe Offload) or is a thumbnail. Blank, zeroed or pre-1990 embedded dates are treated as missing; real ones are never overwritten.
- After publishing, the capture date is set on the exported file's modified time and on its MediaStore row (`DATE_TAKEN`, `DATE_MODIFIED`, `DATE_ADDED`).
- Re-upload tagging and Safe Offload stamping keep the file's modified time.
- Folder offload repairs files exported by older versions: before re-uploading, it sets the Photos date on the file.

**Limits.**

- Copies that were already re-uploaded with a wrong date are not repaired. Their originals normally stay in Photos' trash for 60 days.
- HEIC, WebP and GIF cannot carry an embedded date here; they rely on the file's modified time and MediaStore date, which are now set.
- A plain copy of a quota-free original stays byte-identical to the cloud original (so it can never duplicate it); its date is carried by the file time only.
- Not yet tested on a device. The date logic has JVM unit tests; the MediaStore part has not been run on Android.

## Changes from upstream

Based on kasimeka/morphe-patches v1.3.1, licensed GPLv3 with the Morphe section 7 notices in [NOTICE](NOTICE).

- Google Photos only: the Busuu and CIB Pay patches and their sources were removed.
- Original dates are kept on re-uploaded copies (above), with unit tests in `extensions/shared/library/src/test`.
- Renamed (the NOTICE does not allow the Morphe name as a project's name), new metadata and version `1.4.5`, new release workflow, CI also runs the extension unit tests.

All other behaviour, including every option in the storage toolkit, is unchanged.

## Building

Requires JDK 21 and Android SDK `37.1` / build-tools `36.0.0` (also pinned in `flake.nix`). The `app.morphe` plugin and libraries come from GitHub Packages, so Gradle needs a GitHub token:

```sh
./gradlew :patches:test :extensions:shared:library:testDebugUnitTest \
  :patches:buildAndroid generatePatchesList \
  -Pgpr.user=<github-user> -Pgpr.key=<token with read:packages>
```

The patches file is written to `patches/build/libs/patches-<version>.mpp`. `scripts/check-all.sh` runs the extension lint, dead-code and format checks in the Nix dev shell.

## Publishing a release

1. Create `Airstrike200/google-photos-patches` on GitHub and push this repository to its default branch (`main`).
2. Make sure `version` in `gradle.properties` is the one you want (currently `1.4.5`).
3. `git tag v1.4.5 && git push origin v1.4.5`.

The Release workflow builds and tests, attaches `patches-1.4.5.mpp` to a GitHub release, and commits the regenerated `patches-bundle.json` and `patches-list.json` back to the default branch. The committed copies of those two files point at the v1.4.5 release that step creates, so they are only valid once it has run.

## Credits & License

Built on [kasimeka/morphe-patches](https://github.com/kasimeka/morphe-patches), [MorpheApp](https://github.com/MorpheApp), [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches), [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos), [De-Vanced](https://github.com/RookieEnough/De-Vanced), and [Google-Photos-Toolkit](https://github.com/xob0t/Google-Photos-Toolkit). Licensed under [GPLv3](LICENSE) with Morphe Section 7 notices in [NOTICE](NOTICE). Toolkit internals are documented on the [upstream wiki](https://github.com/kasimeka/morphe-patches/wiki).
