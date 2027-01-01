<p align="center">
  <a href="assets/meloneko-banner.mp4">
    <img src="assets/meloneko-banner.gif" width="720" alt="Meloneko banner">
  </a>
</p>

# Meloneko

> Formerly known as **Melo**.

Instagram patches for [Morphe](https://morphe.software), built on [Piko](https://github.com/crimera/piko) with selected features from [HushGram](https://github.com/SysAdminDoc/HushGram) and community pull requests.

## Target Compatibility

| Component | Target |
| :--- | :--- |
| **App** | Instagram (`com.instagram.android`) |
| **Version** | `459.1.0.56.68` (`arm64-v8a`, versionCode `386514750`, `minSdk 28`, `.apkm`) |
| **Morphe Patcher** | `2.8.2+` (Morphe Manager `2.10.2+`) |

## Using in Morphe Manager

1. Open **Morphe Manager** → **Settings** → **Patch Sources** → **Add source**.
2. Enter the repository URL:
   ```text
   https://github.com/kuntal-devrat/Melo
   ```
   *(Direct bundle JSON URL: `https://raw.githubusercontent.com/kuntal-devrat/Melo/main/patches-bundle.json`, or switch to **Use pre-releases** / `https://raw.githubusercontent.com/kuntal-devrat/Melo/dev/patches-bundle.json` for `dev` builds)*
3. Select your Instagram `459.1.0.56.68` `.apkm` split bundle, choose your patches, and patch.

Prebuilt `.mpp` bundles are also available on [GitHub Releases](https://github.com/kuntal-devrat/Melo/releases).

## Included Patches (88)

> [!WARNING]
> **Account safety:** Most patches only run on your device. **`Custom color for Notes text & bubble`** and **`Allow long Instants`** (videos over 6.5s) send non-standard data to Instagram's servers, which carries a higher risk of account restrictions. Both ask for confirmation in settings first. Test them on a secondary account if you're unsure.

| Patch | Description | Default | Source |
| :--- | :--- | :--- | :--- |
| `Add settings` | Adds Meloneko settings inside Instagram (with optional **Hide Meloneko settings from profile** toggle, off by default in Appearance with lockout protection, and a one-time New Year 2027 greeting on Jan 1) | On | Piko + Meloneko |
| `App lock` | Guards Instagram behind fingerprint, face, or screen lock with configurable re-lock timeout and hidden recent-apps preview (toggle off by default in Security) | On | [HazyArc14](https://github.com/HazyArc14) / [PilaScat](https://github.com/PilaScat) ([piko#2245](https://github.com/crimera/piko/pull/2245), [#2318](https://github.com/crimera/piko/pull/2318)) + [Hushfeed](https://github.com/SysAdminDoc/hushfeed) |
| `Change app icon` | Changes the launcher icon | On | Piko |
| `Change like animation` | Selects from built-in like animations | On | Piko |
| `Clone` | Changes package name (`com.instagram.android.meloneko`) and app name (`Meloneko Instagram`) for side-by-side install | Off | Piko |
| `Copy comment` | Adds buttons to copy comments and commenter usernames on posts and reels | On | Piko |
| `Custom color for Notes text & bubble` | Adds custom text and thought-bubble color swatches directly inside the Notes Bubble Editor color pager (page 1 slots 1–2, shifting IG swatches right across an extra section). **Higher account risk:** sends custom color values to Instagram servers | On *(toggle off by default in settings)* | [ViictorNunes](https://github.com/ViictorNunes) ([piko#2088](https://github.com/crimera/piko/pull/2088)) + Meloneko |
| `Custom emoji font` | Imports or deletes a custom emoji font | On | Piko |
| `Custom font` | Replaces the app font from storage | On | Piko |
| `Custom sharing domain` | Rewrites share domains for posts, reels, and stories | On | Piko |
| `Customise story ring size` | Customizes story ring dimensions | On | Piko |
| `Customise story timestamp` | Customizes story timestamp display | On | Piko |
| `Customize navigation bar` | Reorders or hides tabs in the bottom navigation bar and optionally adds a Saved shortcut | On | Piko + Meloneko |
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
| `Download media` | Downloads posts, reels, stories, and highlights (with optional compatible H.264/MP4 selection and hardware VP9/AV1 → H.264 conversion for WhatsApp & CapCut; toggles off by default in Downloads) | On | Piko + [HushGram](https://github.com/SysAdminDoc/HushGram) + Meloneko |
| `Download voice message` | Enables downloading DM voice messages | On | Piko |
| `External downloader` | Forwards post links to an external downloader app | On | Piko |
| `Filter stories` | Filters stories in the tray by category | On | Piko |
| `Find the reel you came from` | Scrolls to and outlines the reel you came from (including photo Reels & feed header taps, with optional tap-to-search button; toggles off by default in Reels) | On | [PrathxmOp](https://github.com/PrathxmOp) ([piko#2476](https://github.com/crimera/piko/pull/2476)) + [HushGram](https://github.com/SysAdminDoc/HushGram) + Meloneko |
| `Fix story position` | Removes doubled top status-bar offset in modal stories | On | [SaintMusa](https://github.com/SaintMusa) ([piko#2438](https://github.com/crimera/piko/pull/2438)) |
| `Focus Lock` | Locks Reels/Explore blocking for a selected duration | On | Piko |
| `Friendship status indicator` | Shows follow-back indicators on profiles and lists | On | Piko |
| `Glass navigation bar` | Replaces the bottom tab bar with an iOS 26 Liquid Glass pill powered by Glass Garage & Glass Studio (Droplet style, live blur, edge refraction, glide gestures, header blur, Bottom edge blur toggle, Reels seekbar placement), plus a grouped Meloneko Glass extras panel (Share menu, Comments with ambient light & deep blur, 3-line/generic & modal sheets, DM thread, Story bar, secondary headers, and feed pills; Search/Explore freeze fix, comment-sheet inset/IME fixes, and Glass Studio restart ANR fix; toggle off by default in Appearance) | On | [southstar21](https://github.com/southstar21dev/southstar21-patches) + [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) + Meloneko |
| `Hidden chats` | Moves selected DM threads into a separate inbox | On | Piko |
| `Hide Reels comment bar` | Hides the comment bar at the bottom of Reels | On | Piko |
| `Hide Reels follow button` | Hides the follow button on Reels | On | Piko |
| `Hide feed posts` | Filters feed post types | On | Piko |
| `Hide group creation button on sharesheet` | Hides group creation on the sharesheet | On | Piko |
| `Hide hidden requests` | Hides hidden message requests in DMs | On | Piko |
| `Hide Meta AI` | Removes Meta AI across search bars, DMs, home top bar, reels menus, share sheet, profile, stories, feed, and restyle credits | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Piko |
| `Hide like buttons` | Hides like buttons on selected surfaces | On | Piko |
| `Hide notes tray` | Hides the DM notes tray | On | Piko |
| `Hide reshare button` | Hides the reshare button on posts and reels | On | Piko |
| `Hide save buttons` | Hides save buttons on selected surfaces | On | Piko |
| `Hide share button` | Hides share buttons on selected surfaces | On | Piko |
| `Hide stories tray` | Hides the stories tray on the home feed | On | Piko |
| `Hide story follow button` | Hides the follow button on stories | On | Piko |
| `Hide suggested content` | Hides suggested posts, reels, and threads | On | Piko |
| `Improve image viewing` | Requests full-resolution image variants | On | Piko |
| `Inbox lock` | Guards the DM inbox behind biometric or device lock | On | Piko |
| `Keep a seek bar on Reels` | Shows seek bar on all Reels including short and photo-with-music reels, with timestamp label, button/vertical-swipe pass-through, and placement/touch options in Liquid Glass settings (toggle off by default in Reels) | On | [HushGram](https://github.com/SysAdminDoc/HushGram) |
| `Limit feed to following profiles` | Restricts the home feed to followed profiles | On | Piko |
| `Loop story` | Loops the current story instead of advancing | On | Piko |
| `Make ephemeral media permanent` | Preserves unexpired view-once/replayable media as permanent | On | Piko |
| `Mark as read after reply` | Sends read receipts only after replying when viewing DMs anonymously | On | Piko |
| `Mark chat as read manually` | Adds a manual mark-as-read action in DMs | On | Piko |
| `More options on post` | Adds extra copy/inspect actions on posts | On | Piko |
| `More options on profile` | Adds extra copy/download actions on profiles | On | Piko |
| `No menu on a long press` | Prevents holding a reel from opening Instagram's long-press menu while keeping 2x edge hold and the three-dot menu working (toggle off by default in Reels) | On | [HushGram](https://github.com/SysAdminDoc/HushGram) |
| `Open links externally` | Opens links in the default system browser | On | Piko |
| `Pause Reels watch history` | Stops reporting Reels watch time | On | Piko |
| `Recommended flags` | Curated MobileConfig flag presets | On | Piko |
| `Remove empty bottom space` | Removes extra bottom padding under the navigation bar | On | Piko |
| `Resume Reels after scrolling` | Resumes Reels playback positions after scrolling back | On | Piko |
| `Rounded media corners in feed, story and reels` | Rounds feed, story, and reel media corners with **Less Rounded**, **Medium**, and **High** (`16` / `24` / `30 dp`) presets (following video bounds on letterboxed Reels) and optional carousel peek (toggles off by default in Story, Posts, and Reels) | On | [vippium](https://github.com/vippium) ([piko#2432](https://github.com/crimera/piko/pull/2432)) + [HushGram](https://github.com/SysAdminDoc/HushGram) |
| `Sanitize share links` | Removes tracking parameters from shared URLs | On | Piko |
| `Save chat photos and videos` | Adds native Save to long-press menu on plain gallery photos and videos in DMs (toggle off by default in Downloads) | On | [jizzy002](https://github.com/jizzy002) ([HushGram#1040](https://github.com/SysAdminDoc/HushGram/pull/1040)) |
| `Save Instants` | Archives viewed Instants locally (skips `instantssample-` placeholder records) | On | Piko |
| `Save deleted messages` | Stores incoming DMs locally with deleted-message inbox and inline chat retention | On | Piko + [kuntal-devrat](https://github.com/kuntal-devrat) ([piko#2539](https://github.com/crimera/piko/pull/2539)) |
| `Save media comment` | Adds a download button to media comments | On | Piko |
| `Send keyboard GIFs` | Sends GIFs from system keyboards directly in DMs | On | Piko |
| `Swipe through a chat's photos and posts` | Lets you swipe between a chat's photos and shared posts without backing out to the thread | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Meloneko |
| `Swipe through a chat's reels` | Lets you swipe continuously through reels shared inside a DM thread (toggle off by default in Direct Messages) | On | [HushGram](https://github.com/SysAdminDoc/HushGram) + Meloneko |
| `Theme` | Material You dynamic seed color picker (light/dark seeds + white light-mode background) and AMOLED theming | On | Piko + Meloneko |
| `Thicker story progress bar` | Makes the Story viewer progress bar thicker (toggle off by default in Story) | On | [@vippium](https://github.com/vippium) ([Melo#46](https://github.com/kuntal-devrat/Melo/pull/46)) |
| `Unlock developer options` | Unlocks Instagram Developer Options via long-press on the home icon | On | Piko |
| `Upload at full quality` | Raises video and photo upload quality caps for Stories, Instants, and optionally posts, reels, and DMs, plus gallery transcode presets for Instants (toggles off by default in Story and Instants) | On | [HushGram](https://github.com/SysAdminDoc/HushGram) |
| `Upload instants from gallery` | Picks photos or videos from gallery in the Instants camera with pinch/pan framing, H.264 transcoding, Cancel/Confirm controls, and optional long videos (toggles off by default in Instants) | On | [@vippium](https://github.com/vippium) ([Melo#9](https://github.com/kuntal-devrat/Melo/pull/9)) + Meloneko |
| `View DMs anonymously` | Prevents sending read receipts in DMs | On | Piko |
| `View live anonymously` | Prevents joining viewer lists in Livestreams | On | Piko |
| `View stories anonymously` | Prevents appearing in story viewer lists | On | Piko |
| `View story mentions` | Displays visible and hidden story mentions | On | Piko |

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

## Translations

Updated Brazilian Portuguese (`pt-BR`) strings courtesy of [@ViictorNunes](https://github.com/ViictorNunes) ([Melo#55](https://github.com/kuntal-devrat/Melo/pull/55)).

## Attribution & License

Meloneko is licensed under the **GNU General Public License v3.0** ([LICENSE](LICENSE)).  
Upstream credits and notices live in [CREDITS.md](CREDITS.md) and [NOTICE](NOTICE).
