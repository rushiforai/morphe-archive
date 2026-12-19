# 👋🧩 ffejhog Morphe Patches

Personal [Morphe](https://morphe.software) patches.

## ❓ About

Patches for apps I like.

### How to use these patches

Add this repo url to Morphe Manager: https://github.com/ffejhog/ffejhog_morphe_patches

<a href="https://morphe.software/add-source?github=ffejhog/ffejhog_morphe_patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 📱 Bluesky

### Bypass age verification gate

Bluesky is a React Native app, so its UI is compiled to a Hermes bytecode bundle
(`assets/index.android.bundle`) rather than Dalvik bytecode. In regions that require age
assurance and for users who have not completed it, the app shell renders a full-screen
"share your age range" page instead of the app:

```
if      (session.status === 'deactivated')  -> DeactivatedScreen
else if (state.error === 'account-data')    -> DataUnavailableScreen
else if (state.access === Access.None)      -> NoAccessScreen     <- the age gate
else                                        -> RoutesContainer    <- the app
```

The patch redirects the conditional jump of that third branch to the next instruction (offset
`0x04`), so the gate branch becomes unreachable and the shell always renders the app. No
instruction length changes, so all other offsets stay valid, and the bundle's trailing SHA-1
footer is recomputed so the Hermes runtime still accepts the file.

Bluesky also ships its own Expo Updates OTA updater in the JS bundle (`useOTAUpdates`): after
the home screen loads it checks `updates.bsky.app` and downloads the unpatched bundle, which
replaces the patched one on a later launch. To keep the patch reliable across restarts, the
patch also sets the manifest metadata `expo.modules.updates.ENABLED` to `false`, so the embedded
patched bundle is always loaded.

Age assurance state itself is untouched, so region-based content restrictions for unverified
users still apply. Only the blocking screen is removed.

The patch is a `ResourcePatch` that matches a wildcarded 12-byte window of the shell, anchored
on the two preceding instructions so the pattern is unique in the ~33 MB bundle. If a future
app version compiles the shell differently the patch fails with a clear error instead of
producing a broken APK; other versions are therefore marked experimental.

Bluesky is distributed as a split APK bundle (`.apkm`); Morphe merges the splits before patching
the base APK's bundle. Plain or merged APKs are accepted as well.

> **Note:** Do not patch Bluesky from Morphe Manager's "saved / cached APK" source. That path
> drops the app's config splits, so the patched build is base-only and the age gate comes back.
> Always patch from the installed app or a fresh APK / APKM download. This is a Manager
> limitation, not a patch bug.

### Bypass adult content restrictions (optional, off by default)

Bluesky's moderation decides `addLabel()` checks `adultContentEnabled` from the age-restricted
moderation preferences and forces labels flagged `adult` (`porn`, `sexual`, etc.) to `hide` with
`noOverride`, so adult-labeled posts and profiles are hidden or cannot be opened from their
warning. This optional patch makes `addLabel()` take its existing `ignore` path for those
adult-flagged labels only; other moderation labels are unchanged. Enable it alongside the age
gate bypass if you want this behavior.

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.1.0](https://github.com/ffejhog/ffejhog_morphe_patches/releases/tag/v1.1.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;2 patches total
<details open>
<summary>📦 Bluesky&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `xyz.blueskyweb.app`

**🎯 Supported versions:**

| 1.139.1 | 1.137.0 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass adult content restrictions](#bypass-adult-content-restrictions) | Shows content and profiles labelled Adult Content without hiding or warnings. Other moderation labels are unchanged. |  |
| [Bypass age verification gate](#bypass-age-verification-gate) | Removes the full-screen age verification wall that blocks the app in regions requiring age assurance. Content restrictions for unverified users are unchanged. |  |

</details>

<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

ffejhog Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE)
