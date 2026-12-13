<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-dark.svg">
  <img src=".github/assets/banner-light.svg" alt="rimixyz's patches" width="700">
</picture>

[![Latest Release](https://img.shields.io/github/v/release/rimixyz/morphe-patches?style=for-the-badge&label=Latest&color=F59E0B&logo=github&logoColor=white)](https://github.com/rimixyz/morphe-patches/releases/latest)
[![Stars](https://img.shields.io/github/stars/rimixyz/morphe-patches?style=for-the-badge&label=Stars&color=EAB308&logo=github&logoColor=white)](https://github.com/rimixyz/morphe-patches/stargazers)
[![License](https://img.shields.io/github/license/rimixyz/morphe-patches?style=for-the-badge&label=License&color=10B981)](LICENSE)

Personal collection of Android app & game patches for use with [Morphe](https://morphe.software).

[Patches](#-patches) &middot; [Installing](#-installing) &middot; [Requests](#-requests--issues) &middot; [Building](#-building) &middot; [Disclaimer](#-disclaimer) &middot; [License](#-license)

</div>

---

## 🍡 About

**Good apps shouldn't trap users behind abusive paywalls.** Too many everyday tools and games lock basic, local features behind aggressive subscriptions and dark patterns — and that just doesn't sit right with me. **RimiPatches** is a personal collection of patches made out of necessity, because I think others might find them useful, or simply for the fun of tinkering. Updates happen at my own pace, with no fixed schedules or guarantees.

> [!NOTE]
> Every patch released to `main` is **always tested on a real device** before shipping. Pre-release builds on `dev` are work-in-progress and **may or may not have been tested yet**.

## 🩹 Patches

<!-- PATCHES_START -->
> **[v1.15.0](https://github.com/rimixyz/morphe-patches/releases/tag/v1.15.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**77 patches** across **30 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

### ⭐ Actively Maintained

<sub>Apps I use regularly and keep updated.</sub>

| App | Patches | Version | Package |
|---|:---:|---|---|
| <img src="https://publicmetadata.co.uk/eu.smartpatient.mytherapy" width="24" height="24" align="top" alt=""> [**MyTherapy**](PATCHES.md#mytherapy-eusmartpatientmytherapy) | 5 | `4.18.3` | [`eu.smartpatient.mytherapy`](https://play.google.com/store/apps/details?id=eu.smartpatient.mytherapy) |
| <img src="https://publicmetadata.co.uk/com.newstargames.newstarsoccer" width="24" height="24" align="top" alt=""> [**New Star Soccer**](PATCHES.md#new-star-soccer-comnewstargamesnewstarsoccer) | 11 | `4.35` | [`com.newstargames.newstarsoc…`](https://play.google.com/store/apps/details?id=com.newstargames.newstarsoccer "com.newstargames.newstarsoccer") |

### 📦 One-off / As-is

<sub>Patched once with no guaranteed schedule — though I may still update an app if it's quick or I start using it again.<br>Need an update for one of these? <a href="https://github.com/rimixyz/morphe-patches/issues/new?template=app_update_request.yml">Open an issue</a>.</sub>

| App | Patches | Version | Package |
|---|:---:|---|---|
| <img src="https://publicmetadata.co.uk/yqtrack.app" width="24" height="24" align="top" alt=""> [**17TRACK**](PATCHES.md#17track-yqtrackapp) | 2 | `3.1.6988` | [`yqtrack.app`](https://play.google.com/store/apps/details?id=yqtrack.app) |
| <img src="https://publicmetadata.co.uk/com.androxus.touchthenotch" width="24" height="24" align="top" alt=""> [**Action Notch**](PATCHES.md#action-notch-comandroxustouchthenotch) | 2 | `1.7.3` | [`com.androxus.touchthenotch`](https://play.google.com/store/apps/details?id=com.androxus.touchthenotch) |
| <img src="https://publicmetadata.co.uk/com.androxus.batterymeter" width="24" height="24" align="top" alt=""> [**AmpereFlow**](PATCHES.md#ampereflow-comandroxusbatterymeter) | 2 | `2.3.4` | [`com.androxus.batterymeter`](https://play.google.com/store/apps/details?id=com.androxus.batterymeter) |
| <img src="https://publicmetadata.co.uk/com.truedevelopersstudio.automatictap.autoclicker" width="24" height="24" align="top" alt=""> [**Auto Clicker**](PATCHES.md#auto-clicker-comtruedevelopersstudioautomatictapautoclicker) | 2 | `2.3.0` | [`com.truedevelopersstudio.au…`](https://play.google.com/store/apps/details?id=com.truedevelopersstudio.automatictap.autoclicker "com.truedevelopersstudio.automatictap.autoclicker") |
| <img src="https://publicmetadata.co.uk/autoclicker.clicker.autoclickerapp.autoclickerforgames" width="24" height="24" align="top" alt=""> [**Auto Clicker (for Games)**](PATCHES.md#auto-clicker-for-games-autoclickerclickerautoclickerappautoclickerforgames) | 2 | `1.4.9` | [`autoclicker.clicker.autocli…`](https://play.google.com/store/apps/details?id=autoclicker.clicker.autoclickerapp.autoclickerforgames "autoclicker.clicker.autoclickerapp.autoclickerforgames") |
| <img src="https://publicmetadata.co.uk/com.xstudios.cleanx" width="24" height="24" align="top" alt=""> [**CleanX**](PATCHES.md#cleanx-comxstudioscleanx) | 3 | `1.0.10` | [`com.xstudios.cleanx`](https://play.google.com/store/apps/details?id=com.xstudios.cleanx) |
| <img src="https://publicmetadata.co.uk/net.daylio" width="24" height="24" align="top" alt=""> [**Daylio**](PATCHES.md#daylio-netdaylio) | 1 | `1.72.0` | [`net.daylio`](https://play.google.com/store/apps/details?id=net.daylio) |
| <img src="https://publicmetadata.co.uk/com.coffeebeanventures.easyvoicerecorder" width="24" height="24" align="top" alt=""> [**Easy Voice Recorder**](PATCHES.md#easy-voice-recorder-comcoffeebeanventureseasyvoicerecorder) | 1 | `3.1.0` | [`com.coffeebeanventures.easy…`](https://play.google.com/store/apps/details?id=com.coffeebeanventures.easyvoicerecorder "com.coffeebeanventures.easyvoicerecorder") |
| <img src="https://publicmetadata.co.uk/com.habitnow" width="24" height="24" align="top" alt=""> [**HabitNow**](PATCHES.md#habitnow-comhabitnow) | 3 | `2.5.5` | [`com.habitnow`](https://play.google.com/store/apps/details?id=com.habitnow) |
| <img src="https://publicmetadata.co.uk/net.cachapa.libra" width="24" height="24" align="top" alt=""> [**Libra Weight Manager**](PATCHES.md#libra-weight-manager-netcachapalibra) | 1 | `4.9.17` | [`net.cachapa.libra`](https://play.google.com/store/apps/details?id=net.cachapa.libra) |
| <img src="https://publicmetadata.co.uk/com.blogspot.byterevapps.lollipopscreenrecorder" width="24" height="24" align="top" alt=""> [**Lollipop Screen Recorder**](PATCHES.md#lollipop-screen-recorder-comblogspotbyterevappslollipopscreenrecorder) | 1 | `4.22.1` | [`com.blogspot.byterevapps.lo…`](https://play.google.com/store/apps/details?id=com.blogspot.byterevapps.lollipopscreenrecorder "com.blogspot.byterevapps.lollipopscreenrecorder") |
| <img src="https://publicmetadata.co.uk/com.tenqube.notisave" width="24" height="24" align="top" alt=""> [**Notisave**](PATCHES.md#notisave-comtenqubenotisave) | 3 | `274.1.3.2` | [`com.tenqube.notisave`](https://play.google.com/store/apps/details?id=com.tenqube.notisave) |
| <img src="https://publicmetadata.co.uk/com.popularapp.periodcalendar" width="24" height="24" align="top" alt=""> [**Period Calendar**](PATCHES.md#period-calendar-compopularappperiodcalendar) | 2 | `1.80.371` | [`com.popularapp.periodcalend…`](https://play.google.com/store/apps/details?id=com.popularapp.periodcalendar "com.popularapp.periodcalendar") |
| <img src="https://publicmetadata.co.uk/com.mi.android.globallauncher" width="24" height="24" align="top" alt=""> [**POCO Launcher**](PATCHES.md#poco-launcher-commiandroidgloballauncher) | 1 | `RELEASE-7.50.06.2599-10091027` | [`com.mi.android.globallaunch…`](https://play.google.com/store/apps/details?id=com.mi.android.globallauncher "com.mi.android.globallauncher") |
| <img src="https://publicmetadata.co.uk/com.bilingify.readest" width="24" height="24" align="top" alt=""> [**Readest**](PATCHES.md#readest-combilingifyreadest) | 2 | `0.12.26` | [`com.bilingify.readest`](https://play.google.com/store/apps/details?id=com.bilingify.readest) |
| <img src="https://publicmetadata.co.uk/recover.deleted.messages.business.messagerecovery" width="24" height="24" align="top" alt=""> [**Recover Deleted Messages**](PATCHES.md#recover-deleted-messages-recoverdeletedmessagesbusinessmessagerecovery) | 2 | `1.0.30` | [`recover.deleted.messages.bu…`](https://play.google.com/store/apps/details?id=recover.deleted.messages.business.messagerecovery "recover.deleted.messages.business.messagerecovery") |
| <img src="https://publicmetadata.co.uk/com.newstargames.retrobowl" width="24" height="24" align="top" alt=""> [**Retro Bowl**](PATCHES.md#retro-bowl-comnewstargamesretrobowl) | 2 | `1.6.54` | [`com.newstargames.retrobowl`](https://play.google.com/store/apps/details?id=com.newstargames.retrobowl) |
| <img src="https://publicmetadata.co.uk/com.northcube.sleepcycle" width="24" height="24" align="top" alt=""> [**Sleep Cycle**](PATCHES.md#sleep-cycle-comnorthcubesleepcycle) | 1 | `4.26.48` | [`com.northcube.sleepcycle`](https://play.google.com/store/apps/details?id=com.northcube.sleepcycle) |
| <img src="https://publicmetadata.co.uk/com.tdm.manager" width="24" height="24" align="top" alt=""> [**TDM**](PATCHES.md#tdm-comtdmmanager) | 1 | `2.2.4` | [`com.tdm.manager`](https://play.google.com/store/apps/details?id=com.tdm.manager) |
| <img src="https://publicmetadata.co.uk/com.byv.TheCatapult" width="24" height="24" align="top" alt=""> [**The Catapult**](PATCHES.md#the-catapult-combyvthecatapult) | 2 | `1.4.1` | [`com.byv.TheCatapult`](https://play.google.com/store/apps/details?id=com.byv.TheCatapult) |
| <img src="https://publicmetadata.co.uk/com.byv.TheCatapult2" width="24" height="24" align="top" alt=""> [**The Catapult 2**](PATCHES.md#the-catapult-2-combyvthecatapult2) | 5 | `8.3.7` | [`com.byv.TheCatapult2`](https://play.google.com/store/apps/details?id=com.byv.TheCatapult2) |
| <img src="https://publicmetadata.co.uk/com.ibillstudio.thedaycouple" width="24" height="24" align="top" alt=""> [**The Couple (Days in Love)**](PATCHES.md#the-couple-days-in-love-comibillstudiothedaycouple) | 2 | `v4.0.11` | [`com.ibillstudio.thedaycouple`](https://play.google.com/store/apps/details?id=com.ibillstudio.thedaycouple) |
| <img src="https://publicmetadata.co.uk/com.aboutjsp.thedaybefore" width="24" height="24" align="top" alt=""> [**The Day Before**](PATCHES.md#the-day-before-comaboutjspthedaybefore) | 2 | `v5.3.0` | [`com.aboutjsp.thedaybefore`](https://play.google.com/store/apps/details?id=com.aboutjsp.thedaybefore) |
| <img src="https://publicmetadata.co.uk/com.dattatech.thenotch" width="24" height="24" align="top" alt=""> [**TheNotch**](PATCHES.md#thenotch-comdattatechthenotch) | 2 | `0.1.52` | [`com.dattatech.thenotch`](https://play.google.com/store/apps/details?id=com.dattatech.thenotch) |
| <img src="https://publicmetadata.co.uk/video.downloader.videodownloader.tube" width="24" height="24" align="top" alt=""> [**Video Downloader**](PATCHES.md#video-downloader-videodownloadervideodownloadertube) | 1 | `1.49.0` | [`video.downloader.videodownl…`](https://play.google.com/store/apps/details?id=video.downloader.videodownloader.tube "video.downloader.videodownloader.tube") |
| <img src="https://publicmetadata.co.uk/air.WRCareer" width="24" height="24" align="top" alt=""> [**Wrestling Revolution**](PATCHES.md#wrestling-revolution-airwrcareer) | 2 | `2.150.64` | [`air.WRCareer`](https://play.google.com/store/apps/details?id=air.WRCareer) |
| <img src="https://publicmetadata.co.uk/videoeditor.videorecorder.screenrecorder" width="24" height="24" align="top" alt=""> [**XRecorder**](PATCHES.md#xrecorder-videoeditorvideorecorderscreenrecorder) | 5 | `2.5.6.1` | [`videoeditor.videorecorder.s…`](https://play.google.com/store/apps/details?id=videoeditor.videorecorder.screenrecorder "videoeditor.videorecorder.screenrecorder") |
| <img src="https://publicmetadata.co.uk/com.holandastudios.yourlife" width="24" height="24" align="top" alt=""> [**YourLife Simulator**](PATCHES.md#yourlife-simulator-comholandastudiosyourlife) | 5 | `1.1.3` | [`com.holandastudios.yourlife`](https://play.google.com/store/apps/details?id=com.holandastudios.yourlife) |

### 🌐 Universal

<sub>Patches that can be applied to any compatible Android app.</sub>

| Patch | Details |
|---|---|
| [**Spoof install source**](PATCHES.md#universal-spoof-install-source) | Makes the app think it was installed from Google Play. Useful when an app blocks features because it detects a sideloaded install. |
<!-- PATCHES_END -->

## 📲 Installing

1. **Install [Morphe Manager](https://morphe.software)** on your device *(Android 8.0 or later)*.
2. **Add this source** with one tap, or paste the repository URL manually in Morphe Manager:

   <a href="https://morphe.software/add-source?github=rimixyz/morphe-patches">
     <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="44">
   </a>

   ```text
   https://github.com/rimixyz/morphe-patches
   ```
3. **Patch & install** — pick a supported app, grab the matching APK version listed in [PATCHES.md](PATCHES.md), apply your patches, and install.

### Release Channels

| Channel | Stability | What to expect |
|---|:---:|---|
| 🟢 **`main`** | **Stable** | Always tested on a real device before release — recommended for everyday use. |
| 🟠 **`dev`** | **Pre-release** | Early builds & work-in-progress updates *(may be untested)*. Enable **Pre-release patches** for this source in Morphe Manager. |
| 🧪 **Experimental** | **Testing** | Targets still under investigation — may be incomplete, unstable, or removed at any time. |

> [!TIP]
> Always match the **exact target version** listed for each app and check [PATCHES.md](PATCHES.md) for any app-specific notes (such as Accessibility requirements or mutually exclusive patches).

## 💬 Requests & Issues

- **Want an update for an existing app** (including apps listed under *One-off / As-is*) or found a bug? [Open an issue](https://github.com/rimixyz/morphe-patches/issues/new/choose) with the app name, version, and details.
- There is no guarantee every request will be picked up — updates depend on free time, complexity, and interest (especially for server-enforced features or heavily protected targets).

## 🔨 Building

You need **Java 21**, the Android SDK (`ANDROID_HOME` or `sdk.dir` in `local.properties`), and a GitHub token with `read:packages`:

```bash
./gradlew :patches:buildAndroid
```

The compiled bundle is written to `patches/build/libs/`. To run the test suite:

```bash
./gradlew :patches:test
```

## 🚨 Disclaimer

These patches are provided as is, without warranty of any kind, for **educational and personal use only**.

- **Use them only on apps you legally own.** They are intended for studying, accessibility tweaks, and personal customization of software you already own or that is free. Do not redistribute patched copies of anyone's apps.
- **No apps are distributed here.** This repository contains only patch source code and build scripts. It hosts no APKs.
- **Non-commercial project.** There are no paid tiers, no ads, and nothing for sale.
- **Use at your own risk.** Modifying apps can violate their terms of service and may lead to account restrictions, bans, data loss, or apps that no longer work. The author accepts no liability and gives no guarantee that any patch works on a particular app or version.
- **No affiliation.** This project is not affiliated with, endorsed by, or connected to Google, Morphe, ReVanced, or any app developer. All trademarks belong to their respective owners.
- **Takedown requests.** If you are a rights holder and believe something here infringes your rights, open an issue naming the exact file or patch and describing the concern. It will be reviewed promptly and in good faith.

## 📜 License

Licensed under the [GNU General Public License v3.0](LICENSE), with additional conditions under GPLv3 Section 7 inherited from Morphe:

- **Attribution (7b):** all original notices and disclaimers are preserved.
- **Name & branding (7c & 7e):** the **"Morphe"** name, logos, and trademarks are not used to brand this project, which is an independent third-party bundle *for use with* Morphe.

See [NOTICE](NOTICE) for the full conditions. Built on prior work by [Morphe](https://morphe.software) and [ReVanced](https://github.com/ReVanced).
