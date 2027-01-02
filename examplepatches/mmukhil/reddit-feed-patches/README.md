# Reddit feed patches

Patches that improve swiping between posts and add sorting to the Following feed in the Reddit Android app. For use with [Morphe](https://morphe.software).

## ❓ About

- **Fix swiping between Popular posts**: with ads hidden, posts opened from Popular could not be swiped to the next post. It also fixes swiping in any feed getting stuck next to a page where every post is hidden, such as when viewed posts are hidden.
- **Keep swiping between posts**: swiping stopped after the first few posts in every feed, even with more posts loaded.
- **Load more posts while swiping**: swiping ended at the last post the feed had loaded. The feed now loads its next page when swiping gets near that post, the same way as when scrolling.
- **Preload comments of the next post**: comments took about a second to load after each swipe. The next post now loads its comments while the current one is shown.
- **Fix feed stuck on loading**: when hidden posts left nothing to show, such as after a refresh with viewed posts hidden, the feed stayed at "Loading". It now loads more pages until there are enough posts.
- **Following feed sort options**: adds Hot, Top and Rising to the sort menu of the Following feed, which only has Best and New. Top has a time range: past hour, 24 hours, week, month, year or all time.

Tested with Reddit 2026.40.0 and Morphe Patches 2.8.0. Other Reddit versions may not work.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/mmukhil/reddit-feed-patches

<a href="https://morphe.software/add-source?github=mmukhil/reddit-feed-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

These patches are made to be used together with the Reddit patches from Morphe. Using two patch sources for one app needs Expert mode:

1. In Morphe Manager, open **Settings** and turn on **Expert mode** in the **Patching** section.
2. Patch Reddit, and select the patches you want from both sources. Morphe asks you to confirm, because patches from different sources can conflict.

If something does not work, [open an issue](https://github.com/mmukhil/reddit-feed-patches/issues) here. Please do not report it to Morphe.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.1](https://github.com/mmukhil/reddit-feed-patches/releases/tag/v1.1.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**6 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Reddit**](PATCHES.md#reddit-comredditfrontpage) | 6 | `2026.40.0` | [`com.reddit.frontpage`](https://play.google.com/store/apps/details?id=com.reddit.frontpage) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

This project is not affiliated with Reddit or Morphe.

## 📜 License

These patches are licensed under the [GNU General Public License v3.0](LICENSE)
