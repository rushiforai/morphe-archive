# DutchPharaoh Gearslip patches

> [!IMPORTANT]
> **This repository has moved.** These patches are now part of **[DutchPharaoh Patches](https://github.com/DutchPharaoh/DutchPharaoh-Patches)**, together with the Waze and Sofascore patches.
> This repository is no longer updated. In Morphe Manager, remove this source and add `https://github.com/DutchPharaoh/DutchPharaoh-Patches` instead:
>
> <a href="https://morphe.software/add-source?github=DutchPharaoh/DutchPharaoh-Patches&name=DutchPharaoh%20Patches"><img src="https://raw.githubusercontent.com/DutchPharaoh/DutchPharaoh-Patches/main/.github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48"></a>

Morphe patches for [Gearslip](https://github.com/twinksoftware/Gearslip) `0.4.0-alpha`,
based on JohninNL's Gearslip patches from `nl-morphe-patches`.

### How to use these patches

Click the button below, or add this repository to Morphe Manager: https://github.com/DutchPharaoh/DutchPharaohGearslip

<a href="https://morphe.software/add-source?github=DutchPharaoh/DutchPharaohGearslip&name=DutchPharaoh%20Gearslip%20Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Patch the official Gearslip `0.4.0-alpha` APK (package `app.seb3thehacker.gearslip`).
A patched APK has a different signature, so it cannot update an official installation.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.13.3](https://github.com/DutchPharaoh/DutchPharaohGearslip/releases/tag/v1.13.3)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**13 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Gearslip**](PATCHES.md#gearslip-appseb3thehackergearslip) | 13 | `0.4.0-alpha` | [`app.seb3thehacker.gearslip`](https://play.google.com/store/apps/details?id=app.seb3thehacker.gearslip) |
<!-- PATCHES_END -->

## Own additions

| Patch | What it does |
| --- | --- |
| **High resolution video** | On cars whose touchscreen reports a smaller size than their best video format, such as the 2025 Hyundai Kona (touch 800x480, video up to 1920x1080), Gearslip picks the 800x480 format and the car upscales it. This patch picks the largest offered format up to 1920x1080; the car sends touches in that format's coordinates, so Gearslip's own touch handling stays as it is. A resolution set in `vehicles.json` still wins. Set **Screen size** to **From the car**. |
| **Nav bar pin limit** | Lets you pin 5 apps to the car's nav bar instead of 3 (option: 4, 5 or 6). |
| **24-hour arrival time** | Shows the arrival time of navigation apps as 21:03 instead of 9:03 p.m. |
| **Waze map buttons** | Keeps Waze's trip bar on the right edge of the map clear. For Waze only, the report button moves to the front of the top row (left of search), the zoom button moves to the bottom right, and the pan button is removed. Dragging the map still works. |
| **Waze hide sound button** | Removes Waze's sound button from the top row. Its place stays free, so the other buttons don't move and the De-Waze alerts bar can start in the top-right corner. |
| **Notifications button** | Adds a bell to the car's nav bar, left of the clock, that opens a screen with only the phone's notifications. It lights up when a notification comes in, until the notifications have been on screen (here or on the dashboard). The dashboard (weather, agenda, notifications) stays as it is. |
| **Audio with a locked phone** | With audio through Gearslip, the car stays silent when the phone is still locked as it connects: Android's audio consent never reaches Gearslip behind the lock screen. Gearslip now shows over the lock screen only for that moment, then steps aside to the lock screen again. |
| **Lanes image** | Shows the lanes image a navigation app sends (as Android Auto does) instead of Gearslip's own drawing of the lane list. Waze puts one placeholder lane, a right arrow, in that list at every turn; the real lanes are only in the image. |
| **No route auto-start** | Removes the 5-second countdown on the Go button of a route preview (alternative routes in Waze), so the route only starts when you tap Go, as in Android Auto. |
| **Wireless video quality** (off by default) | Over a wireless connection Gearslip sends 30 fps at about a third of the cable's bitrate (at most 8 Mbit/s). This sends 60 fps when the car offers it, at 60% of the cable's bitrate (at most 15 Mbit/s). Use it with Adaptive video quality on. |
| **Directions on the car's dashboard** | Shows the directions on the car's instrument cluster, as Android Auto does: claims the car's navigation focus while an app navigates, and sends the turns and distances in the newer messages (0x8006 / 0x8007) that cars on protocol 1.6+ read, such as Hyundai and Kia. |
| **Waze pinch to zoom** | Pinch to zoom works in Waze, as in Android Auto. Gearslip sends both a scroll and a zoom for every pinch step, and every scroll ends Waze's pinch. For Waze only, Gearslip now sends just the zoom while you pinch. Other apps are unchanged. |

## Status of JohninNL's Gearslip-related patches

| Patch (JohninNL) | Status in this repository |
| --- | --- |
| Gearslip: **Keep music player entries** | Ported to `0.4.0-alpha`. Still needed: Gearslip 0.4 shows only the car Settings screen for apps such as YT Music Morphe and drops their music player. |
| Gearslip: **Hide apps from drawer** | Not ported. Built into Gearslip `0.4.0-alpha` (Apps card on the phone). |
| Gearslip: **Control car display density** | Not ported. Built into Gearslip `0.4.0-alpha` (Car display density under Screen). |
| YouTube Music: **Gearslip music browser support** | Not needed. The official Morphe YouTube Music Android Auto patches (third-party apps) already allow any media browser client, Gearslip included (checked on YT Music 9.30.53 with Morphe Patches 2.5.0-dev.7). |
| WuPlay Mobile: **Add Gearslip car interface** | Not included. |

## 🛠️ Building

Building needs a GitHub token with `read:packages` for the Morphe registry; see the
[Morphe patcher setup](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md).
The `Release` workflow builds and publishes a release on every push to `main` or `dev`
using conventional commits (`feat:`, `fix:`).

```bash
./gradlew :patches:buildAndroid
```

## 📜 License

GPLv3, see [LICENSE](LICENSE). See [NOTICE](NOTICE) for the Morphe naming notice.
