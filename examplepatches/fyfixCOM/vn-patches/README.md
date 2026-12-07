# 🧩 fyfix Patches — VN Video Editor

Community patch bundle for **VN Video Editor** (`com.frontrow.vlog`) built with the Morphe patcher.

## ❓ About

VN is one of the most popular mobile video editors, but its best creative tools sit behind
VN Pro. These patches unlock the client-side Pro experience and strip out third-party
advertising and tracking. Everything happens locally on your device when you patch.

**What you get today:**

- **Unlock VN Premium** — premium filters, effects, transitions, templates, fonts and
  stickers, custom LUT (`.cube`) import, chroma key and mask tools, project folders,
  project and sharing limits, and export presets.
- **Remove ending card** — the "Made with VN" ending card no longer appears in preview
  or export. Drafts that carry the ending as a timeline clip keep an empty segment
  that can be deleted like any other clip.
- **Disable in-app update prompts** — VN no longer shows the automatic
  "new version" prompt on app start or resume.
- **Hide Pro tab & upgrade prompts** — removes the Pro/crown entry point from the
  bottom navigation. Works standalone, without unlocking anything.
- **Hide export nags** — the post-export "rate VN" review dialog and the
  inspiring-tips guidance banner no longer interrupt your flow.
- **Hide projects ads** — in-app ad banners (Projects list, Create and Export
  screens) are hidden at their shared layout entry point.
- **Disable ad & analytics SDKs** — Google Mobile Ads, Meta Audience Network, Pangle,
  Unity Ads, Vungle, AppLovin, ironSource/LevelPlay, Chartboost, InMobi, Tapjoy,
  Yandex AppMetrica and common attribution/analytics SDKs are kept dormant.
- **Reduce tracking (manifest opt-outs)** — first-party analytics opt-outs plus tracking
  broadcast receivers disabled, crash-safe by design.

Server-side features (AI credits, VN Cloud sync, account purchases) cannot be unlocked
because they are verified on VN's servers.

### How to use these patches

Click the button below, or manually add this repo URL to Morphe Manager:
https://github.com/fyfixCOM/vn-patches

<a href="https://morphe.software/add-source?github=fyfixCOM/vn-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

You need the original VN `.apkm` (e.g. from APKMirror) — Morphe Manager walks you through it.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.3.0](https://github.com/fyfixCOM/vn-patches/releases/tag/v1.3.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**VN**](PATCHES.md#vn-comfrontrowvlog) | 8 | `2.12.0`, `2.20.0`, `2.22.1`, `2.26.2` | [`com.frontrow.vlog`](https://play.google.com/store/apps/details?id=com.frontrow.vlog) |
<!-- PATCHES_END -->

## 🗺️ Roadmap

The features below are the most requested ones from the community (patch-request boards
and VN mod request threads). They need bytecode reverse engineering of the current VN
releases before they can ship as patches — tracked in
[issues](https://github.com/fyfixCOM/vn-patches/issues).

| Feature | Status |
|---|---|
| Premium assets & tools (filters, LUT import, chroma key, masks, fonts) | ✅ shipped (Unlock VN Premium) |
| Ad-free editing | ✅ shipped (Disable ad & analytics SDKs) |
| Tracking & telemetry reduction | ✅ shipped (Reduce tracking) |
| Hide Pro tab & upgrade prompts | ✅ shipped (Hide Pro tab & upgrade prompts) |
| Hide export review/rating nags | ✅ shipped (Hide export nags) |
| Remove "Made with VN" ending card generator | ✅ shipped (Remove ending card) |
| Disable in-app update prompts | ✅ shipped (Disable in-app update prompts) |
| Unlocked custom export bitrate/fps presets beyond the entitlement gate | ✅ shipped (Unlock VN Premium) |
| Remove project-list ad banners inside the editor UI | ✅ shipped (Hide projects ads) |

## 📌 Supported VN versions & upgrading

| VN version | Status |
|---|---|
| `2.12.0` | development target (paresh-patches) |
| `2.20.0`, `2.22.1` | community-verified (riky-dev confirmation matrix) |
| `2.26.2` | declared — structural fingerprints, awaiting on-device confirmation |
| anything else | experimental (version-unpinned target) |

New VN releases usually keep working without code changes: the Pro gates are
matched **structurally** — through the stable `PremiumServiceImpl` facade and the
persistent `FORCE_PRO` preferences key — not by obfuscated class names, so R8
renames don't break them. If VN ever ships a breaking rename, the patches
**fail closed**: you get a patch-time error report, never a silently broken APK.

To confirm a brand-new VN build before declaring it supported:

1. Trigger the **Verify APK fingerprints** workflow (*Actions → Verify APK
   fingerprints → Run workflow*) with a link to the VN APK/APKM, or run
   `java -jar morphe-desktop.jar patch -p patches-*.mpp vn.apkm` locally.
2. Check that every patch reports `succeeded` in the job summary.
3. Add the version to `targets` in
   [`patches/src/main/kotlin/app/fyfix/patches/vneditor/shared/Constants.kt`](patches/src/main/kotlin/app/fyfix/patches/vneditor/shared/Constants.kt)
   and open a PR with a `bump:` commit type so users get an
   "Updated App Support" release.

## 🙏 Credits

- VN Premium unlock logic adapted from
  [Paresh-Maheshwari/paresh-patches](https://gitlab.com/Paresh-Maheshwari/paresh-patches)
  ([mirror](https://github.com/Jonas8274/paresh-patches)) (GPLv3),
  which stopped being maintained upstream.
- Obfuscation-resilient premium fingerprints (the `PremiumServiceImpl` facade and
  the `FORCE_PRO` key match) and the "Hide export nags" / "Hide projects ads"
  patches are ported from `riky-dev/morphe-patches` (GPLv3), preserved in the
  [morphe-archive examplepatches](https://github.com/rushiforai/morphe-archive/tree/main/examplepatches/riky-dev/morphe-patches).
- Built on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template)
  and the Morphe Patcher framework.

## ⚠️ Disclaimer

These patches are community-made, unofficial, and not affiliated with or endorsed by
Ubiquiti Labs, LLC (VN) or the Morphe project. Patching modifies the app locally on your
device; you are responsible for how you use the result. Do not use pre-patched APKs from
unknown sources — always patch yourself with Morphe.

## 🛠️ Building locally

Requirements: JDK 21, Node.js LTS.

```bash
./gradlew buildAndroid
# bundle: patches/build/libs/patches-*.mpp
```

Apply the bundle with Morphe Desktop or add this repository as a patch source in
Morphe Manager. Commits use [semantic commit](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index)
messages (`feat:`, `fix:`, `chore:`) — releases are created automatically by `release.yml`.

Licensed under the GNU General Public License v3.0 — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
