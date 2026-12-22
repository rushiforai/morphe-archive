# 👋🧩 ShreeyansB Patches

Patches for [Morphe](https://morphe.software), for apps I use.

## ❓ About

| App | Patch | What it does |
|---|---|---|
| Solid Explorer | Fix archive extract button | Extracting with the button inside an opened archive failed for every folder ("HRESULT: 0x1" for zip, "Requested file was not found" for 7z), as the files were written into the read only archive. |
| Solid Explorer | Fast archive copy | Copying files out of an archive extracted each file separately, which takes hours for solid archives such as most 7z files. The selected files are now extracted in a single pass. Setting: Other preferences > Fast copy from archives. |
| Solid Explorer | Bottom toolbar | Adds a setting to move the toolbar, or the toolbar and the path bar, to the bottom of the screen. The floating action button is moved above them. Setting: File lists > Bars at the bottom. |
| Aerium | Restore tab groups | Aerium removed the menu items that create tab groups. This brings back "Open in new tab in group" when long-pressing a link, and "Add tab to new group" or "Add tab to group" when long-pressing a tab in the Grid tab switcher (Settings > Tab switcher > Grid). Dropping a tab on another tab or group in the Grid tab switcher groups them again. |

### How to use these patches

Click the button below, or add this repo url to Morphe Manager: https://github.com/ShreeyansB/morphe-patches

<a href="https://morphe.software/add-source?github=ShreeyansB/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="32">
</a>

You can also download the `.mpp` file of the latest [release](https://github.com/ShreeyansB/morphe-patches/releases), and use it with Morphe Manager or [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.3.0](https://github.com/ShreeyansB/morphe-patches/releases/tag/v1.3.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Aerium**](PATCHES.md#aerium-comaeriumbrowserandroid) | 1 | `160.0.8195.15` | [`com.aeriumbrowser.android`](https://play.google.com/store/apps/details?id=com.aeriumbrowser.android) |
| 2 | [**Solid Explorer**](PATCHES.md#solid-explorer-plsolidexplorer2) | 3 | `3.6.6` | [`pl.solidexplorer2`](https://play.google.com/store/apps/details?id=pl.solidexplorer2) |
<!-- PATCHES_END -->

## 🧑‍💻 Development

- Make changes on the `dev` branch, and merge `dev` to `main` (merge, do not squash) for a stable release.
- Use semantic commit messages: `feat:` and `fix:` create a release, `chore:` does not.
- Releases are created by [release.yml](.github/workflows/release.yml). Do not create releases or edit
  `patches-list.json`, `patches-bundle.json`, `PATCHES.md` or `CHANGELOG.md` by hand.

### 🛠️ Building locally

- Set up a GitHub token with the `read:packages` scope as `GITHUB_ACTOR` and `GITHUB_TOKEN`
  (or `gpr.user` and `gpr.key` in `~/.gradle/gradle.properties`), and the Android SDK as `ANDROID_HOME`.
- Run `./gradlew buildAndroid`.
- The patches file is `patches/build/libs/patches-*.mpp`.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

These patches are licensed under the [GNU General Public License v3.0](LICENSE).
