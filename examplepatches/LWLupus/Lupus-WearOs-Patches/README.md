# ⌚ Lupus WearOS Patches

Patches for Wear OS apps, built with the [Morphe](https://morphe.software) patcher.

## 📥 How to use these patches

Add this repo as a patch source in Morphe Manager:

`https://github.com/LWLupus/Lupus-WearOs-Patches`

Or use the button below:

<a href="https://morphe.software/add-source?github=LWLupus/Lupus-WearOs-Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> **Tip:** If you can't find the APKs, pull them from your watch. I'd recommend Geminiman WearOS Manager. Then just zip up the split apks and finally rename the `.zip` as `.xapk` and you are ready to go.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/LWLupus/Lupus-WearOs-Patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Version | Package | Patches |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.MustBeFun.FingerGunMotionGame" width="24" height="24" align="absmiddle" alt=""> [**FingerGun-MotionGame (Wear OS)**](PATCHES.md#fingergun-motiongame-wear-os-commustbefunfingergunmotiongame) | `0.5.1` | [`com.MustBeFun.FingerGunMotionGame`](https://play.google.com/store/apps/details?id=com.MustBeFun.FingerGunMotionGame) | **Unlock VIP (Pro)** |
| 2 | <img src="https://publicmetadata.co.uk/net.kusik.wristchess" width="24" height="24" align="absmiddle" alt=""> [**Wrist Chess (Wear OS)**](PATCHES.md#wrist-chess-wear-os-netkusikwristchess) | `1.12.0` | [`net.kusik.wristchess`](https://play.google.com/store/apps/details?id=net.kusik.wristchess) | **Unlock Pro** |
<!-- PATCHES_END -->

## 🛠️ Building locally

Requirements: JDK 21 and the Android SDK (the Morphe patches Gradle plugin resolves the rest).

```bash
./gradlew buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp` and can be loaded in Morphe Desktop or
Morphe Manager like any other patch bundle.

Useful tasks:

- `./gradlew generatePatchesList` — regenerate `patches-list.json` from the built bundle.
- `./gradlew generateSigningKey` — create a release signing key pair (see the Morphe documentation).

Releases are created by `.github/workflows/release.yml` from semantic commits (`feat:`, `fix:`,
`chore:`) on `dev` (pre-release) and `main` (stable). Do not edit generated files
(`patches-list.json`, `patches-bundle.json`, `PATCHES.md`, `CHANGELOG.md`) by hand.

## 📜 License

Lupus WearOS Patches are licensed under the [GNU General Public License v3.0](LICENSE).

This project is not affiliated with or endorsed by Morphe, Google, Kusik, or MustBeFun.
All app names and trademarks belong to their respective owners. Patches are provided for personal
use on apps you own; you are responsible for how you use them.
