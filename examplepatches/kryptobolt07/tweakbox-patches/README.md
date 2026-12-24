# 👋🧩 Tweakbox Patches

Tweakbox patches for Android apps, for use with Morphe.

## ❓ About

A collection of patches to customize Android apps, for use with Morphe Manager or Morphe Desktop.


### How to use these patches

Click the button below to add this source in Morphe Manager (supports both `main` stable and `dev` pre-release channels):

<a href="https://morphe.software/add-source?github=kryptobolt07/tweakbox-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

- **Stable (`main`):** Default after adding the source, or manually add `https://github.com/kryptobolt07/tweakbox-patches` in Morphe Manager / Morphe Desktop.
- **Pre-release (`dev`):** Open the **Tweakbox Patches** source card in Morphe Manager and enable **Pre-release patches** (and **Experimental app versions** for experimental targets), or manually add `https://github.com/kryptobolt07/tweakbox-patches/tree/dev`. Reddit patches are selected by default except for the optional dev diagnostics patch.

### What you get (Reddit)

| Area | Patches |
|---|---|
| Chat | Search chat messages, Faster chats, Mark chat messages unread, Hide chat typing indicator |
| Profiles and lists | Saved, History and personal lists, Profile and list filters, Customize profile and Search tabs, Profile comment cards |
| Hidden and deleted content | Recover hidden and deleted content, View posts signed out, Open blocked profiles directly |
| Everyday use | Customize navigation bar, Copy post text, Hide app update prompts |

[PATCHES.md](PATCHES.md) describes each one.

**Where the options are:** in Reddit, open **Settings → Extra features**. Applying a patch makes its options available there. Deleted posts and comments come from Arctic Shift, an outside archive that is contacted only after you turn that option on.

### Using it with other patch sources

You can apply Tweakbox together with Morphe's own Reddit patches or another source such as bin0culars-patches, if it supports the same Reddit version. Problems come from two patches changing the same screen, so choose one of them for each of these:

- **Bottom navigation bar:** Customize navigation bar, or the other source's patch that hides, restyles or reorders the bar.
- **Community and mature content dialogs:** View posts signed out works with Morphe's Remove subreddit dialog from v1.3.0. Leave out similar patches from other sources if a dialog misbehaves.
- **Search and profile tabs:** Customize profile and Search tabs, or another patch for the same tabs.

If two sources change the same code, the patching log has one warning, "Tweakbox and another patch source both change", with a line for each shared place. That often works, so treat the list as the first place to look if something misbehaves. If a Tweakbox patch cannot be applied, its error names the other sources in the run. Try again without the overlapping patch, and include that part of the log if you [report a bug](https://github.com/kryptobolt07/tweakbox-patches/issues).

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.8.1](https://github.com/kryptobolt07/tweakbox-patches/releases/tag/v1.8.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**14 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Reddit**](PATCHES.md#reddit-comredditfrontpage) | 14 | `2026.50.0`, `2026.49.0` | [`com.reddit.frontpage`](https://play.google.com/store/apps/details?id=com.reddit.frontpage) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

### 🧑‍💻 Contributing

Contributors and coding agents start with [AGENTS.md](AGENTS.md). Setup is in [docs/guides/development.md](docs/guides/development.md), the build-and-verify workflow (`npm run check`, `./gradlew buildAndroid`, `scripts/patch-apk.sh`) is in [docs/guides/verify-loop.md](docs/guides/verify-loop.md), and patch rules are in [docs/guides/patch-conventions.md](docs/guides/patch-conventions.md).

## 📜 License

Tweakbox Patches are licensed under the [GNU General Public License v3.0](LICENSE)
