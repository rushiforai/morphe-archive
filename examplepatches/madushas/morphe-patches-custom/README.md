# 🧩 Patches

Pdb Patches — a Morphe patch bundle for a small set of Android apps.

## ❓ About

Pdb Patches are built on the prior work of [ReVanced](https://github.com/ReVanced) and the
[Morphe](https://github.com/MorpheApp) patch ecosystem, and follow their conventions
(per-app patch list, universal patches, changelog in the release notes). Patches for
specific apps are re-implementations of publicly documented behaviour unless a CREDITs
note says otherwise; the Git history holds every change with its date.

**Every app in this bundle gets ads **and** telemetry/tracking removed** — that is a
project rule, not a per-app choice. Where a limit is inherent to the app (a server-side
entitlement, a Play Integrity gate, a virtualised code section), the patch description
and the app notes say so plainly instead of pretending otherwise.

- **Add this source to Morphe Manager:** <https://morphe.software/add-source?github=madushas/morphe-patches-custom>
- **Releases / changelog:** <https://github.com/madushas/morphe-patches-custom/releases>
- **App notes & verification detail:** [`docs/`](docs/)

&nbsp;
## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.2.0](https://github.com/madushas/morphe-patches-custom/releases/tag/v1.2.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**138 patches** across **14 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Glassdoor**](PATCHES.md#glassdoor-comglassdoorapp) | 6 | `13.16.0`, `13.15.1` | [`com.glassdoor.app`](https://play.google.com/store/apps/details?id=com.glassdoor.app) |
| 2 | [**Hutch**](PATCHES.md#hutch-comomobioetisalatone) | 6 | `5.0.0`, `4.4.1` | [`com.omobio.etisalatone`](https://play.google.com/store/apps/details?id=com.omobio.etisalatone) |
| 3 | [**Jooble**](PATCHES.md#jooble-joobleorg) | 4 | `1.49.0`, `1.47.0` | [`jooble.org`](https://play.google.com/store/apps/details?id=jooble.org) |
| 4 | [**Material Capsule**](PATCHES.md#material-capsule-compryshedkomtisland) | 5 | `17.3`, `20.5` | [`com.pryshedko.mtisland`](https://play.google.com/store/apps/details?id=com.pryshedko.mtisland) |
| 5 | [**MyDialog**](PATCHES.md#mydialog-testomobiodialogsc) | 17 | `18.7.3`, `18.7.2`, `18.7.0`, `18.6.5` | [`test.omobio.dialogsc`](https://play.google.com/store/apps/details?id=test.omobio.dialogsc) |
| 6 | [**MyDialog**](PATCHES.md#mydialog-netomobiodialogsc) | 16 | `18.7.3`, `18.7.2`, `18.7.0`, `18.6.5` | [`net.omobio.dialogsc`](https://play.google.com/store/apps/details?id=net.omobio.dialogsc) |
| 7 | [**Nike Run Club**](PATCHES.md#nike-run-club-comnikeplusgps) | 7 | `4.80.0`, `4.80.1` | [`com.nike.plusgps`](https://play.google.com/store/apps/details?id=com.nike.plusgps) |
| 8 | [**Pdb**](PATCHES.md#pdb-pdbapp) | 14 | `2.135.1`, `2.143.0` | [`pdb.app`](https://play.google.com/store/apps/details?id=pdb.app) |
| 9 | [**Pluralsight**](PATCHES.md#pluralsight-compluralsight) | 4 | `2026.11.05` | [`com.pluralsight`](https://play.google.com/store/apps/details?id=com.pluralsight) |
| 10 | [**Runna**](PATCHES.md#runna-comrunbuddyprod) | 23 | `8.63.0`, `9.0.0`, `9.1.0` | [`com.runbuddy.prod`](https://play.google.com/store/apps/details?id=com.runbuddy.prod) |
| 11 | [**Shima+ Dynamic Island**](PATCHES.md#shima-dynamic-island-compiyushisland) | 5 | `0.5.1` | [`com.piyush.island`](https://play.google.com/store/apps/details?id=com.piyush.island) |
| 12 | [**Skillshare**](PATCHES.md#skillshare-comskillshareskillshare) | 5 | `5.4.81` | [`com.skillshare.Skillshare`](https://play.google.com/store/apps/details?id=com.skillshare.Skillshare) |
| 13 | [**Strava**](PATCHES.md#strava-comstrava) | 12 | `486.9`, `486.11`, `490.15`, `494.14` | [`com.strava`](https://play.google.com/store/apps/details?id=com.strava) |
| 14 | [**We Love Deals**](PATCHES.md#we-love-deals-comthinawelovedeals) | 4 | `1.2.0` | [`com.thina.welovedeals`](https://play.google.com/store/apps/details?id=com.thina.welovedeals) |
| 15 | [**Universal**](PATCHES.md#universal) | 10 | — | — |
<!-- PATCHES_END -->

&nbsp;
## 🏗️ Building

```bash
# build the bundle (patches/build/libs/patches-<version>.mpp)
./gradlew :patches:buildAndroid

# regenerate patches-list.json and the block above (README is regenerated too)
./gradlew :patches:generatePatchesList
```

`tools/pdbrelease --prepare && tools/pdbrelease --publish` performs the full release:
build, regenerate the catalogue and this README, sync `patches-bundle.json`
(whose `description` carries the changelog Morphe Manager shows), commit, push and
create the GitHub release.

&nbsp;
## 🙏 Credits

- [ReVanced](https://github.com/ReVanced) — the patching framework this ecosystem grew from.
- [Morphe](https://github.com/MorpheApp) — the patcher, Manager and the official patch set that sets the conventions followed here.
- The community patch authors whose public work informed individual patches (credited in each patch's source header where applicable).

&nbsp;
## 📜 License

Released under the [GNU General Public License v3.0](LICENSE), with the additional
conditions of GPLv3 Section 7: original notices must be preserved, and derivative works
must not use upstream naming or branding.
