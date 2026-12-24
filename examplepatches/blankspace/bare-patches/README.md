# Bare Patches

Morphe patches for the [Bare](https://github.com/BareBrowser/bare-browser) browser (`org.barebrowser`).

## How to use these patches

Tap the button on your phone with [Morphe Manager](https://github.com/MorpheApp/morphe-manager) installed,
or add `https://github.com/blankspace/bare-patches` as a patch source in Morphe Manager by hand.

<a href="https://morphe.software/add-source?github=blankspace/bare-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Then pick the Bare APK (`Bare-<version>-arm64-v8a.apk` from the
[Bare releases](https://github.com/BareBrowser/bare-browser/releases)) in Morphe Manager and patch it.

## Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/blankspace/bare-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Bare**](PATCHES.md#bare-orgbarebrowser) | 1 | `2.2.0` | [`org.barebrowser`](https://play.google.com/store/apps/details?id=org.barebrowser) |
<!-- PATCHES_END -->

## Notes

- The patched APK is signed with a different key than Bare's. It cannot be installed over the
  official Bare: back up your data, uninstall Bare, then install the patched APK. Later patched
  updates install over it as long as they are signed with the same key (Morphe Manager keeps
  its key, so back it up in its settings).
- Bare's code is obfuscated. The fingerprint finds `ToolbarSwipeHandler.isSwipeEnabled` through
  the `Bare.Toolbar.AddressBarSwipeTabs` pref it reads, then patches the
  `canSwipeToShowTabSwitcher(int, boolean)` it calls. Each new Bare release is checked and added to
  `Constants.kt` once the patch works on it.

## Building locally

```powershell
.\gradlew.bat buildAndroid
java -jar morphe-desktop-<version>-all.jar patch `
  -p patches\build\libs\patches-<version>.mpp --validate `
  --keystore morphe.keystore `
  -o out\Bare-2.2.0-arm64-v8a-patched.apk `
  Bare-2.2.0-arm64-v8a.apk
```

The CLI is the `morphe-desktop-*-all.jar` from the [morphe-cli releases](https://github.com/MorpheApp/morphe-cli/releases).
`morphe.keystore` is ignored by git.

## License

Licensed under the [GNU General Public License v3.0](LICENSE).
