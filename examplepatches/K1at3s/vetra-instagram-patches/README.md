<p align="center">
  <img src="assets/vetra-logo.png" width="112" alt="Vetra logo">
</p>

<h1 align="center">Vetra</h1>

<p align="center">
  <a href="https://morphe.software/add-source?github=K1at3s/vetra-instagram-patches">
    <img src="assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
  </a>
</p>

[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/haki27)

**Vetra** is a custom Instagram patch bundle for [Morphe](https://morphe.software), built on top of the **[Melo](https://github.com/kuntal-devrat/Melo)** infrastructure (which itself builds on [Piko](https://github.com/crimera/piko), [HushGram](https://github.com/SysAdminDoc/HushGram), [southstar21](https://github.com/southstar21dev/southstar21-patches), and community pull requests).

Vetra extends Melo with a refined iOS 26 Liquid Glass experience, real refracting glass & progressive blur on DM headers, Reels comfort gestures, embed viewer link presets with live clipboard rewriting, Instants vault fixes, and complete Turkish (`tr-TR`) localization.

---

## What's New in Vetra (Built on Melo)

- **iOS 26 Liquid Glass Overhaul:**
  - Dual-layer AGSL bezel/body optical refraction, dark graphite glass material (`#141619`), refined iPhone floating pill proportions (`54dp` height, `22dp` side margin, `34dp` bottom gap), translucent glass search pill in Settings, and single-fire haptic feedback fix.
  - Reels samples the live video above the pill so the glass stays translucent instead of turning black, while stopping the Reels viewport cleanly above the pill so Instagram's native Litho caption, author, and right rail never clip or overlap.
- **iOS 26 Glass DM Header (`Cam DM üst barı`):**
  - Uses the real `HeaderGlass` AGSL shader + `GlassButtonDrawable` engine on the DM chat header buttons (`<`, Blend, Audio Call, Video Call) as separate non-overlapping refracting circles with press-swell spring physics.
  - Adds a 4-level progressive `EdgeBlurView` behind the DM header and pulls `message_list` seamlessly underneath it so chat messages scroll softly behind the frosted header with zero hard cutoff, while keeping the bottom composer bar stock.
- **Reels Comfort Pack (`Reels comfort`):**
  - **Edge swipe gestures:** Drag along the left edge for screen brightness and along the right edge for media volume without accidentally scrolling Reels.
  - **Long-press clean view:** Press and hold a Reel to temporarily hide all overlays and watch distraction-free.
  - **Auto-scroll:** Automatically advances to the next Reel when playback finishes.
  - All three options include live toggles in **Vetra Settings → Reels** (no app restart required).
- **iOS-Style Animations:**
  - Lightweight GPU-matrix swipe depth on Reels' vertical pager (`PageFx`) and horizontal slide page transitions in Vetra Settings, with zero tab-switch stutter.
- **Embed Viewer Presets & Foreground Clipboard Rewriter:**
  - Built-in embed viewer link presets (`kkinstagram.com` default, `vxinstagram.com`, `ddinstagram.com`, `eeinstagram.com`, `zzinstagram.com`, `instagramez.com`, custom, or off) covering both `/reel/` and `/<username>/reel/` paths.
  - Foreground Main-Looper `ClipboardManager` rewriter ensures copied Reels and post links rewrite reliably even when Instagram bypasses permalink hooks.
- **Instants (Şipşaklar) Vault Fixes:**
  - Filters out and purges Instagram's anonymous `@Biri` NUX demo stock cards, adds `upsert` + thumbnail prefetching, and prevents silent vault deletion on transient load failures.
- **Full Turkish (`tr-TR`) Localization & UI Polish:**
  - 100% Turkish translation coverage across all Vetra settings and a dedicated vector icon for **Instagram Plus**.

---

## Target Compatibility

| Component | Target |
| :--- | :--- |
| **App** | Instagram (`com.instagram.android`) |
| **Version** | `459.1.0.56.68` (`arm64-v8a`, versionCode `386514750`, `minSdk 28`, `.apkm`) |
| **Morphe Patcher** | `2.8.2` (Morphe Manager `2.10.2+`) |

## Using in Morphe Manager

Tap **Add to Morphe** above to add the repository in one tap, or add it manually:

1. Open **Morphe Manager** → **Settings** → **Patch Sources** → **Add source**.
2. Enter the repository URL:
   ```text
   https://github.com/K1at3s/vetra-instagram-patches
   ```
   *(Direct bundle JSON URL: `https://raw.githubusercontent.com/K1at3s/vetra-instagram-patches/main/patches-bundle.json`)*
3. Select your Instagram `459.1.0.56.68` `.apkm` split bundle, choose your patches, and patch.

Prebuilt `.mpp` bundles are published on [GitHub Releases](https://github.com/K1at3s/vetra-instagram-patches/releases).

---

## Included Patches (87)

> [!WARNING]
> **Account safety note:** Most visual, navigation, and privacy patches run strictly on-device. However, **`Custom color for Notes text & bubble`** sends non-standard custom hex colors to Instagram's servers when posting a Note, which carries a higher risk of server-side flags or account restrictions. Enable and use custom Note colors at your own risk (testing on a secondary account first is recommended).

| Patch | Description | Default | Source |
| :--- | :--- | :--- | :--- |
| `Add settings` | Adds Vetra settings inside Instagram with full EN/TR localization | On | Piko + Melo + Vetra |
| `App lock` | Guards Instagram behind fingerprint, face, or screen lock with configurable re-lock timeout and hidden recent-apps preview (toggle off by default in Security) | On | [HazyArc14](https://github.com/HazyArc14) / [PilaScat](https://github.com/PilaScat) ([piko#2245](https://github.com/crimera/piko/pull/2245), [#2318](https://github.com/crimera/piko/pull/2318)) + [Hushfeed](https://github.com/SysAdminDoc/hushfeed) |
| `Ask before a call` | Asks you to confirm before a call starts from a chat (toggle in Direct Messages); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Ask before a follow` | Asks you to confirm before a follow button follows someone (toggle in Profile); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Change app icon` | Changes the launcher icon | On | Piko |
| `Change like animation` | Selects from built-in like animations | On | Piko |
| `Chat history tools` | Jumps to the first message or a date from the top of a chat (toggle in Direct Messages); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Clear the media cache` | Deletes Instagram's saved copies of photos and videos past a size you pick, or right away (toggle in System); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Clone` | Changes package name (`com.instagram.android.vetra`) and app name (`Vetra Instagram`) for side-by-side install | Off | Piko + Vetra |
| `Copy comment` | Adds buttons to copy comments and commenter usernames on posts and reels | On | Piko |
| `Custom color for Notes text & bubble` | Adds custom text and thought-bubble color swatches directly inside the Notes Bubble Editor color pager. **Higher account risk:** sends custom color values to Instagram servers | On *(toggle off by default in Vetra Settings)* | [ViictorNunes](https://github.com/ViictorNunes) ([piko#2088](https://github.com/crimera/piko/pull/2088)) + Melo |
| `Custom emoji font` | Imports or deletes a custom emoji font | On | Piko |
| `Custom font` | Replaces the app font from storage | On | Piko |
| `Custom sharing domain` | Rewrites share & copied clipboard links for posts, reels, and stories with embed viewer presets (`kkinstagram.com` default, `vx`, `dd`, `ee`, `zz`, `instagramez`, custom) | On | Piko + Vetra |
| `Customise story ring size` | Customizes story ring dimensions | On | Piko |
| `Customise story timestamp` | Customizes story timestamp display | On | Piko |
| `Customize navigation bar` | Reorders or hides tabs in the bottom navigation bar | On | Piko |
| `Data saver` | Loads smaller photos and starts videos at the lowest quality, optionally only on mobile data (toggle in System); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Disable Play Store updates` | Sets manifest `versionCode` to max int to block Play Store overwrites | On | Piko |
| `Disable Reels scrolling` | Disables endless vertical scrolling in Reels | On | Piko |
| `Disable ads` | Hides sponsored ads | On | Piko |
| `Disable comments` | Disables comments and hides comment buttons | On | Piko |
| `Disable disappearing messages swipe` | Prevents swiping up in DMs from enabling disappearing mode | On | Piko |
| `Disable discover people` | Hides suggested accounts | On | Piko |
| `Disable double tap like` | Disables double-tap to like on posts, reels, comments, and messages | On | Piko |
| `Disable explore` | Disables the Explore feed | On | Piko |
| `Disable highlights` | Hides profile highlights | On | Piko |
| `Disable screenshot detection` | Disables screenshot detection in DMs | On | Piko |
| `Disable stories` | Disables stories | On | Piko |
| `Disable story flipping` | Prevents automatic advancement to the next story | On | Piko |
| `Disable swipe to create` | Prevents swiping right on the home feed to open the camera | On | Piko |
| `Disable swipe-up quick reactions` | Prevents swiping up on a story from opening quick reactions | On | Piko |
| `Disable typing status` | Hides the typing indicator in DMs | On | Piko |
| `Disable video autoplay` | Disables automatic video playback | On | Piko |
| `Don't reply on comment tap` | Prevents tapping a comment row from opening the reply composer (Reply button unchanged; toggle off by default in Posts) | On | [HushGram](https://github.com/SysAdminDoc/HushGram) |
| `Double tap to skip on Reels` | Double tap the left or right side of a reel to go 10 seconds back or ahead (toggle in Reels); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Download media` | Downloads posts, reels, stories, and highlights | On | Piko |
| `Download voice message` | Enables downloading DM voice messages | On | Piko |
| `External downloader` | Forwards post links to an external downloader app | On | Piko |
| `Filter stories` | Filters stories in the tray by category | On | Piko |
| `Find the reel you came from` | Scrolls to and outlines the reel you came from (including photo Reels & feed header taps, with optional tap-to-search button; toggles off by default in Reels) | On | [PrathxmOp](https://github.com/PrathxmOp) ([piko#2476](https://github.com/crimera/piko/pull/2476)) + [HushGram](https://github.com/SysAdminDoc/HushGram) + Melo |
| `Fix story position` | Removes doubled top status-bar offset in modal stories | On | [SaintMusa](https://github.com/SaintMusa) ([piko#2438](https://github.com/crimera/piko/pull/2438)) |
| `Focus Lock` | Locks Reels/Explore blocking for a selected duration | On | Piko |
| `Friendship status indicator` | Shows follow-back indicators on profiles and lists | On | Piko |
| `Glass navigation bar` | iOS 26 Liquid Glass floating pill, dual-layer AGSL optics, DM header glass buttons & progressive top blur, Home/Explore header blur, Reels live top-edge sampling, iOS swipe/settings animations, and legacy fallback | On | [southstar21](https://github.com/southstar21dev/southstar21-patches) + [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) + Melo + Vetra |
| `Hidden chats` | Moves selected DM threads into a separate inbox | On | Piko |
| `Hide AI-labeled reels` | Leaves out reels that carry Instagram's own AI label (toggle in Reels); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Hide paid partnership Reels` | Leaves out reels labeled as a paid partnership or boosted (toggle in Reels); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Hide reels by caption words` | Leaves out reels whose caption holds a word from your list or is in a language you pick (toggle in Reels); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Hide Reels comment bar` | Hides the comment bar at the bottom of Reels | On | Piko |
| `Hide Reels follow button` | Hides the follow button on Reels | On | Piko |
| `Hide feed posts` | Filters feed post types | On | Piko |
| `Hide group creation button on sharesheet` | Hides group creation on the sharesheet | On | Piko |
| `Hide hidden requests` | Hides hidden message requests in DMs | On | Piko |
| `Hide Meta AI` | Removes Meta AI across search bars, DMs, home top bar, reels menus, share sheet, profile, stories, feed, and restyle credits | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Piko |
| `Hide like buttons` | Hides like buttons on selected surfaces | On | Piko |
| `Hide notes tray` | Hides the DM notes tray | On | Piko |
| `Hide reels with few views` | Leaves out reels outside the view, like, comment, share and age limits you pick (toggle in Reels); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Hide reels you've seen` | Leaves out reels you've already watched (toggle in Reels); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Hide reshare button` | Hides the reshare button on posts and reels | On | Piko |
| `Hide save buttons` | Hides save buttons on selected surfaces | On | Piko |
| `Hide share button` | Hides share buttons on selected surfaces | On | Piko |
| `Hide stories tray` | Hides the stories tray on the home feed | On | Piko |
| `Hide story follow button` | Hides the follow button on stories | On | Piko |
| `Hide suggested content` | Hides suggested posts, reels, and threads | On | Piko |
| `Hide Instants` | Hides the stack of Instants in DMs and the camera's Instants mode (toggle off by default in Instants) | On | Piko + Vetra |
| `Hide the comment emoji row` | Hides the quick emoji row above the comment box | On | Piko + Vetra |
| `Improve image viewing` | Requests full-resolution image variants | On | Piko |
| `Inbox lock` | Guards the DM inbox behind biometric or device lock | On | Piko |
| `Keep a seek bar on Reels` | Shows seek bar on all Reels including short and photo-with-music reels, with timestamp label, button/vertical-swipe pass-through, and placement/touch options | On | [HushGram](https://github.com/SysAdminDoc/HushGram) |
| `Keep playing in the background` | Keeps a video playing with sound when you leave Instagram or turn the screen off (toggle in System); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Keep the reel speed` | Keeps a locked 2x speed on for the next reels (toggle in Reels); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Limit feed to following profiles` | Restricts the home feed to followed profiles | On | Piko |
| `Loop story` | Loops the current story instead of advancing | On | Piko |
| `Make ephemeral media permanent` | Preserves unexpired view-once/replayable media as permanent | On | Piko |
| `Mark as read after reply` | Sends read receipts only after replying when viewing DMs anonymously | On | Piko |
| `Mark chat as read manually` | Adds a manual mark-as-read action in DMs | On | Piko |
| `More options on post` | Adds extra copy/inspect actions on posts | On | Piko |
| `More options on profile` | Adds extra copy/download actions on profiles | On | Piko |
| `Open links externally` | Opens links in the default system browser | On | Piko |
| `Pause Reels watch history` | Stops reporting Reels watch time | On | Piko |
| `Pinch to zoom on Reels` | Zooms into a playing reel with two fingers (toggle in Reels); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Recommended flags` | Curated MobileConfig flag presets | On | Piko |
| `Reels comfort` | Adds left/right edge brightness & volume swipe gestures, long-press clean view, and Reels auto-scroll with live toggles in Vetra Settings | On | Vetra |
| `Remove empty bottom space` | Removes extra bottom padding under the navigation bar | On | Piko |
| `Resume Reels after scrolling` | Resumes Reels playback positions after scrolling back | On | Piko |
| `Rounded media corners in feed and story` | Rounds feed/story media corners and optionally enables carousel peek (toggles off by default in Story and Posts) | On | [vippium](https://github.com/vippium) ([piko#2432](https://github.com/crimera/piko/pull/2432)) |
| `Sanitize share links` | Removes tracking parameters from shared URLs | On | Piko |
| `Save chat photos and videos` | Adds native Save to long-press menu on plain gallery photos and videos in DMs (toggle off by default in Downloads) | On | [jizzy002](https://github.com/jizzy002) ([HushGram#1040](https://github.com/SysAdminDoc/HushGram/pull/1040)) |
| `Save Instants` | Archives viewed Instants locally with anonymous NUX demo filtering and thumbnail prefetching | On | Piko + Vetra |
| `Save deleted messages` | Stores incoming DMs locally with deleted-message inbox and inline chat retention | On | Piko + [kuntal-devrat](https://github.com/kuntal-devrat) ([piko#2539](https://github.com/crimera/piko/pull/2539)) |
| `Save media comment` | Adds a download button to media comments | On | Piko |
| `Search comments` | Adds a search box above a post's comments (toggle in Posts); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Seek bar on feed videos` | Adds a draggable bar to videos in the feed, with an optional time label (toggle in Posts); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Seek bar on stories` | Adds a draggable bar to video stories, with an optional time label (toggle in Story); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Send keyboard GIFs` | Sends GIFs from system keyboards directly in DMs | On | Piko |
| `Sent follow requests` | Lists the accounts you've asked to follow that haven't accepted yet (toggle in Profile); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Show a post's exact time` | Shows the date and time of a post instead of how long ago it was (toggle in Posts); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Show a reel's exact time` | Adds the date and time under a reel's author (toggle in Reels); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Show hidden like counts` | Shows like counts their owner hid, when Instagram's reply still has them (toggle in Posts); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Speed button on stories` | Adds a 1.5x / 2x speed button to video stories (toggle in Story); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Spoof location` | Tells Instagram your phone is at a place you pick (toggle in System); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Swipe through a chat's photos and posts` | Lets you swipe between a chat's photos and shared posts without backing out to the thread | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Melo |
| `Swipe through a chat's reels` | Lets you swipe continuously through reels shared inside a DM thread (toggle off by default in Direct Messages) | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Melo |
| `Tap a feed video to pause it` | Pauses a feed video in place instead of opening it in Reels (toggle in Posts); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Theme` | Material You and AMOLED theming | On | Piko |
| `Translate comments automatically` | Translates comments and captions Instagram offers to translate (toggle in Posts); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `Unlock developer options` | Unlocks Instagram Developer Options via long-press on the home icon | On | Piko |
| `Upload stories at full quality` | Posts video stories at 1080p and a higher bitrate (toggle in Story); off by default | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Vetra |
| `View DMs anonymously` | Prevents sending read receipts in DMs | On | Piko |
| `View live anonymously` | Prevents joining viewer lists in Livestreams | On | Piko |
| `View stories anonymously` | Prevents appearing in story viewer lists | On | Piko |
| `View story mentions` | Displays visible and hidden story mentions | On | Piko |

---

## Building from Source

Requires JDK 17+, Android SDK (`local.properties` with `sdk.dir=...` or `ANDROID_HOME`), and GitHub Packages credentials (`GITHUB_ACTOR` / `GITHUB_TOKEN`, or `gpr.user` / `gpr.key` in `~/.gradle/gradle.properties`):

```bash
./gradlew :extensions:instagram:test \
  :patches:checkStringResources \
  :patches:checkExtensionDescriptors \
  :patches:test \
  buildAndroid
```

The built bundle is written to `patches/build/libs/patches-<version>.mpp`.

To try the patches on another Instagram version (needs Python 3.12+, [morphe-desktop](https://github.com/MorpheApp/morphe-desktop) and a keystore, see the paths at the top of `scripts/vetra.py`):

```bash
python scripts/port-instagram.py <new .apkm>            # report in build/port/<version>/report.md
python scripts/port-instagram.py <new .apkm> --accept   # move the project once the report is clean
```

## Attribution & License

Vetra is built upon **[Melo](https://github.com/kuntal-devrat/Melo)** and is licensed under the **GNU General Public License v3.0** ([LICENSE](LICENSE)).  
Special thanks to **[RyukGram](https://github.com/faroukbmiled/RyukGram)** for inspiring the **Instagram Plus** toggles, and to Melo, Piko, HushGram, southstar21, Morphe, ReVanced, and community contributors — full attribution notices are maintained in [CREDITS.md](CREDITS.md) and [NOTICE](NOTICE).
