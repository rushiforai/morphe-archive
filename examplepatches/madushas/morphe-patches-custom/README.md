# 🧩 Madusha's Morphe Patches

A multi-app Morphe patch bundle for Android — telemetry and ad removal, security-check bypasses, settings screens and power-user features across a growing set of apps.

## ❓ About

Madusha's Morphe Patches are built on the prior work of [ReVanced](https://github.com/ReVanced) and the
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
> **[v1.5.0](https://github.com/madushas/morphe-patches-custom/releases/tag/v1.5.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**222 patches** across **27 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Apneo**](PATCHES.md#apneo-comvmiapneoandroid) | 4 | `1.5.13827` | [`com.vmi.apneo.android`](https://play.google.com/store/apps/details?id=com.vmi.apneo.android) |
| 2 | [**Bing / Copilot**](PATCHES.md#bing--copilot-commicrosoftbing) | 5 | `34.7.441217022`, `34.7.441218006` | [`com.microsoft.bing`](https://play.google.com/store/apps/details?id=com.microsoft.bing) |
| 3 | [**DeepSeek**](PATCHES.md#deepseek-comdeepseekchat) | 9 | `2.10.0`, `2.10.4`, `2.11.1` | [`com.deepseek.chat`](https://play.google.com/store/apps/details?id=com.deepseek.chat) |
| 4 | [**Glassdoor**](PATCHES.md#glassdoor-comglassdoorapp) | 6 | `13.18.1`, `13.16.0`, `13.15.1` | [`com.glassdoor.app`](https://play.google.com/store/apps/details?id=com.glassdoor.app) |
| 5 | [**Grok**](PATCHES.md#grok-aixgrok) | 9 | `1.2.66-release.00`, `1.2.60-release.01`, `1.2.67-release.01` | [`ai.x.grok`](https://play.google.com/store/apps/details?id=ai.x.grok) |
| 6 | [**Grok Build**](PATCHES.md#grok-build-aixgrokbuild) | 2 | `0.6.0` | [`ai.x.grok.build`](https://play.google.com/store/apps/details?id=ai.x.grok.build) |
| 7 | [**Hutch**](PATCHES.md#hutch-comomobioetisalatone) | 6 | `5.0.0`, `4.4.1`, `5.1.0` | [`com.omobio.etisalatone`](https://play.google.com/store/apps/details?id=com.omobio.etisalatone) |
| 8 | [**Jooble**](PATCHES.md#jooble-joobleorg) | 4 | `1.51.0`, `1.49.0`, `1.47.0` | [`jooble.org`](https://play.google.com/store/apps/details?id=jooble.org) |
| 9 | [**Kimi**](PATCHES.md#kimi-commoonshotkimichat) | 10 | `3.2.3`, `3.2.5`, `3.2.6` | [`com.moonshot.kimichat`](https://play.google.com/store/apps/details?id=com.moonshot.kimichat) |
| 10 | [**Liner**](PATCHES.md#liner-comgetlinerliner) | 7 | `26.45.0` | [`com.getliner.liner`](https://play.google.com/store/apps/details?id=com.getliner.liner) |
| 11 | [**Material Capsule**](PATCHES.md#material-capsule-compryshedkomtisland) | 5 | `17.3`, `20.5`, `20.9` | [`com.pryshedko.mtisland`](https://play.google.com/store/apps/details?id=com.pryshedko.mtisland) |
| 12 | [**Microsoft Copilot**](PATCHES.md#microsoft-copilot-commicrosoftofficeofficehubrow) | 11 | `16.0.20813.20018` | [`com.microsoft.office.officehubrow`](https://play.google.com/store/apps/details?id=com.microsoft.office.officehubrow) |
| 13 | [**MiniMax**](PATCHES.md#minimax-comminimaxai) | 8 | `4.25.0`, `4.26.1` | [`com.minimax.ai`](https://play.google.com/store/apps/details?id=com.minimax.ai) |
| 14 | [**MyDialog**](PATCHES.md#mydialog-netomobiodialogsc) | 17 | `18.7.3`, `18.7.2`, `18.7.0`, `18.6.5` | [`net.omobio.dialogsc`](https://play.google.com/store/apps/details?id=net.omobio.dialogsc) |
| 15 | [**Nike Run Club**](PATCHES.md#nike-run-club-comnikeplusgps) | 7 | `4.80.0`, `4.80.1` | [`com.nike.plusgps`](https://play.google.com/store/apps/details?id=com.nike.plusgps) |
| 16 | [**Ninja VPN**](PATCHES.md#ninja-vpn-appninjavpnandroid) | 8 | `1.4.8` | [`app.ninjavpn.android`](https://play.google.com/store/apps/details?id=app.ninjavpn.android) |
| 17 | [**Pdb**](PATCHES.md#pdb-pdbapp) | 14 | `2.145.0` | [`pdb.app`](https://play.google.com/store/apps/details?id=pdb.app) |
| 18 | [**Pixel Studio**](PATCHES.md#pixel-studio-comgoogleandroidappspixelcreativeassistant) | 6 | `2.3.001.1014772875.01-release` | [`com.google.android.apps.pixel.creativeassistant`](https://play.google.com/store/apps/details?id=com.google.android.apps.pixel.creativeassistant) |
| 19 | [**Pluralsight**](PATCHES.md#pluralsight-compluralsight) | 4 | `2026.11.05` | [`com.pluralsight`](https://play.google.com/store/apps/details?id=com.pluralsight) |
| 20 | [**Runna**](PATCHES.md#runna-comrunbuddyprod) | 23 | `8.63.0`, `9.0.0`, `9.1.0` | [`com.runbuddy.prod`](https://play.google.com/store/apps/details?id=com.runbuddy.prod) |
| 21 | [**Shima+ Dynamic Island**](PATCHES.md#shima-dynamic-island-compiyushisland) | 6 | `0.7.0`, `0.5.1` | [`com.piyush.island`](https://play.google.com/store/apps/details?id=com.piyush.island) |
| 22 | [**Sider**](PATCHES.md#sider-aisiderchatgptandroid) | 8 | `4.2.1`, `4.1.0` | [`ai.sider.ChatGPT.android`](https://play.google.com/store/apps/details?id=ai.sider.ChatGPT.android) |
| 23 | [**Skillshare**](PATCHES.md#skillshare-comskillshareskillshare) | 5 | `5.5.0`, `5.4.81` | [`com.skillshare.Skillshare`](https://play.google.com/store/apps/details?id=com.skillshare.Skillshare) |
| 24 | [**Stamina**](PATCHES.md#stamina-comshuowangstamina) | 4 | `1.24.2` | [`com.shuowang.stamina`](https://play.google.com/store/apps/details?id=com.shuowang.stamina) |
| 25 | [**Strava**](PATCHES.md#strava-comstrava) | 13 | `486.9`, `486.11`, `490.15`, `494.14` | [`com.strava`](https://play.google.com/store/apps/details?id=com.strava) |
| 26 | [**VPN by Google**](PATCHES.md#vpn-by-google-comgoogleandroidappsprivacywildlife) | 6 | `2026.12.12.1042813214.0-release` | [`com.google.android.apps.privacy.wildlife`](https://play.google.com/store/apps/details?id=com.google.android.apps.privacy.wildlife) |
| 27 | [**We Love Deals**](PATCHES.md#we-love-deals-comthinawelovedeals) | 4 | `1.2.0` | [`com.thina.welovedeals`](https://play.google.com/store/apps/details?id=com.thina.welovedeals) |
| 28 | [**Universal**](PATCHES.md#universal) | 11 | — | — |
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
