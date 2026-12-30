# dimen

Patches for games, for use with [Morphe](https://morphe.software).

## 🎮 Supported games

### シノネク (`jp.hpgames.Nexus`)

シノネク runs at a fixed 30 FPS. The **Unlock frame rate** patch raises that limit to **60 or 120 FPS**.
You choose the frame rate when you select the patch in Morphe Manager.

- **Supported version:** Any version on Unity 6000.3.23f1, arm64-v8a (tested on 1.1.0–1.2.0).
- **120 FPS needs a 120 Hz display.** On a 60 Hz screen, choose 60 FPS.
- Higher frame rates use more battery and can make the device run warmer.
- Some animations may have been made with 30 FPS in mind. If something plays at the wrong speed,
  please [open an issue](https://github.com/koonplo/dimen/issues) and say which screen it was.

<details>
<summary>How it works</summary>

The game sets its frame rate in one place, `Neon.GraphicOption.CalculateCurrentFrameRate`, which
passes 30 to `Application.targetFrameRate`. The patch replaces that one instruction in
`lib/arm64-v8a/libil2cpp.so` with the frame rate you chose. Before it writes anything, it checks the
surrounding instructions, so if a game or Unity engine update changes that code it stops with an
error instead of changing the wrong bytes.

</details>

### デレステ (`jp.co.bandainamcoent.BNEI0242`)

デレステ caps menus, Photo Studio, and some MVs at 30 FPS (60 FPS in Live), downscales rendering
resolution on high-DPI displays, and adds 16:9 / 3:4 letterboxing on ultrawide and tall screens.

- **Unlock frame rate:** Raises `Application.targetFrameRate` globally to **60, 90, 120 (default),
  or 144 FPS** and updates Photo Studio's `CySpring` attenuation target FPS to match.
- **High resolution:** Unlocks native **1x device resolution** across 3D Live, MV, classic Photo
  Studio (configurable **1x [default], 1.5x, or 2x** scale), and Starlight Spot (Photo Studio Re,
  Live VR, and 3D Spot scenes), forces GPU quality Level 4 and 3D Rich support, enables the High
  Resolution UI option, and optionally removes letterboxing and the 1280px menu cap.
- **Clone app** *(off by default)*: Rewrites the package name (default
  `jp.co.bandainamcoent.BNEI0346`), custom permissions, and content provider authorities so
  the patched game can be installed alongside the original app or another clone.
- **Change app name** *(off by default)*: Changes the launcher, system settings, and notification
  channel name (default `デレステHQ`).
- **Change app icon** *(off by default)*: Replaces the adaptive foreground/background and legacy
  launcher icons across all `mipmap-*` densities using the bundled icon (**Default (Shibuya Rin)**)
  or an optional custom icon folder containing `mipmap-*/` PNGs.
- **Supported version:** arm64-v8a on Unity 2022.3 (tested on 11.7.0, Unity 2022.3.62f2).

<details>
<summary>How it works</summary>

- **Unlock frame rate** and **High resolution** modify `lib/arm64-v8a/libil2cpp.so` using AArch64
  instruction signature matching and ELF `.rodata` verification (with fast known-offset checks for
  11.7.0 and a single-pass streaming fallback scan for future updates). If a game or engine update
  changes a function's layout, the patch stops with an error instead of writing to the wrong offset.
- **Clone app** updates `AndroidManifest.xml` (root package, relative component names, custom
  permissions, and provider authorities including `jp.co.cygames.stage.fileprovider`).
- **Change app name** updates `app_name` in `res/values/strings.xml`, removes localized overrides,
  and updates `OMOTENASHI_PUSH_NOTIFICATION_CHANNEL_NAME` in `AndroidManifest.xml`.
- **Change app icon** replaces `app_icon.png`, `app_icon_round.png`, `ic_launcher_background.png`,
  and `ic_launcher_foreground.png` in every `res/mipmap-*` density folder from bundled assets under
  `patches/src/main/resources/deresute/change-app-icon/` (or from a user-selected custom folder).

</details>

## 📲 How to use these patches

Click the button below, or add this repo URL to Morphe Manager as a patch source by hand:
https://github.com/koonplo/dimen

<a href="https://morphe.software/add-source?github=koonplo/dimen">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Then pick the game in Morphe Manager and patch it. To change a patch's options, such as the frame rate:

- In **Expert mode**, tap the settings icon on the patch.
- In **Simple mode**, the options are under **Settings → Patch options**.

You can also download the `.mpp` file from [Releases](https://github.com/koonplo/dimen/releases) and
add it to Morphe Manager as a local source, or apply it with
[Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).

> [!IMPORTANT]
> A patched game is signed with your own key, not the developer's, so the original game has to be
> uninstalled before you install it. **Link your account or save a transfer code first**, or your
> game data is lost. Keep the same signing key for later updates, see
> [Backing up your keystore](https://github.com/MorpheApp/morphe-manager/blob/master/docs/backup-and-keystore.md).

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.3.0](https://github.com/koonplo/dimen/releases/tag/v1.3.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**シノネク**](PATCHES.md#シノネク-jphpgamesnexus) | 3 | — | [`jp.hpgames.Nexus`](https://play.google.com/store/apps/details?id=jp.hpgames.Nexus) |
| 2 | [**デレステ**](PATCHES.md#デレステ-jpcobandainamcoentbnei0242) | 5 | — | [`jp.co.bandainamcoent.BNEI0242`](https://play.google.com/store/apps/details?id=jp.co.bandainamcoent.BNEI0242) |
<!-- PATCHES_END -->

## 🛠️ Building locally

- Run `./gradlew buildAndroid`.
- The patch bundle is written to `patches/build/libs/patches-*.mpp`.
- Apply it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch
  bundle.

Each game's patches live in their own package under
[`app.dimen.patches`](patches/src/main/kotlin/app/dimen/patches), for example `app.dimen.patches.shinoneku`
or `app.dimen.patches.deresute`. Bundled patch assets (such as launcher icons) live under
[`patches/src/main/resources`](patches/src/main/resources) following Morphe's resource layout (for
example `patches/src/main/resources/deresute/change-app-icon/`).

Commit messages follow [semantic commits](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index):
`feat:` and `fix:` commits publish a new release through [release.yml](.github/workflows/release.yml),
and `chore:` commits do not. Do not create releases or edit `patches-list.json`, `patches-bundle.json`,
`PATCHES.md` or `CHANGELOG.md` by hand.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more
information. dimen is built from the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template) and is not part of the
Morphe project.

## 📜 License

dimen is licensed under the [GNU General Public License v3.0](LICENSE), with the additional terms in
[NOTICE](NOTICE).
