# ggyasin-morphe-patches

Local [Morphe](https://github.com/MorpheApp) patches for Android apps.

## Add to Morphe

[Add this patch source to Morphe](https://morphe.software/add-source?github=ggYasin/ggyasin-morphe-patches)

Or in Morphe Manager open **Sources**, tap **+**, choose **Remote**, and enter
`github.com/ggYasin/ggyasin-morphe-patches`.

The source follows the standard release flow: stable patches come from `main`, and
turning on **Pre-release patches** in the source's options follows `dev`.

## Compatibility

- App: ZenSMS
- Package: `com.zensms.app`
- Versions: `1.2.16` (`153`), `1.2.04` (`141`)
- Input format: XAPK

- App: Offline Games
- Package: `com.JindoBlu.OfflineGames`
- Versions: `3.17.1` (`3483`, `arm64-v8a`), `3.15.3` (`3327`, `arm64-v8a`), `3.14.1` (`3204`, `armeabi-v7a`)
- Input format: complete APKS or XAPK bundle

- App: Bale
- Package: `ir.nasim`
- Versions: `10.05.08 (180792)`
- Input format: APK from bale.ai

- App: 9GAG
- Package: `com.ninegag.android.app`
- Versions: `8.30.07` (`80300700`), `8.26.1` (`80260100`), `8.23.0` (`80230000`)
- Input format: APK

- App: BimiBoo Puzzles
- Package: `com.bimiboo.puzzles`
- Version: `3.45` (`1353`, `arm64-v8a`)
- Input format: complete base + ARM64 split APKS/XAPK
- Opt-in patch: **Play all BimiBoo Puzzles characters**. Two branches in the
  menu pack-open and in-scene character-open rules change to their existing success paths. This is a static
  native-code patch, not a purchase or subscription change. Gameplay on a real
  device has not yet been verified; see [3.45 evidence](docs/bimiboo-3.45.md).

- App: BimiBoo Play and Learn
- Package: `com.bimiboo.playandlearn`
- Version: `1.135` (`1281`, `arm64-v8a`)
- Input format: complete base + ARM64 split APKS/XAPK
- Opt-in patch: **Play all PlayAndLearn counting-game main-menu buttons**. Six
  local native consumer edits cover menu presentation, scene launch, per-scene
  paywall Image setup and tap handling, collider interaction and camera navigation;
  no global ownership/store code changes. The first four-site v1.14.0 build left
  an in-scene paywall; see [1.135 evidence and limits](docs/playandlearn-1.135.md).
  All 30 serialized menu scenes and their blocker components are present in the
  base APK, but corrected-build device gameplay is unverified.

- App: BimiBoo Mysteries
- Package: `com.bimiboo.mysteries`
- Version: `2.92` (`1347`, `arm64-v8a`)
- Input format: complete base + ARM64 split APKS/XAPK
- Opt-in patch: **Play all BimiBoo Mysteries worlds**. One shared native enum
  gate opens all ten implemented worlds' access states; unimplemented game/world
  combinations and scene-availability checks remain intact. No device gameplay
  test yet; see [2.92 evidence and limits](docs/mysteries-2.92.md).

## Patches

<!-- PATCHES_START EXPANDED -->
> **[v1.15.0](https://github.com/ggYasin/ggyasin-morphe-patches/releases/tag/v1.15.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;23 patches total
<details open>
<summary>📦 Bale&nbsp;&nbsp;•&nbsp;&nbsp;10 patches</summary>
<br>

**🎯 Supported versions:**

| 10.05.08 (180792) |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Allow copy, forward and save in protected chats](#allow-copy-forward-and-save-in-protected-chats) | Removes the app's content protection limits in restricted groups and channels. The server can still reject a forward. |  |
| [Appear offline](#appear-offline) | Always reports your presence as offline, also while the app is open. |  |
| [Do not count channel post views](#do-not-count-channel-post-views) | Still shows view counts on channel posts without adding your view to them. |  |
| [Hide my phone number](#hide-my-phone-number) | Shows your number as dots, except the last two digits, on the account info screen. Copying it still copies the full number. |  |
| [Hide read receipts](#hide-read-receipts) | Does not tell the server that you read messages. Chats are still marked as read on this phone. Choosing Mark as read in the chat list still tells the server. |  |
| [Hide story views](#hide-story-views) | Does not report that you viewed a story. The story is still marked as seen on this phone. |  |
| [Hide typing status](#hide-typing-status) | Does not send typing, recording or uploading activity to others. |  |
| [Keep deleted messages](#keep-deleted-messages) | Ignores deletions made by others, so messages already on this phone stay, with a "Deleted" line added to their text or caption. Your own deletions still work. Deletions made from your other devices are kept too. |  |
| [Keep edit history](#keep-edit-history) | When someone else edits a message, keeps the previous text below the new one. |  |
| [Remove ads](#remove-ads) | Does not load the banner under the chat title, ads in the chat list, or bot and sponsored-message ads, and turns off Bale's other ad features. |  |

</details>

<details open>
<summary>📦 9GAG&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 8.30.07 | 8.26.1 | 8.23.0 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Deactivate Firebase Analytics (9GAG)](#deactivate-firebase-analytics-9gag) | Optional: disables Firebase Analytics collection using its documented manifest setting. Does not remove Firebase services. |  |
| [Remove 9GAG ads, promoted posts and trackers](#remove-9gag-ads-promoted-posts-and-trackers) | Disables ad gates and bottom-banner initialization, filters promoted feed posts, and blocks listed ad/tracking hosts. |  |

</details>

<details open>
<summary>📦 ZenSMS&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 1.2.16 | 1.2.04 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Expanded OTP detection](#expanded-otp-detection) | Extends ZenSMS's original OTP extractor with universal and Persian patterns. |  |
| [RTL SMS lists](#rtl-sms-lists) | Adds RTL conversation rows while keeping conversation titles left to right. |  |
| [enable premium state](#enable-premium-state) | Makes synchronous and reactive premium checks report true. |  |

</details>

<details open>
<summary>📦 Offline Games&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**🎯 Supported versions:**

| 3.17.1 | 3.15.3 | 3.14.1 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Fast Offline Games startup](#fast-offline-games-startup) | Stops the loading screen waiting for Firebase/Remote Config and country lookup, and initializes ads in the background. On 3.17.1 the consent information request gets a one-second timeout. |  |
| [In-house ad only](#in-house-ad-only) | Stops Offline Games from requesting rewarded ads, so the game always falls back to its own in-house ad. Banners and interstitials are untouched. |  |
| [Instant in-house ad close](#instant-in-house-ad-close) | Shows the house-ad close button on opening, hides the countdown, and initializes its counter as complete. Loads patched native code for mounted installs. |  |
| [Tap to close in-house ads](#tap-to-close-in-house-ads) | Tapping the ad closes it just like the X button, including the usual reward callback. |  |
| [Unlimited Save me](#unlimited-save-me) | Removes the per-run limit in Jump and the stage and session limits in Matching Numbers when a rescue is available. The usual reward and board checks still apply. |  |

</details>

<details open>
<summary>📦 BimiBoo Mysteries&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2.92 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Play all BimiBoo Mysteries worlds](#play-all-bimiboo-mysteries-worlds) | Opens all ten worlds at the shared 2.92 ARM64 world-state gate. Does not modify store purchases, subscriptions or level progress. |  |

</details>

<details open>
<summary>📦 BimiBoo Puzzles&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.45 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Play all BimiBoo Puzzles characters](#play-all-bimiboo-puzzles-characters) | Open the menu packs and character blockers in BimiBoo Puzzles 3.45 ARM64; does not modify purchases, subscriptions, or the restore flow. |  |

</details>

<details open>
<summary>📦 BimiBoo Play and Learn&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.135 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Play all PlayAndLearn counting-game main-menu buttons](#play-all-playandlearn-counting-game-main-menu-buttons) | Routes the 1.135 ARM64 menu and click to existing open activity paths, disables the in-scene paywall blocker Image, enables local input and preserves camera navigation. Does not modify store receipts, subscription ownership or install missing scenes. |  |

</details>

<!-- PATCHES_END -->

## Patch details

### Enable premium state

Makes ZenSMS's synchronous and reactive premium-state checks report enabled.

### Expanded OTP detection

Keeps ZenSMS's original OTP handler and extends only its existing extractor.
Three stock regex slots gain universal one-time-password wording plus Persian
`کد`, `رمز`, and `رمز پویا` contexts, including Persian and Arabic-Indic digits.
The stock candidate validator remains in control, with a maximum length of ten
characters. Each expanded regex rejects its match when `تخفیف` occurs anywhere
in the SMS body. ZenSMS's other stock regex and fallback paths are unchanged.

The patterns avoid Java's unsupported `UNICODE_CHARACTER_CLASS` flag and use
explicit Persian/Arabic character boundaries where needed.

The patch has no OTP runtime extension, custom handler, configuration option,
or injected validator instructions. It changes three existing regex constants
and the stock validator's maximum-length constant.

### RTL SMS lists

Adds one switch at the bottom of **Settings → Appearance**:

- **RTL conversation list** mirrors conversation rows and previews while keeping
  contact names and phone numbers left to right and physically right-aligned.

The patch is selected by default. Its in-app switch defaults to off and stores
its state in app-private local preferences.

### In-house ad only

Routes the shared rewarded-ad decision to the game's existing house-ad fallback
and disables the dedicated rewarded-ad download adapter. The callback is already
initialized before the redirect. Banner and interstitial adapters are separate.

### Instant in-house ad close

Activates the house-ad close button when the popup opens, hides its countdown
wrapper, and initializes the counter to zero. The normal close handler and its
reward callback are preserved. This applies to the shared Save-me/hint house-ad
popup across the collection.

### In-house ad not clickable

Makes the verified `HouseAdPopupView.OpenStorePage()` handler return immediately.
The close handler remains functional.

### Fast Offline Games startup

Stops the loading screen waiting for Firebase/Remote Config around the 35–40%
stage and for a pending country lookup. Advertising initialization uses the
game's existing parallel path. Requests can continue in the background; this
does not disable the game's internet access. Cached/default configuration and
normal consent handling remain available. See the [startup analysis](docs/offlinegames-startup.md).

All four Offline Games patches are opt-in and support `3.17.1` (`3483`) and
`3.15.3` (`3327`) ARM64, and `3.14.1` (`3204`) ARMv7, from a complete XAPK or APKS. Each build has its own
independently verified native instruction table. A normalized whole-library
SHA-256 check accepts original and known previously patched inputs, while
rejecting unknown changes. Obsolete edits from earlier releases are restored.

**Mounted installations:** all four depend on a shared Unity native loader fix.
Unity normally loads Android's extracted original libraries, which mounting only
the base APK does not update. The fix extracts and verifies the Unity libraries
from the mounted APK into an app-private, content-addressed directory and points
Unity there. First launch requires roughly 88 MB extra storage for ARMv7 or
110 MB for ARM64. Repatch and
replace the mount after updating the source; a source update alone cannot change
the running game. See [native-loading investigation and device checks](docs/offlinegames-native-loading.md).

Native loading is now strict: the loader cannot silently retry by library name
and pick the installed stock copy. All three Unity libraries must map from the
verified directory before Unity is marked ready; canonical filesystem aliases
are accepted. A failure uses Unity's error dialog and saves
`patchlab-native-load-error.txt` in the app's external-files directory. See the
[strict-loading change and reporting steps](docs/offlinegames-strict-loader.md).
This reports native loading failures rather than claiming an Android linker
restriction is fixed without a device test.

The three ZenSMS patches are selected by default. The Offline Games patches are
opt-in.

### Remove 9GAG ads, promoted posts and trackers

The main 9GAG patch, selected by default. Derived from the Adobo patch project
under the same GPLv3 licence; see [NOTICE](NOTICE) for attribution and the
upstream baseline commit.

It does four things:

- **Disables the ad gate.** Each supported version uses its own validated
  ad-control methods; the old Boolean gate is not injected into 8.26.1's
  new block-reason flow. Entitlement and billing state are not changed.
- **Filters promoted feed posts.** It forces the existing hide-promoted argument
  of the display query (`Ld44;->j` in 8.26.1, `Lhx3;->j` in 8.23.0) to true,
  reusing 9GAG's own filter rather than editing the underlying `d()` query
  builder, whose other callers perform database maintenance.
- **Stops the bottom banner.** The dedicated bottom-adhesion initializer
  (`Lg3b;->f` in 8.26.1, `Lo02;->i` in 8.23.0) is made to set its supplied
  frame to `GONE`, clear its children and return, after which four compiled
  layouts also set the banner container to zero height and `gone`.
- **Blocks ad and tracking hosts.** A fixed list of ad, analytics and attribution
  hosts is rewritten to `0.0.0.0` in both string constants and bytecode string
  references. This is a finite list, not proof that every tracker is blocked.

Version-specific targets are checked against validated signatures, instruction
counts, and semantic references before editing. Candidates must be unique, so a
changed build is rejected rather than patched blindly. These guards are not a
whole-method instruction hash.

Both 8.26.1 configurations (main-only and optional Analytics) pass 39 static
checks against rebuilt signed APKs. Device behavior is not yet verified. See
[8.26.1 analysis and validation](docs/ninegag-8.26.1.md).

### Deactivate Firebase Analytics (9GAG)

Optional and disabled by default. Sets the SDK's documented
`firebase_analytics_collection_deactivated` manifest flag. Firebase
initialization, services, messaging and Remote Config stay intact, and no
Firebase service is removed.

## Build

Run the **Build MPP** GitHub Actions workflow, or build locally with:

```shell
./gradlew :extensions:extension:testDebugUnitTest :extensions:offlinegames:testDebugUnitTest :patches:buildAndroid
```

The bundle is written under `patches/build/libs/`. See [LAB_GUIDE.md](LAB_GUIDE.md)
for local import and test-device instructions.

## License

This project is licensed under the [GNU General Public License v3.0](LICENSE).
