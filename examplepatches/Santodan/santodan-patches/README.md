# Santodan Patches

Independent patches for the [Morphe](https://morphe.software/) patcher.

Built for **Morphe Patcher 2.0.0**, including **Morphe Desktop 1.19.0**.
See [client compatibility and verification](docs/MorpheCompatibility.md).

[Add Santodan Patches to Morphe](https://morphe.software/add-source?github=Santodan/santodan-patches), or add this source manually:

```text
https://github.com/Santodan/santodan-patches
```

## Patches

<!-- PATCHES_START -->
> **[v0.26.0](https://github.com/Santodan/santodan-patches/releases/tag/v0.26.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;62 patches total
<details>
<summary>📦 Car Scanner ELM OBD2&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Premium status** supports Car Scanner ELM OBD2 **2.2.64 (arm64)** and **2.2.52 (arm64)**, with **2.2.42 (arm64 and x86_64)** and existing **2.2.21** and **2.1.50** support preserved. Select either **Car Scanner - Premium status** or **Car Scanner - Premium status (Experimental)**; both are disabled by default and must be used separately. The experimental alternative has no version-name restriction: it reuses the reviewed exact implementation for known builds and, for an unknown build, locates the premium getter and ECU predicate structurally (by metadata identity/shape and the Mono AOT method-address table), rebuilds the store generically, and fails safe if any target cannot be found. This is best-effort, not an automatic port - a genuinely changed future binary may still need review.

The 2.2.64 implementation reuses the same managed/compiled premium and ECU transforms. Its guard and decoder libraries are byte-identical to earlier versions; its assembly block starts three bytes after a four-byte boundary, so one leading pad byte keeps the mapped PE aligned, and the compiler-generated ECU predicate name is obfuscated (located by signature and IL shape in the experimental fallback). Host verification, packaged bundle application for both alternatives, and a byte-for-byte proof that the experimental generic fallback reproduces the exact 2.2.64 and 2.2.52 results all pass; device behaviour and ECU connectivity are unverified. See [2.2.64 implementation and verification details](docs/CarScanner264.md).

The 2.2.42 implementation covers managed and compiled premium/ECU predicates, settings and profile decoding, and the native delayed exit after repackaging. Both alternatives passed host verification, bundle application and unsigned APK rebuilding. The arm64 phone original and the earlier x86_64 emulator original have separate reviewed implementations. The alignment fix in the refreshed v0.18.1 release passes emulator model-selection and restart-persistence checks; ECU connectivity remains unverified. The arm64 correction requires the updated bundle; published 0.18.0 originally covered only x86_64. See [2.2.42 implementation and verification details](docs/CarScanner242.md).

For 2.2.21, the user reported successful device operation including ECU connection. Emulator settings persistence tests passed, and the user confirmed correct operation on 2026-10-30. These historical results do not establish device behavior on 2.2.42; individual premium features and purchase/restore behavior have not all been verified. See [2.2.21 details](docs/CarScanner221.md).

**🎯 Supported versions:**

| 2.1.50 | 2.2.21 | 2.2.42 | 2.2.52 | 2.2.64 |
| :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Car Scanner - Premium status](#car-scanner-premium-status) | Enables premium status in Car Scanner 2.1.50, 2.2.21, 2.2.42, 2.2.52 and 2.2.64 (arm64; 2.2.42 also x86_64); preserves settings, profiles and ECU initialization. Select only one Car Scanner premium patch. |  |
| [Car Scanner - Premium status (Experimental)](#car-scanner-premium-status-experimental) | No version restriction. Reuses the reviewed exact methods for known builds and, for unknown builds, locates the targets structurally (metadata identity, AOT method-address table) and fails safe if any cannot be found. Future builds may still need an update. Select only one Car Scanner premium patch. |  |

</details>

<details>
<summary>📦 Fylo — File Manager&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Fylo - Enable Pro** supports Fylo File Manager **3.3 (code 28)**. A separate **Experimental, any version** alternative removes the version restriction while requiring the reviewed bytecode structure; because the matcher is structural, it also covers the earlier 2.6/2.9 layouts and future releases that keep the billing contract. Select **only one** alternative; both are disabled by default. The implementation preserves local Pro access at startup and after billing refresh, and skips the Pairip launch license check for rebuilt APKs. It does not create a purchase or write a fabricated entitlement.

The upstream 1.9 patch is from [Morning Entree's Patches](https://github.com/Entree3k/Morning-Entree-Patches); its debug-unlock class is absent. Both alternatives passed original-DEX and packaged-bundle checks on 3.3. Device testing and future-version compatibility remain unverified. See [inputs, behavior and verification](docs/Fylo33.md).

**🎯 Supported versions:**

| 3.3 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Fylo - Enable Pro](docs/Fylo33.md) | Enable local Pro features at startup and after billing refresh. Updated from Morning Entree's Fylo 1.9 approach. Disables the Pairip launch license check for rebuilt APKs. Select only one Fylo Pro patch. Verified bytecode target: Fylo 3.3. |  |
| [Fylo - Enable Pro (Experimental, any version)](docs/Fylo33.md) | Enable local Pro features at startup and after billing refresh. Updated from Morning Entree's Fylo 1.9 approach. Disables the Pairip launch license check for rebuilt APKs. Select only one Fylo Pro patch. No version restriction; the shared billing contract also covers earlier releases, and unsupported bytecode layouts are rejected. |  |

</details>

<details>
<summary>📦 MEO (Android TV)&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

MEO 5.7.0 patches provide a separately installable clone and compatibility handling for unverified Android TV hardware. The side-by-side patch renames the package, launcher label, task affinity, app-owned permission, and every provider authority. The device patch reports a Sagemcom DIW3930 during provisioning and skips only MEO's non-fatal equipment-verification warning; authentication and fatal provisioning errors remain unchanged.

**🎯 Supported versions:**

| 5.7.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [MEO - Side-by-side installation](#meo-side-by-side-installation) | Installs a separately named MEO clone using a configurable package name and app name. | • Package name<br>• App name |
| [MEO - Spoof supported device](#meo-spoof-supported-device) | Reports a Sagemcom DIW3930 to MEO provisioning and skips the server's non-blocking device-verification warning. |  |

</details>

<details>
<summary>📦 Monet&nbsp;&nbsp;•&nbsp;&nbsp;6 patches</summary>
<br>

The original premium unlock is from [Doom's Patches](https://github.com/rushiranpise/morphe-patches), updated here for Monet Launcher **1.1.10**, retaining existing **1.1.2 / 1.1.1 / 1.1.0 / 1.0.97** support. A separate experimental variant has no version restriction and validates billing ownership and all 16 evaluator input states. Future compatibility is not guaranteed; unsupported layouts fail safely. Select **only one** premium alternative; both are disabled by default. See [the latest contracts and verification](docs/Monet1110.md).

The optional **Monet - Individual Nuvio catalog rows** patch adds published catalogs inside **NuVioTV > Content**, with NuVio's installed icon and refresh independent of Recommendations. It supports **1.1.10**, retaining existing **1.1.2 / 1.1.1 / 1.1.0 / 1.0.97** support and saved selections. Native channel/filter choices are preserved without duplicate catalogs. Native/runtime checks, all six bundle combinations and rebuilt unsigned-APK audits passed; **1.1.10 device testing remains necessary**. See [setup and verification details](docs/MonetCatalogChannels.md).

The optional **Monet - Unlimited displayed cards** patch removes the 20-card display cap. On **1.1.10** it adds larger values and Max (up to 1536 cards) to Monet's own list; on **1.1.2 / 1.1.1 / 1.1.0 / 1.0.97** it adds -10/+10 and Max to the original themed picker. The port preserves native Apply rendering, scoped summaries and Max labels across redraws. Original-DEX, runtime, standalone/premium/catalog bundle checks and APK audits passed; device testing remains necessary. See [usage and verification details](docs/MonetDisplayedCards.md).

Startup app selection and **After standby** are cumulative: enabling both is intended to launch the selected app after a full Android boot and after standby. The reported power-on failure remains under investigation; the latest captured test with standby disabled shows a suspend/wake cycle, not a new Android boot. No startup behavior is changed by these patches. See [the log findings](docs/Monet111.md#startup-app-cold-boot-versus-standby).

**🎯 Supported versions:**

| 1.0.97 | 1.1.0 | 1.1.1 | 1.1.2 | 1.1.10 |
| :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Monet - Individual Nuvio catalog rows](docs/MonetCatalogChannels.md) | Select individual NuvioTV catalogs in the app's content picker, with Nuvio icons and refresh independent of Recommendations. |  |
| [Monet - Individual Nuvio catalog rows (Experimental, any version)](#monet-individual-nuvio-catalog-rows-experimental-any-version) | Select individual NuvioTV catalogs as content rows on any Monet version whose media row code can be recognised. If anything needed is missing, it stops without changing the app. Use the regular patch for a listed version. Select only one variant. |  |
| [Monet - Unlimited displayed cards](docs/MonetDisplayedCards.md) | Remove the 20-card limit from Displayed Cards. Monet 1.1.10 gets larger values and Max in its original selector; older versions get -10, +10 and Max in the original themed picker. |  |
| [Monet - Unlimited displayed cards (Experimental, any version)](#monet-unlimited-displayed-cards-experimental-any-version) | Remove the 20-card limit from Displayed Cards on any Monet version whose card selector can be recognised. If anything needed is missing, it stops without changing the app. Use the regular patch for a listed version. Select only one variant. |  |
| [Monet - Unlock premium](docs/Monet.md) | Original premium unlock from Doom's Patches, updated here for Monet 1.1.10. Unlock local premium features. Select only one Monet premium patch. |  |
| [Monet - Unlock premium (Experimental, any version)](docs/Monet.md) | Original premium unlock from Doom's Patches, verified on Monet 1.1.10. No version restriction; validates billing ownership and evaluator semantics, not obfuscated names, flags, field order or branch layout. Future layouts may still be unsupported. Select only one Monet premium patch. |  |

</details>

<details>
<summary>📦 NuvioTV&nbsp;&nbsp;•&nbsp;&nbsp;18 patches</summary>
<br>

These seventeen patches target NuvioTV **1.1.0 (1077)** only. See [1.1.0 verification](docs/Nuvio110.md). For future app updates, see the [shared contracts and maintenance workflow](docs/NuvioMaintenance.md).

- **GitHub APK updates**: Optional patch that checks APK releases from `Santodan/santodan-patches`, shares background download progress with the native banner, and opens Android's normal APK installer for foreground installation progress. The installed release version defaults to the bundle version. Includes installer fixes for patched APKs and side-by-side installations. See [GitHub release publishing instructions](docs/NuvioApkUpdates.md).

### Metadata

- **Metadata add-on selection**: Choose an enabled metadata add-on per profile under **Settings > Layout > Santodan-Patches**. Separate, disabled-by-default switches apply its metadata/artwork to **Continue Watching** and its poster artwork to the **library**. Existing artwork remains the fallback when the selected provider has no replacement. The picker checks declared `meta` support; catalog/stream add-ons can also provide metadata. Restart after changing these settings. See [usage, capability filtering and verification](docs/NuvioMetadataAddon.md).

### Continue Watching

- **Merge tracking progress**: Combines Nuvio Sync and connected tracking-provider progress and watched-show history, with a choice between highest progress and the most recent update. Library and collection Watched labels follow the selected provider for each show. Quick startup sync reuses validated saved history and applies local playback changes; Sync now refreshes remote services. Nuvio's native update-download banner shows sync stages, progress and errors. Cached Continue Watching entries remain visible until a complete, ready snapshot replaces them. Library contents and refreshing remain controlled by Nuvio's native Tracking settings.

    - Enable **Show merged progress provider** to display the winning provider's icon (Trakt, Simkl, MDBList, or Nuvio) at the bottom-right of each Continue Watching poster. The option is disabled by default and displays icons only while merging is enabled.

| Card | Poster |
| -- | -- |
| <img src="images/NuvioTVProvidersCard.png" width="400" alt="Collections"> | <img src="images/NuvioTVProvidersPoster.png" width="400" alt="Library"> |

- **Remaining episodes in Continue Watching**: Adds a setting to show the number of aired, unwatched episodes on Continue Watching cards. Counting runs in the background for recently displayed cards and stops when disabled.<br>

![Remaining](images/NuvioTVRemainingCount.png)

- **Keep airing series in Upcoming**: Adds a setting to keep series in the separate Upcoming row until their latest scheduled episode airs, with a finale-date badge.<br>

![Upcoming](images/NuvioTVUpcoming.png)

### UI

- **Finale dates in library and collections**: Adds separate settings to show the latest scheduled episode date on library and collection posters in `dd-MMM-yy` format.

| Collections | Library |
| -- | -- |
| <img src="images/NuvioTVDateCollection.png" width="400" alt="Collections"> | <img src="images/NuvioTVDateLibrary.png" width="400" alt="Library"> |

- **Upcoming movie dates in library and collections**: Adds two independent, disabled-by-default switches under **UI** to show known release dates on unreleased movie posters in `dd-MMM-yy` format. Dates come from the poster metadata, with a background catalog lookup when an exact date is missing. Already released movies and unknown dates have no badge. Movies with a past release year skip unnecessary catalog requests; current/future years still need an exact date.

### Streams

- **Preferred source add-on**: Choose a preferred installed add-on per profile to schedule its refresh first and show its results first. A separate, disabled-by-default switch automatically plays its first playable stream as soon as it is available. Other add-ons continue loading concurrently; manual source selection remains available. Configure both settings under **Settings > Layout > Santodan-Patches > Streams**. See [settings, logcat and verification](docs/NuvioPreferredAddon.md).

- **Indicate current stream**: Shows `[Playing]` on the active source when reopening Sources during playback. Enabled by default under **Settings > Layout > Santodan-Patches > Streams**. See [settings and verification](docs/NuvioCurrentStream.md).

- **Preload streams in Continue Watching**: Searches sources in the background for the playable episode or movie you keep focused for one second, so opening playback can reuse the search results. Cards passed while scrolling are not searched.

- **Preload streams on detail page**: Searches sources for the current Play or Resume movie or episode, following changes to the next episode on the detail page.

- **Preload streams for next episode**: Fetches the next episode's source list after 30 seconds of actual playback, giving the current episode time to buffer. Pauses and buffering do not count toward the delay. Nuvio reuses the results when you open the next episode; expired searches refresh in the background during longer episodes. On beta.10, enabling this switch also suppresses Nuvio's separate threshold preload and prevents the manual next-episode picker from forcing another search. Explicit source refresh remains available. This switch is disabled by default and independent of the other preload switches.

### Playback

- **Fix startup track reselection**: Prevents a seek from dereferencing a missing playing period during startup. Select this independent patch when patching; it has no runtime toggle. Active-period seeks retain their original behavior. See [evidence and verification](docs/NuvioPlayerStability.md).

- **Customize playback buttons**: Choose which native playback controls appear, their order, and placement in the main row or More actions. The customization is opt-in under **Settings > Layout > Santodan-Patches > Playback**. See [settings and verification](docs/NuvioPlaybackButtons.md).

- **Submit segments to IntroDB**: Enable the feature and enter your API key under **Settings > Layout > Santodan-Patches > Playback**, using the same single-line input and Cancel/Clear/Save layout as Anime Skip. A dedicated playback button captures the start on its first press and the end on its second, then opens a native NuvioTV dialog with an Intro/Recap/Outro dropdown and side-by-side Submit/Cancel buttons. Filmstrip play/stop/check icons distinguish the capture stages. Rejections show IntroDB's validation reason when available. See [setup, logcat and verification](docs/NuvioIntroDb.md).

### Android TV launcher

- **Android TV launcher channels**: Publish selected catalogs, tracking lists, Library and Upcoming to the Android TV launcher. Disabled by default and configured under **Settings > Layout > Santodan-Patches > Android TV launcher**. See [setup and verification](docs/NuvioLauncherChannels.md).

### Installation

- **Side-by-side installation**: Lets you choose a different package name and launcher name so the patched app can coexist with the official app.

Metadata selection and the independent Continue Watching/library artwork switches appear directly under **Layout > Santodan-Patches**. Other patch settings are grouped under **Continue Watching**, **UI**, **Streams**, **Android TV launcher**, and **Playback** labels. Labels appear only for installed patch groups. Package and launcher names are configured when patching the APK.

<img src="images/NuvioTVMenu.png" width="800" alt="Santodan-Patches menu">

**🎯 Supported versions:**

| 1.1.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [NuvioTV - Android TV launcher channels](#nuviotv-android-tv-launcher-channels) | Choose individual catalogs and tracking lists, Library, and Upcoming to publish as Android TV launcher channels. |  |
| [NuvioTV - Customize labels](#nuviotv-customize-labels) | Customize Nuvio's text badges individually, including New Season, Next Up and New Episode. Edit captions, copy Text/Label/All, and reset one label. |  |
| [NuvioTV - Customize playback buttons](docs/NuvioPlaybackButtons.md) | Adds optional playback button visibility, ordering and placement in the main row or More actions, with saved settings and reset. |  |
| [NuvioTV - Finale dates in library and collections](#nuviotv-finale-dates-in-library-and-collections) | Adds separate disabled-by-default settings to show the latest scheduled episode date in library and collection posters. |  |
| [NuvioTV - Fix startup track reselection](docs/NuvioPlayerStability.md) | Prevents a startup ExoPlayer crash when track reselection requests a seek before a playing media period exists. |  |
| [NuvioTV - GitHub APK updates](docs/NuvioApkUpdates.md) | Checks GitHub APK releases, shares native download progress and opens Android's APK installer for foreground install progress. Defaults to this bundle's version. | • GitHub repository<br>• Installed APK release version |
| [NuvioTV - Indicate current stream](docs/NuvioCurrentStream.md) | Labels the current stream with [Playing], with an enabled-by-default toggle in Santodan-Patches > Streams. |  |
| [NuvioTV - Keep airing series in Upcoming](#nuviotv-keep-airing-series-in-upcoming) | Adds a disabled-by-default setting that keeps currently-airing library series in Upcoming until the scheduled finale. |  |
| [NuvioTV - Merge tracking progress](#nuviotv-merge-tracking-progress) | Merges Nuvio Sync and connected tracking-provider progress, preserving the previous snapshot while providers refresh. |  |
| [NuvioTV - Metadata add-on selection](docs/NuvioMetadataAddon.md) | Choose a per-profile metadata add-on, with independent options for Continue Watching and library poster artwork. |  |
| [NuvioTV - Preferred source add-on](docs/NuvioPreferredAddon.md) | Choose a per-profile add-on to refresh and display first, with optional automatic playback of its first playable stream. |  |
| [NuvioTV - Preload streams for next episode](#nuviotv-preload-streams-for-next-episode) | Adds an opt-in Streams setting to fetch the next episode's source list after 30 seconds of playback, reusing Nuvio's native search cache. |  |
| [NuvioTV - Preload streams in Continue Watching](#nuviotv-preload-streams-in-continue-watching) | Adds an opt-in Streams setting to search sources in the background for the focused Continue Watching episode or movie, reusing Nuvio's native search cache. |  |
| [NuvioTV - Preload streams on detail page](#nuviotv-preload-streams-on-detail-page) | Adds an opt-in Streams setting to search sources for the detail page's Play or Resume episode or movie, reusing Nuvio's native search cache. |  |
| [NuvioTV - Remaining episodes in Continue Watching](#nuviotv-remaining-episodes-in-continue-watching) | Adds a disabled-by-default setting that displays aired, unwatched episode counts for every tracking integration. Controlled by Settings > Layout > Santodan-Patches. |  |
| [NuvioTV - Side-by-side installation](#nuviotv-side-by-side-installation) | Installs a separately named NuvioTV clone and adds export/import of all Santodan patch settings. | • Package name<br>• App name |
| [NuvioTV - Submit segments to IntroDB](docs/NuvioIntroDb.md) | Adds an optional playback button that captures segment start/end times and opens a native NuvioTV submission dialog. Enable it and enter your IntroDB API key in Settings. |  |
| [NuvioTV - Upcoming movie dates in library and collections](#nuviotv-upcoming-movie-dates-in-library-and-collections) | Adds separate disabled-by-default settings to show known release dates on unreleased movie posters in library and collections. |  |

</details>

<details>
<summary>📦 Peafowl Theme Maker for EMUI&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| GMS_28.0.4 | GMS_27.5.2 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Peafowl - Bypass Signature Verification (Experimental)](#peafowl-bypass-signature-verification-experimental) | Allow a resigned Peafowl build to launch by neutralizing its own signing-certificate check. Required because GMS_28.0.4 verifies its signature at startup. Experimental. |  |
| [Peafowl - Premium Unlocked (RevenueCat)](#peafowl-premium-unlocked-revenuecat) | Force Peafowl's RevenueCat premium state: every premium gate read returns true, the entitlement writer and the owned-theme sku check are short-circuited. GMS_28.0.4. |  |
| [Peafowl - Unlock Theme Ownership (Experimental)](#peafowl-unlock-theme-ownership-experimental) | Use Peafowl's local free-theme path without the billing preflight. Experimental; server downloads are not guaranteed. |  |

</details>

<details>
<summary>📦 Pillo&nbsp;&nbsp;•&nbsp;&nbsp;14 patches</summary>
<br>

Pillo's hybrid notification patch supports 0.6.31, with existing 0.6.30/0.6.27/0.6.20/0.6.19 support retained. In Pillo's Banner/Light mode, it keeps fullscreen alarms while the device is locked and uses banner notifications while the device is unlocked.

**Import weight history from JSON** supports Pillo 0.6.31, 0.6.30, 0.6.27 and 0.6.20. Open **Weight > Add record**, select the profile, and tap **Import weights JSON** above **Skip** in the weight-entry step. Choose kilograms or pounds (kilograms is the default), select an SWT JSON backup, review its date range, and tap **Import**. The importer preserves each epoch-millisecond date as Pillo's epoch-second recording time, converts kilograms to Pillo's internal pounds, and adds ordinary extra weight records. Existing records stay unchanged; entries with the same recording time and weight in that profile are skipped. The import runs locally and does not upload the file.

**Local backup and restore** supports Pillo 0.6.31, 0.6.30, 0.6.27 and 0.6.20. Open **Settings > Backup and restore > Local file** to export Pillo's database, settings and app-managed files to a `.pillo-backup.zip`, or restore a previously exported file without Google sign-in. Restore replaces current data, saves a recovery copy, and restarts Pillo. On 0.6.27, original 0.6.20 local backups are upgraded with the app's native database migrations before confirmation; no manual archive changes are required. The existing Google flow is available through **Google backup**. See [local backup details](docs/PilloLocalBackup.md) for included data, format limits and device-bound credential limitations.

**Weight change summaries** supports Pillo 0.6.31, 0.6.30, 0.6.27 and 0.6.20. Adds **Total** beside **Latest** for signed weight change across the selected records, makes **All** the default filter, and replaces **Avg** with a tappable **Since** date comparison (**Last since** on 0.6.20). Choose a date to compare the first weight recorded on or after it with the latest weight; the selected date is saved locally. **Last 30 days / Last 15 days / Change** appear between the comparison row and the graph. Negative values mean weight lost, positive values mean weight gained, and insufficient data shows **—**. See [weight summary details](docs/PilloWeightSummary.md) for calculation periods and signs.

<img src="images/PilloWeightSummary.png" width="400" alt="Pillo weight chart with signed total, selectable comparison date, and 30-day and 15-day changes">

**Weight in Progress** supports Pillo 0.6.31, 0.6.30, 0.6.27 and 0.6.20. Adds the native Weight graph and dated record list below the existing Progress calendar/cards in the same scrolling page. Includes **Weight change summaries** automatically, retaining its filters and comparisons while keeping the original Weight screen available. Uses the resolved native profile for both chart and records; the populated graph and summaries were verified on an emulator, including tab re-entry and cold restart. See [Weight in Progress details](docs/PilloProgressWeight.md).


**Premium and ad-free** supports Pillo 0.6.31, 0.6.30 and 0.6.27. Select **Pillo - Premium and ad-free** instead of the external **Unlock Premium** patch, whose fingerprint no longer matches this app version. See [0.6.31 compatibility and restore notes](docs/Pillo631.md).

The premium patch also prevents subscription refreshes from resetting the notification settings. If **mark as taken** was already disabled by an earlier build, enable it again after applying the updated premium patch. Your choice to disable it remains respected.

**🎯 Supported versions:**

| 0.6.31 | 0.6.30 | 0.6.27 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Pillo - Export weight history to JSON](#pillo-export-weight-history-to-json) | Adds an Export weights button to Pillo's Weight > Add record screen that saves the selected profile's weight history to a JSON file ({"weights":[{"date":<epoch ms>,"weight":<kg>}]}), the format the Simple Weight Tracker importer reads. Epoch seconds and pounds are converted to epoch milliseconds and kilograms. For Pillo 0.6.31, 0.6.30, 0.6.27. |  |
| [Pillo - Export weight history to JSON (Experimental, any version)](#pillo-export-weight-history-to-json-experimental-any-version) | Adds an Export weights button to Pillo's Weight > Add record screen that saves the selected profile's weight history to a JSON file ({"weights":[{"date":<epoch ms>,"weight":<kg>}]}), the format the Simple Weight Tracker importer reads. Epoch seconds and pounds are converted to epoch milliseconds and kilograms. No version restriction: every app contract is resolved from the selected APK, and a release whose layout cannot be resolved is rejected unchanged. Select either this or the regular patch, not both. |  |
| [Pillo - Hybrid Lock-Screen Notifications](docs/Pillo627.md) | Use fullscreen alarms while the phone is locked and banner notifications while it is unlocked. Select Pillo's Banner/Light notification mode. |  |
| [Pillo - Hybrid Lock-Screen Notifications (Experimental, any version)](#pillo-hybrid-lock-screen-notifications-experimental-any-version) | Use fullscreen alarms while the phone is locked and banner notifications while it is unlocked. Select Pillo's Banner/Light notification mode. No version restriction: every app contract is resolved from the selected APK, and a release whose layout cannot be resolved is rejected unchanged. Select either this or the regular patch, not both. |  |
| [Pillo - Import weight history from JSON](docs/PilloWeightImport.md) | Adds a native Import weights JSON button above Skip in Weight > Add record. Imports SWT backup weights with their dates into the selected profile, with kg/lb selection and duplicate skipping. |  |
| [Pillo - Import weight history from JSON (Experimental, any version)](#pillo-import-weight-history-from-json-experimental-any-version) | Adds a native Import weights JSON button above Skip in Weight > Add record. Imports SWT backup weights with their dates into the selected profile, with kg/lb selection and duplicate skipping. No version restriction: every app contract is resolved from the selected APK, and a release whose layout cannot be resolved is rejected unchanged. Select either this or the regular patch, not both. |  |
| [Pillo - Local backup and restore](docs/PilloLocalBackup.md) | Adds local-file export and restore of Pillo's database, settings and app-managed files, without Google sign-in. Restore replaces current data, keeps a recovery backup and restarts Pillo. |  |
| [Pillo - Local backup and restore (Experimental, any version)](#pillo-local-backup-and-restore-experimental-any-version) | Adds local-file export and restore of Pillo's database, settings and app-managed files, without Google sign-in. Restore replaces current data, keeps a recovery backup and restarts Pillo. No version restriction: every app contract is resolved from the selected APK, and a release whose layout cannot be resolved is rejected unchanged. Select either this or the regular patch, not both. |  |
| [Pillo - Premium and ad-free](docs/Pillo627.md) | Enables premium and ad-free state through Pillo's native subscription setters. Select only one variant. |  |
| [Pillo - Premium and ad-free (Experimental, any version)](#pillo-premium-and-ad-free-experimental-any-version) | Enables premium and ad-free state through Pillo's native subscription setters. Select only one variant. No version restriction; requires a unique match for the native subscription layout. |  |
| [Pillo - Weight change summaries](docs/PilloWeightSummary.md) | Adds signed Total weight change, an All default filter, a selectable comparison date, and Last 30 days / Last 15 days / Change summaries using full profile history. |  |
| [Pillo - Weight change summaries (Experimental, any version)](#pillo-weight-change-summaries-experimental-any-version) | Adds signed Total weight change, an All default filter, a selectable comparison date, and Last 30 days / Last 15 days / Change summaries using full profile history. No version restriction: every app contract is resolved from the selected APK, and a release whose layout cannot be resolved is rejected unchanged. Select either this or the regular patch, not both. |  |
| [Pillo - Weight in Progress](docs/PilloProgressWeight.md) | Shows the native weight graph, weight-change summaries and dated record list below the existing Progress calendar. Includes Weight change summaries. |  |
| [Pillo - Weight in Progress (Experimental, any version)](#pillo-weight-in-progress-experimental-any-version) | Shows the native weight graph, weight-change summaries and dated record list below the existing Progress calendar. Includes Weight change summaries. No version restriction: every app contract is resolved from the selected APK, and a release whose layout cannot be resolved is rejected unchanged. Select either this or the regular patch, not both. |  |

</details>

<details>
<summary>📦 Reddit&nbsp;&nbsp;•&nbsp;&nbsp;8 patches</summary>
<br>

**🎯 Supported versions:**

| 2026.52.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Reddit - Content filters (Experimental)](#reddit-content-filters-experimental) | Adds global and per-community keyword filters and per-community flair filters under Morphe > Filters. Home-feed flair filtering requires Show flairs in home feed, which is installed automatically. |  |
| [Reddit - Content filters (Experimental, any version)](#reddit-content-filters-experimental-any-version) | Adds global and per-community keyword filters and per-community flair filters under Morphe > Filters on any Reddit release whose code is recognized; otherwise it stops without changes. Use instead of the version-specific patch, not together with it. Home-feed flair filtering requires Show flairs in home feed, which is installed automatically. |  |
| [Reddit - Show comments from users who blocked you](#reddit-show-comments-from-users-who-blocked-you) | Experimental. When a comment looks deleted, it is looked up again as a logged-out visitor. If it is still there, its author and text are shown with a "Blocked you" label, either right away or after tapping a button (a setting). You still cannot reply to that user. Loads them from reddit.com without your login, using the public embed page or a hidden browser. Controlled by Morphe > Feed (Layout before Morphe Patches 2.6.0). |  |
| [Reddit - Show flairs in home feed (Experimental)](#reddit-show-flairs-in-home-feed-experimental) | Shows native post flair badges below titles in the home feed, including cached and joined-community posts. Controlled by Morphe > Feed (Layout before Morphe Patches 2.6.0). |  |
| [Reddit - Show flairs in home feed (Experimental, any version)](#reddit-show-flairs-in-home-feed-experimental-any-version) | Shows native post flair badges below titles in the home feed on any Reddit release whose code is recognized; otherwise it stops without changes. Use instead of the version-specific patch, not together with it. Controlled by Morphe > Feed (Layout before Morphe Patches 2.6.0). |  |
| [Reddit - Show hidden profile activity (Experimental)](#reddit-show-hidden-profile-activity-experimental) | Shows the posts and comments of users who hid them, inside the profile's own Posts and Comments tabs, using Reddit's search with your account. Removed and some mature content may be missing. Controlled by Morphe > Feed (Layout before Morphe Patches 2.6.0). |  |
| [Reddit - Start as guest](#reddit-start-as-guest) | Skips the forced startup login screen using Reddit's native browse-logged-out action. Login remains available from the account menu. Already included upstream in Morphe Patches PR #3109: https://github.com/MorpheApp/morphe-patches/pull/3109 |  |
| [Reddit - Start as guest (Experimental, any version)](#reddit-start-as-guest-experimental-any-version) | Skips the forced startup login screen using Reddit's native browse-logged-out action. Login remains available from the account menu. Works out Reddit's session names from the APK, so it is not tied to a version. Stops without changing the app if they cannot be identified. Use it only when the regular patch does not list your version, never together with it. Already included upstream in Morphe Patches PR #3109: https://github.com/MorpheApp/morphe-patches/pull/3109 |  |

</details>

<details>
<summary>📦 Simple Weight Tracker&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 4.3.1 | 4.0.0 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Simple Weight Tracker - Import weights from JSON](#simple-weight-tracker-import-weights-from-json) | Adds an Import weights button to the Records screen that reads a weights JSON ({"weights":[{"date":<epoch ms>,"weight":<kg>}]}) and inserts the records into Simple Weight Tracker, skipping timestamps that already exist. Verified bytecode targets: Simple Weight Tracker 4.3.1 and 4.0.0. |  |
| [Simple Weight Tracker - Import weights from JSON (Experimental, any version)](#simple-weight-tracker-import-weights-from-json-experimental-any-version) | Adds an Import weights button to the Records screen that reads a weights JSON ({"weights":[{"date":<epoch ms>,"weight":<kg>}]}) and inserts the records into Simple Weight Tracker, skipping timestamps that already exist. Works out the app's database names from the APK, so it is not tied to a version. Stops without changing the app if they cannot be identified. Use it only when the regular patch does not list your version, never together with it. |  |
| [Simple Weight Tracker - Unlock premium](#simple-weight-tracker-unlock-premium) | Unlock Simple Weight Tracker premium features locally and remove the purchase prompts by forcing the native entitlement gates to report an active subscription. Native billing and cache paths are left intact. Verified on 4.3.1 and 4.0.0. |  |
| [Simple Weight Tracker - Unlock premium (Experimental, any version)](#simple-weight-tracker-unlock-premium-experimental-any-version) | Unlock Simple Weight Tracker premium features locally and remove the purchase prompts by forcing the native entitlement gates to report an active subscription. Native billing and cache paths are left intact. No version restriction; requires a unique match for both gates. |  |

</details>

<details>
<summary>📦 TFD Companion&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 1.1.5 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [TFD Companion - NGSM validation diagnostics - Troubleshooting purpose](#tfd-companion-ngsm-validation-diagnostics-troubleshooting-purpose) | Logs NGSM token-result codes and failed validation values under TFD-NGSM. Does not log tokens or change authentication results. |  |
| [TFD Companion - Remove illegal apps detection](#tfd-companion-remove-illegal-apps-detection) | Removes broad MAIN/VIEW package queries while preserving specific app integrations. For Android 11+. Select only one TFD visibility patch. Leaves NGSM and authentication unchanged; other detections may still occur. |  |
| [TFD Companion - Remove illegal apps detection (Experimental)](#tfd-companion-remove-illegal-apps-detection-experimental) | Experimental alternative without a version restriction. Select instead of the regular patch. Requires the original MAIN/VIEW query layout and Android 11+. Future compatibility is not guaranteed. |  |

</details>

<!-- PATCHES_END -->

## Building

This repository uses the official Morphe Gradle plugin and release layout. GitHub credentials with package-read access must be available as `GITHUB_ACTOR` and `GITHUB_TOKEN` for local builds.

For local Windows builds, copy `.env.example` to the ignored `.env` file, insert a GitHub token with `read:packages` access, and run:

```powershell
.\build-local.ps1
```

On Windows, if you use the `.env` file, run the wrapper through `build-local.ps1` so the GitHub package credentials are loaded:

```powershell
.\build-local.ps1 :patches:buildAndroid
.\build-local.ps1 :patches:generatePatchesList
```

You can run `gradlew.bat` directly only when `GITHUB_ACTOR` and `GITHUB_TOKEN` (or the equivalent Gradle properties) are already set in that terminal.

On Linux or macOS:

```bash
./gradlew :patches:buildAndroid
./gradlew :patches:generatePatchesList
```

The generated bundle is written to `patches/build/libs/patches-<version>.mpp`. `patches-list.json`, `patches-bundle.json`, and the generated section of this README are release-owned files and should not be edited manually. App introductions are maintained in `.github/readme-apps/<packageName>.md` and included inside the collapsed app sections by the README generator.

## Patch targets

| App | Package | Supported version | Patch |
| --- | --- | --- | --- |
| Car Scanner ELM OBD2 | `com.ovz.carscanner` | `2.2.64` (arm64), `2.2.52` (arm64), `2.2.42` (arm64 and x86_64), `2.2.21`, `2.1.50` | Premium status; unrestricted experimental alternative; settings/profile and ECU compatibility fixes |
| MEO (Android TV) | `com.alticelabs.meo.androidtv` | `5.7.0` | Side-by-side installation; Spoof supported device |
| NuvioTV | `com.nuvio.tv` | `1.1.0-beta.8` | Android TV launcher channels; Finale dates in library and collections; Keep airing series in Upcoming; Merge tracking progress; Preload streams for next episode; Preload streams in Continue Watching; Preload streams on detail page; Remaining episodes in Continue Watching; Upcoming movie dates in library and collections; Side-by-side installation |
| Reddit | `com.reddit.frontpage` | `2026.52.0`, `2026.37.0` | Content filters (Experimental) and Show flairs in home feed (Experimental) on 2026.52.0; Start as guest on 2026.52.0 and 2026.37.0 |
| Peafowl Theme Maker for EMUI | `h7.hamzio.emuithemeotg` | `GMS_28.0.4`, `GMS_27.5.2`, `GMS_27.5.1` | Unlock Theme Ownership (Experimental) and Bypass Signature Verification (Experimental) on GMS_28.0.4 and GMS_27.5.2 |
| Pillo | `xyz.rtrvr.pillo` | `0.6.31`, `0.6.30`, `0.6.27`, `0.6.20`, `0.6.19` | Hybrid Lock-Screen Notifications |
| Pillo | `xyz.rtrvr.pillo` | `0.6.31`, `0.6.30`, `0.6.27`, `0.6.20` | Import weight history from JSON; Local backup and restore; Weight change summaries; Weight in Progress |
| Pillo | `xyz.rtrvr.pillo` | `0.6.31`, `0.6.30`, `0.6.27` | Export weight history to JSON; Premium and ad-free |

See [AI_Guide.md](AI_Guide.md) for implementation details and device-testing notes.
