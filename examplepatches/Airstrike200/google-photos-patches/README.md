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

Needs [Morphe MicroG](https://morphe.software/microg) **8.0 or newer** (`app.morphe.android.gms`). MicroG 7 and older do not work with it.

Morphe Settings is pulled in automatically whenever a patch needs it.

| Patch | Default | Options | What it does |
|---|:---:|---|---|
| **Unlimited backup** | ON | `default-profile` (`auto` / `pixel-xl` / `pixel-5` / `original`) | Pixel XL/5 bytecode spoofing, Exynos `MediaFormat` fix, Made for You & local creation downloads (`Pictures/Google Photos`). |
| **GmsCore support** | ON | `package-name` (`app.morphe.android.apps.photos`, official, clone, custom) | Non-root MicroG/GmsCore support, push routing, dynamic links, avatar sync, Story fonts, Play Store update blocker, and AI/ML model auto-downloader (toggle in Morphe Settings). Disable for rooted Play Services installs. |
| **Storage toolkit** | ON | — | Free up Google storage, Find duplicates, resumable export queue (details below). |
| **Back up photos only** | ON | — | Adds a switch (off until you turn it on) in Morphe Settings → Backup that makes automatic backup skip videos. |
| **AMOLED dark theme** | ON | — | True `#000000` dark surfaces. |
| **Timeline folder filter** | OFF | — | Allowlist/hide local folders in the main grid (defaults to stock Photos visibility). |
| **Custom branding** | OFF | `app-name`, `change-icon` (`true`) | Custom app label and icons. |

### Storage toolkit

Open it from **Morphe Settings → Storage**.

- **Free up Google storage** — *Photos*: everything that uses storage, one album, or files in a phone folder. *Action*: **Free up storage** (keep a copy on the phone, re-upload it free, then trash the original that used storage) or **Save copies to this phone** (downloads to `Pictures/GooglePhotos_Export`, nothing is deleted).
- **Wi-Fi only** (on by default) — a run waits while the phone is on mobile data, a metered hotspot or offline, then goes on by itself.
- **Keep on the copy** — **Favourite**, **Archive** and **Albums** are carried onto the re-uploaded copy so favourites, archived items and album membership survive a free-up.
- **Find duplicates**, **Backup profile**, **AI models**, **Diagnostics**, **Clear duplicate previews**, **Reset saved creations**, **Reset saved stories**, and the **export queue**.

Real Pixel 8/9 Pro users need to switch *Backup Storage Profile* to **Original device** temporarily for cloud Video Boost. *"Free up space"* percentage shows local `/data` usage, not cloud quota.

## Version 1.9.0: Morphe MicroG 8

Morphe MicroG 8 is a new app (`app.morphe.android.gms`) next to the old one (`app.revanced.android.gms`), with new names for its accounts, permissions, services and providers. This version uses the new one only.

**Install order:** MicroG 8 first, with the old MicroG still installed. Open it once and check that it shows your account; it copies the account from the old one. Only then install the newly patched Photos. If Photos starts without an account in MicroG 8, it may sign out. Remove the old MicroG once no patched app uses it; MicroG 8 lists the ones that do.

- The patch, the account lookup, avatars, maps, the log and the "MicroG is missing" check all use the new names.
- **Notifications after a MicroG change:** a push token only works with the MicroG that issued it, but Firebase keeps the cached one for up to 7 days. The cached token is now dropped once for every new MicroG install, so Photos asks for a new one. Problem described in [morphe-patches#7036](https://github.com/MorpheApp/morphe-patches/pull/7036).
- Checked by running the patch with Morphe's patcher on a test app and comparing all 275 names with the MicroG 8.0.2 release: every name MicroG 7.6.2 answered to is answered by 8.0.2. Not yet tested on a device.

## Version 1.8.2: Ultra HDR photos keep their HDR

Tested with real files this time: 154 photos and videos through the code that marks a copy, compared with exiftool and by decoded pixels; and full runs (whole library, one folder, one album; connection drops; Photos closed half way) with the real database code on SQLite and a stand-in for Photos and its server. Not yet tested on a device.

- **Fixed: an Ultra HDR photo lost its HDR on the copy.** Its gain map is a second picture at the end of the file, found by its distance from a header; the mark that keeps a copy apart was put between the two. It now goes in front of both. The same holds for other JPEGs with a second picture. Pixels, dates, GPS, motion photos and videos were not affected. Also in upstream.
- A JPEG without a usable date gets one through Android's own EXIF writer, which drops a few rare tags (lens name, Windows title and keywords).
- *Back up photos only* was applied by Morphe's patcher to a look-alike of the backup query and run: videos are left out in every folder, photos and panoramas are not.

## Version 1.8.1: fixes from a stress test

No new features. The queue code of 1.8.0 was run against a stand-in for the phone and for Photos under load: thousands of items, the queue page opened again and again, connection changes, pauses, refused and late answers from Photos, and Photos closed about a hundred times half way. Nothing was trashed too early in any run. Not yet tested on a device.

- **Photos could crash in large runs**, or stop checking and trashing until it was restarted: a check that ran just as a copy was saved could list the item twice. Also in upstream.
- **The queue could be lost, or go back a few seconds, if Photos was closed at the wrong moment**: two saves at once shared one temporary file, and the later one deleted the queue file. Also in upstream.
- **An item could stay at "confirmed" until Photos restarted** when two checks overlapped, for example while one waited for albums and the queue page was opened. Came in with 1.4.7.
- **Pausing while the run waited for a lost connection marked items as failed.** They now go on after *Resume*. Also in upstream.
- **A copy saved just before Photos closed was never uploaded**, so its original went on using storage. A resumed run now picks it up. Also in upstream.
- **"Trash local originals" could skip up to 50 files** if Photos was closed while their batch was on its way to the trash. Each file is now handled as soon as its cloud original shows as trashed.
- An error in a background check is logged instead of closing Photos.

## Version 1.8.0: Wi-Fi only

A new switch on the Free up Google storage page, **on by default**: a run downloads and uploads only on Wi-Fi. On mobile data, on a metered Wi-Fi (another phone's hotspot) or offline the queue waits, says "Waiting for Wi-Fi", and goes on by itself. Checked by running the queue, download and connection code against a stand-in for the phone and for Photos (Wi-Fi lost during downloads, during uploads, at the start, many times in a row, across a restart); not yet tested on a device.

- **Downloads**: a download on the way is given up when Wi-Fi is lost and goes on from the same byte later. Losing Wi-Fi uses up none of an item's retries.
- **Uploads**: Photos uploads what it was asked for on any connection, as far as its code shows, so its open upload requests are withdrawn off Wi-Fi and made again on Wi-Fi. This also holds while the queue is paused, and after Photos restarts. A replaced or cleared queue takes its unfinished uploads with it while the switch is on.
- A few seconds of data can slip through at the moment Wi-Fi is lost. Checking and trashing go on, as they need next to no data.
- A VPN counts as what it runs over. While waiting, the phone may sleep.
- Android 15 limits this kind of background work to about 6 hours a day, waiting included; the queue is then paused until *Resume*. The same goes for a run Android closed half way, as before.
- Fixed: when the last copies were saved just before the copying ended, the queue file did not say so until the first upload was confirmed. Had Photos been closed in between, they would have been copied a second time. Also in upstream.
- Fixed: waiting offline no longer uses up the 5 tries for a favourite, archive or album.
- When a run ends with uploads still going, the notification says how many are left instead of "complete".
- Log lines: search `Wi-Fi only`.

## Version 1.7.0: back to one job

Built from 1.4.8. The filters of 1.5.0 and *Share privacy* of 1.6.0 are gone; **Back up photos only** stays.

- **Back up photos only** (Morphe Settings → Backup): with the switch on, automatic backup leaves videos on the phone. Uploads started by hand and Free up storage use another path. If this Photos version's backup query is not found while patching, the switch does not appear.
- Fixed since 1.6.0: the video rule now holds for every folder. Added behind a query of the form "camera folder OR other folders", it would have held for the other folders only.
- The free-up confirmation no longer promises "zero data loss". It says what a copy does not keep: descriptions, a date or place changed inside Google Photos, and shared albums.
- When Photos' library cannot be read, the page says so instead of "Nothing here uses storage".
- Log line: search `Upload photos only`.

## Version 1.4.8: the local trash is confirmed at once

The 1.4.7 device test (12 fresh files in an album, "Trash local originals" on) carried over all 12 and trashed all 12 cloud originals. Each local original then took 3 seconds and was reported as "gone": Android renames a file to `.trashed-<expiry>-name` as it trashes it, and the check looked for the old name.

- The check now finds the file by its MediaStore row, and later by the name Android gave it, so the log says "in Android's trash" and a run no longer waits 3 seconds for every file.
- The `Local original` lines show the outcome. It was cut off together with the file's path when paths are removed from the log.

## Version 1.4.7: albums on the copy

The 1.4.6 device test (13 files, Folder source) uploaded everything in about 2 minutes, which confirms the 1.4.6 fix. Five originals were trashed; the eight whose original was in an album ended as "original kept (couldn't restore 1 album)", with no failure in the log. Photos had accepted every request, but shows it only after its next sync. The app did not ask for a sync, looked once right away, and every pass (opening the queue page included) used up one of 3 tries. Also in upstream. Reproduced and checked against a stand-in for Photos; not yet tested on a device.

- After asking for a favourite, archive or album, the app asks Photos to sync and waits for the change to show. An accepted request gets 5 minutes before it is made again, a refused one 30 seconds, up to 5 tries. Passes in between only look.
- Items without an album are trashed first and no longer wait for the others.
- **Retry failed** in the export queue also covers "couldn't restore" items. The copy is not exported or uploaded again. *Clear finished items* keeps them.
- Two passes can no longer work on the same item at once, and a replaced or cleared run lets go of its items while it waits.
- New log line: search `Carry pass`.

## Version 1.4.6: the Folder source uses the album pipeline

The 1.4.5 test (13 files, Folder source) gave the cause of the stuck uploads: 25 minutes after a file was rewritten in place, Photos still listed it under its old content key and had no local file for the new one, so it never uploaded it. Asking again or rescanning cannot help. Not yet tested on a device.

- **Files in a phone folder are no longer changed.** The Folder source now finds the cloud originals behind the folder's files and frees them up the way the Album source does (tested in 1.4.2): copy, upload the copy, confirm it is free, carry favourite/archive/albums, trash the cloud original, put the copy in the folder with a suffix in its name. The copy is made from the file in the folder, so nothing is downloaded.
- **"Trash local originals" now applies to the Folder source.** With it off, the folder ends up with both the file and its copy.
- **Files changed by 1.4.5 or older are recognised.** They no longer match their cloud original, but do once the added stamp is taken away; only an exact match counts. Their stuck upload requests are withdrawn when the new run starts. If such a file did upload in the meantime it is left out, so it is not uploaded twice.
- Files in Android's trash (`.trashed-…`) in the folder are ignored.
- A folder run replaces the queue, as an album run does, instead of adding to it.
- The confirmations say "Trash local originals is ON" or "is OFF" in words.
- Log lines start with `Folder source`; each copied file logs as in an album run.

Found by a full review against upstream v1.3.1 (the first four were reproduced by running the queue code against a stand-in for Photos):

- **A new run no longer gets stuck behind an old one.** A run started while an earlier one was still waiting on uploads (also after *Clear everything*) was ignored, and the queue stayed at "pending". Also in upstream.
- **Slow uploads are no longer cancelled.** 1.4.5 withdrew any upload request older than 5 minutes, up to 3 times, but a request stays open while its file uploads. That could restart large videos and files waiting their turn, in album runs too. Requests are not withdrawn for their age any more, and the export folder is rescanned as in upstream.
- **"Trash local originals" also covers originals that reach Photos' trash late** (after the 90 second wait, or after a restart). They were skipped without a word.
- **"Trash local originals" now says what it does.** It works with All files access, but the confirmation only looked at Media management, so it could say local files are left alone and then trash them. It now checks for either and asks for All files access.
- A HEIC file whose bytes say HEIF was saved as `.heic.heif` and then counted as a deleted copy. The saved file's real path is now read back.
- A folder run says so when Photos' library cannot be read, instead of finding nothing.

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
- The Folder source writes the Photos date into its copies the same way.

**Limits.**

- Copies that were already re-uploaded with a wrong date are not repaired. Their originals normally stay in Photos' trash for 60 days.
- HEIC, WebP and GIF cannot carry an embedded date here; they rely on the file's modified time and MediaStore date, which are now set.
- A plain copy of a quota-free original stays byte-identical to the cloud original (so it can never duplicate it); its date is carried by the file time only.
- Not yet tested on a device. The date logic has JVM unit tests; the MediaStore part has not been run on Android.

## Changes from upstream

Based on kasimeka/morphe-patches v1.3.1, licensed GPLv3 with the Morphe section 7 notices in [NOTICE](NOTICE).

- Google Photos only: the Busuu and CIB Pay patches and their sources were removed.
- Original dates are kept on re-uploaded copies (above), with unit tests in `extensions/shared/library/src/test`.
- **Back up photos only** brings back the video part of upstream's *Backup folder control* patch, which upstream removed before its first release. The camera folder part is left out.
- Renamed (the NOTICE does not allow the Morphe name as a project's name), new metadata and version `1.9.0`, new release workflow, CI also runs the extension unit tests.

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
2. Make sure `version` in `gradle.properties` is the one you want (currently `1.9.0`).
3. `git tag v1.9.0 && git push origin v1.9.0`.

The Release workflow builds and tests, attaches `patches-1.7.0.mpp` to a GitHub release, and commits the regenerated `patches-bundle.json` and `patches-list.json` back to the default branch. The committed copies of those two files point at the v1.4.5 release that step creates, so they are only valid once it has run.

## Credits & License

Built on [kasimeka/morphe-patches](https://github.com/kasimeka/morphe-patches), [MorpheApp](https://github.com/MorpheApp), [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches), [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos), [De-Vanced](https://github.com/RookieEnough/De-Vanced), and [Google-Photos-Toolkit](https://github.com/xob0t/Google-Photos-Toolkit). Licensed under [GPLv3](LICENSE) with Morphe Section 7 notices in [NOTICE](NOTICE). Toolkit internals are documented on the [upstream wiki](https://github.com/kasimeka/morphe-patches/wiki).
