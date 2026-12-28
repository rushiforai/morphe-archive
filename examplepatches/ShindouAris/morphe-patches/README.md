# ShindouAris Patches

Patches for driving apps, for use with [Morphe Manager](https://morphe.software).

## About

Patches for two navigation apps:

- **Google Maps**: privacy, de-Googling and UI patches, based on the
  [Ungoogled Maps patches by bearinmindcat](https://github.com/bearinmindcat/morphe-patches)
  (see [Credits](#credits)), with some removed and some added.
- **Waze**: the Waze Mod, which adds speed limit signs, speed warnings, HUD Link, an Android Auto
  overlay and more, with optional microG sign-in. See [Waze Mod](#waze-mod).

Each app is pinned to one version: Google Maps **26.44.06.1006895251** and Waze **5.27.90.900**, both as an
APKM from APKMirror. The classes the patches target are obfuscated and renamed on every build, so other
versions are not expected to work.

### How to use these patches

Add this repo URL to Morphe Manager: https://github.com/ShindouAris/morphe-patches

<a href="https://morphe.software/add-source?github=ShindouAris/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

### Android Auto

The **Android Auto Car App Library** patch makes Android Auto list Google Maps as a navigation app and
show Maps' own car UI. It also adds a speed and alerts overlay to the phone map. The patch is off by default.

In Maps, open **Customization** and select **WYN** under **Alert source** after installing WYN **2.3.0**
with **WYN Share Alerts**. Open **Manage alert access** and grant permission in WYN. The overlay uses
WYN's driving data while its floating window or Android Auto screen is supplying it.

The microG-RE patches for Maps, Waze and WYN target
[microG-RE 8.0.0](https://github.com/MorpheApp/MicroG-RE/releases/tag/8.0.0)
(`app.morphe.android.gms`). Repatch each app to switch it to the new service.
You can keep 7.x installed alongside 8.0.0 for apps that still use `app.revanced.android.gms`.

For WYN's Google services, use **Add microG-RE support for WYN** with official
[MicroG-RE](https://github.com/MorpheApp/MicroG-RE), or **Add original microG support for WYN**
with system [microG](https://github.com/microg/GmsCore/wiki/Prerequisites) on a ROM that supports
signature spoofing for WYN. Select one of these optional patches.

Maps supports **[Waze Mod](https://wazemod.io.vn/en)** through its Data API. xADAS Pro can add a distance
indicator on Android Auto.

For **VIETMAP LIVE 3.4.3**, select **VIETMAP LIVE widget** under **Alert source**, then open
**Manage alert access** and confirm Android's widget prompt. Keep VIETMAP LIVE running so its stock
widget can supply speed, speed limits and upcoming alerts to the Maps overlay.

## Waze Mod

The **Waze Mod** patch adds the Waze Mod features to Waze (`com.waze`) **5.27.90.900**: speed limit
signs and speed warnings, HUD Link, an Android Auto overlay, alert sounds, xADAS, a darker map and a
settings screen of its own, found in the Waze menu as **Mod settings**. It has no Vietnam-only parts, apart
from the recorded Vietnamese voice clips and a support QR code that is shown only to users in Vietnam.

Two optional patches let you sign in with Google without Google Play services:
**Add microG-RE support for Waze** (for [microG-RE](https://github.com/MorpheApp/MicroG-RE)) and
**Add original microG support for Waze** (for the original microG).

<p>
  <img src=".github/assets/waze/navigation.png" alt="Navigation with the speed limit sign and dark map" width="23%">
  <img src=".github/assets/waze/settings.png" alt="Mod settings menu" width="23%">
  <img src=".github/assets/waze/hud.png" alt="HUD settings" width="23%">
  <img src=".github/assets/waze/alerts.png" alt="Alerts and voice settings" width="23%">
</p>

The screenshots were taken with the app in Vietnamese; the Mod settings also come in English, Japanese
and Brazilian Portuguese.

## Patches list

<!-- PATCHES_START -->
> **[v1.20.0](https://github.com/ShindouAris/morphe-patches/releases/tag/v1.20.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**43 patches** across **3 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 34 | `26.44.06.1006895251` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | [**Waze**](PATCHES.md#waze-comwaze) | 4 | `5.27.90.900` | [`com.waze`](https://play.google.com/store/apps/details?id=com.waze) |
| 3 | [**WYN**](PATCHES.md#wyn-comwynautowyn) | 5 | `2.3.0` | [`com.wynauto.wyn`](https://play.google.com/store/apps/details?id=com.wynauto.wyn) |
<!-- PATCHES_END -->

&nbsp;

## Credits

The Maps patches and the extension code under `patches/src/main/kotlin/org/ungoogled/patches/maps/`
and `extensions/extension/` come from **[bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches)**
by **bearinmindcat**, licensed under GPLv3. The original code keeps its original package name
(`org.ungoogled`). Changes made in this repository are listed in the git history.

bearinmindcat's patches in turn follow earlier work, which stays credited where it is used:

- the microG support patches follow the GmsCore support patches of ReVanced / Morphe and
  [fangkampanat/gmaps-patches](https://github.com/fangkampanat/gmaps-patches) (GPLv3).

Built on the [Morphe](https://morphe.software) patcher and [patches template](https://github.com/MorpheApp/morphe-patches-template).
This project is not made by or affiliated with Morphe.

## License

[GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for the Morphe name restriction.
