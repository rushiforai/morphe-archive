<div align="center">

<p>
<picture>
  <source media="(prefers-color-scheme: dark) and (max-width: 600px)" srcset=".github/assets/banner-compact-dark.svg">
  <source media="(max-width: 600px)" srcset=".github/assets/banner-compact-light.svg">
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-dark.svg">
  <img src=".github/assets/banner-light.svg" alt="Crazy Erudite Patches" width="100%">
</picture>
</p>

<a href="https://morphe.software/add-source?github=LuckyToShine/czyeru"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/btn-add-dark.svg"><img src=".github/assets/btn-add-light.svg" alt="Add to Morphe" height="36"></picture></a>&nbsp;
<a href="https://github.com/LuckyToShine/czyeru/releases/latest"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/btn-releases-dark.svg"><img src=".github/assets/btn-releases-light.svg" alt="Download .mpp" height="36"></picture></a>&nbsp;
<a href="https://github.com/LuckyToShine/czyeru/issues/new/choose"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/btn-issue-dark.svg"><img src=".github/assets/btn-issue-light.svg" alt="Report a bug" height="36"></picture></a>

</div>

## <img src=".github/assets/icon-about.svg" width="28" height="28" align="top" alt=""> About

These are the patches I write for apps I use every day. Most of the work goes into TikTok: hiding the clutter, keeping videos playing, and settings that look like TikTok's own. Simple Time Tracker gets Material You colors and expressive shapes. There are smaller sets for Conexión Lince UVM, Sticker.ly, The Battle Cats, Cinevi and Iris Gallery.

The patches work with [Morphe](https://morphe.software). This is my own project, not part of Morphe.

## <img src=".github/assets/icon-use.svg" width="28" height="28" align="top" alt=""> How to use these patches

1. On your phone, open the **Add to Morphe** link above, or this one: https://morphe.software/add-source?github=LuckyToShine/czyeru
2. Pick the app, choose the patches you want, and patch it.
3. On a computer, download the `.mpp` file from [Releases](https://github.com/LuckyToShine/czyeru/releases/latest) and load it in [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.

Releases from `main` are stable. Releases from `dev` are pre-releases, with names like `v1.15.0-dev.1`.

<picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg"><img src=".github/assets/divider-light.svg" alt="" width="100%"></picture>

## <img src=".github/assets/icon-patches.svg" width="28" height="28" align="top" alt=""> Patches list

<!-- The release workflow rewrites everything between PATCHES_SUMMARY_START and PATCHES_SUMMARY_END from patches-list.json. The full list is in PATCHES.md. -->
<!-- PATCHES_SUMMARY_START -->
> **[v1.17.0](https://github.com/LuckyToShine/czyeru/releases/tag/v1.17.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;223 patches total

| App | Patches | Supported versions |
|-----|:-------:|--------------------|
| 📦 Simple Time Tracker | 14 | 1.62, 1.60 |
| 📦 TikTok | 172 | 48.3.2, 48.1.3, 48.0.2 |
| 📦 Conexión Lince UVM | 7 | 1.0.63 |
| 📦 Sticker.ly | 1 | 3.43.0 |
| 📦 Tasks.org | 8 | 15.14.1 |
| 📦 The Battle Cats | 8 | 🧪&nbsp;15.7.0 |
| 📦 Mercado Libre | 1 | 🧪&nbsp;10.391.1 |
| 📦 Threads | 2 | 🧪&nbsp;382.0.0.51.85 |
| 📦 Wattpad | 1 | 🧪&nbsp;11.28.1 |
| 📦 Etar | 2 | 🧪&nbsp;1.0.59 |
| 📦 Cinevi | 3 | 4.0.0 |
| 📦 Loop Habit Tracker | 2 | 🧪&nbsp;2.3.2 |
| 📦 Iris Gallery | 1 | 0.8.0 |
| 🌐 Universal | 1 | Any |

**[See every patch with its description and options](PATCHES.md)**
<!-- PATCHES_SUMMARY_END -->

<picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg"><img src=".github/assets/divider-light.svg" alt="" width="100%"></picture>

## <img src=".github/assets/icon-todo.svg" width="28" height="28" align="top" alt=""> TODO

### Repo

- [ ] Add a `concurrency` group to `release.yml`, so two pushes to `dev` can't run a release at the same time. That is the likely cause of the release run that failed on Dec 7.
- [ ] Point the bug report and feature request forms at this repo. They still link to the template's issues and contributing guide.
- [ ] Decide on the semantic-release 26 update in PR #11.
- [ ] Update the Gradle wrapper by hand once `app.morphe.patches` works with Gradle 9.9. Dependabot skips it until then, because 9.9.3 breaks the settings plugin.
- [x] Write the About section.

### Patches

- [ ] Add TikTok's next version once it's out and the patches pass on it.
- [ ] `BytecodeUtils.kt`: make the helper work with objects and wide primitive values.
- [ ] `FreeRegisterProvider.kt`: handle `packed-switch` and `sparse-switch`.
- [x] Support TikTok 48.1.3 (v1.15.0).
- [x] Extend Material You in Simple Time Tracker to dialogs, notifications, widgets and sheets (v1.15.0).

<!-- Add your own items above. GitHub turns "- [ ]" into a checkbox. -->

## <img src=".github/assets/icon-notes.svg" width="28" height="28" align="top" alt=""> Notes

- Many TikTok patches start off. Turn them on inside TikTok, in **Erudite settings** or **Hushfeed settings**, and restart TikTok when the patch says so.
- In Simple Time Tracker, each part of the Material You theme can be turned off in **Settings > Morphe**.
- When you report a bug, include the app version and the list of patches you applied.
- The TikTok patches build on [icysymmetra/tiktok-patches-for-morphe](https://github.com/icysymmetra/tiktok-patches-for-morphe), which builds on the ReVanced and Morphe patch sources. Hide suggested accounts started from tymmesyde's version.
- The banner (with a taller version for phones), buttons and heading shapes are SVG files in `.github/assets`. To change their colors, edit the schemes in `.github/scripts/readme_art.py` and run `python3 .github/scripts/readme_art.py .github/assets`.

## <img src=".github/assets/icon-build.svg" width="28" height="28" align="top" alt=""> Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## <img src=".github/assets/icon-license.svg" width="28" height="28" align="top" alt=""> License

Crazy Erudite Patches are licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for the Morphe name rules and third-party code.
