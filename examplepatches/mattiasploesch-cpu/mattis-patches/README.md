# 👋🧩 Matti's Patches

Morphe patches by Matti. The first patch targets the app **Netflixed**
(`at.libmatti.netflixed`) from
[mattiasploesch-cpu/netflixed](https://github.com/mattiasploesch-cpu/netflixed).

Based on [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template).
Not affiliated with the Morphe project.

## ❓ About

This repo contains Morphe patches for apps I build or have permission to patch.
The example patch replaces the label shown by Netflixed with
`Netflixed (Matti's Patches)` using a Java extension.

### How to use these patches

Add the patch bundle from the latest release as a source URL in Morphe Manager:

- Stable releases: https://github.com/mattiasploesch-cpu/mattis-patches/releases/latest/download/patches-bundle.json
- Pre-releases (`dev`): https://github.com/mattiasploesch-cpu/mattis-patches/releases/download/<tag>/patches-bundle.json (e.g. tag `v1.0.5-dev.1`)

`patches-bundle.json` and `patches-list.json` are attached to every release.
The workflow also commits both files to `main`/`dev`, so the repo URL works in
Morphe Manager too.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/mattiasploesch-cpu/mattis-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Netflixed**](PATCHES.md#netflixed-atlibmattinetflixed) | 1 | `1.0.0` | [`at.libmatti.netflixed`](https://play.google.com/store/apps/details?id=at.libmatti.netflixed) |
<!-- PATCHES_END -->

## 🧩 Example patch

| Part | Path |
| --- | --- |
| Patch | `patches/src/main/kotlin/at/libmatti/morphe/patches/netflixed/ExamplePatch.kt` |
| Fingerprint | `patches/src/main/kotlin/at/libmatti/morphe/patches/netflixed/Fingerprints.kt` |
| App compatibility | `patches/src/main/kotlin/at/libmatti/morphe/patches/shared/Constants.kt` |
| Java extension | `extensions/extension/src/main/java/at/libmatti/netflixed/morphe/NetflixedExtension.java` |

The patch targets the Java method `VersionUtil.getLabel()` in
`at.libmatti.netflixed` (version `1.0.0`). It inserts:

```smali
invoke-static {}, Lat/libmatti/netflixed/morphe/NetflixedExtension;->label()Ljava/lang/String;
move-result-object v0
return-object v0
```

## 🛠️ Building locally

```bash
./gradlew buildAndroid
```

The patch bundle is written to `patches/build/libs/patches-*.mpp`.
Load it in [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop)
and apply it to the Netflixed APK.

To regenerate `patches-list.json`:

```bash
./gradlew generatePatchesList
```

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation)
and the [patcher docs](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md)
for more examples.

## 🧑‍💻 Dev and releases

- Make changes on the `dev` branch and use semantic commit messages
  (`feat:`, `fix:`, `chore:`).
- `release.yml` creates prereleases from `dev` and stable releases from `main`.
- Releases publish `patches-bundle.json`, `patches-list.json` and the `.mpp`
  as release assets. The workflow also commits `patches-bundle.json` and
  `patches-list.json` back to the branch (`main`/`dev`) so the repo URL in
  Morphe Manager stays current.
- Do not edit generated files (`patches-list.json`, `patches-bundle.json`,
  `PATCHES.md`, `CHANGELOG.md`) by hand.

## 📜 Legal

Only patch apps you own or have permission to patch. Do not use these patches
or this repo for cracks, mods of paid apps, or apps whose rights belong to
someone else. See [mattiasploesch-cpu/docs](https://github.com/mattiasploesch-cpu/docs).

## 📜 License

Matti's Patches are licensed under the [GNU General Public License v3.0](LICENSE).
