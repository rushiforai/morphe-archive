<div align="center">
  <img src="assets/readme/hero.svg" alt="Wagg13 Patch Lab — Android customization" width="100%" />
</div>

<h1 align="center">Wagg13 Morphe Patches</h1>

<p align="center">
  Independent Android patches focused on useful feature changes, cleaner interfaces and better control over supported apps.
  Built for <a href="https://morphe.software/">Morphe</a>.
</p>

<div align="center">
  <a href="https://buymeacoffee.com/wagg13" target="_blank">
    <img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" height="50" />
  </a>
</div>

<div align="center">
  <a href="https://morphe.software/add-source?github=WaggBR/Wagg13Patch_Morphe"><img src="https://img.shields.io/badge/ADD%20TO-MORPHE-7C3AED?style=for-the-badge&logo=android&logoColor=white" alt="Add to Morphe" /></a>
  <a href="https://github.com/WaggBR/Wagg13Patch_Morphe/releases"><img src="https://img.shields.io/github/v/release/WaggBR/Wagg13Patch_Morphe?include_prereleases&style=for-the-badge&label=RELEASE" alt="Latest release" /></a>
</div>

<div align="center">
  <img src="https://img.shields.io/github/license/WaggBR/Wagg13Patch_Morphe?style=flat-square&label=license" alt="GPLv3 license" />
  <img src="https://img.shields.io/github/issues/WaggBR/Wagg13Patch_Morphe?style=flat-square&label=open%20issues" alt="Open issues" />
  <img src="https://img.shields.io/badge/apps-64-0EA5E9?style=flat-square" alt="64 supported apps" />
  <img src="https://img.shields.io/badge/patches-219-14B8A6?style=flat-square" alt="219 patches" />
  <img src="https://img.shields.io/badge/primary%20architecture-arm64--v8a-64748B?style=flat-square" alt="arm64-v8a" />
</div>

<br />


> [!WARNING]
> **Modified apps carry account and data risks.** Patching may violate an app's terms of service and can lead to warnings, restrictions or account bans. Use these patches at your own risk. The project author is not responsible for account actions, data loss or other consequences.

> [!NOTE]
> **Beta:** Instagram's *Story mention indicator*, *Story like history*, *Save Instants to gallery* and the *Instants Mod* are version-pinned beta features. They may contain bugs or stop working after an app update. Instagram patches target different versions and cannot all be combined in one APK.

## Explore the apps

A quick overview of what each app's patches change. Select an app to jump to its full patch list and supported versions.

<table>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-buzzcast"><img src="assets/readme/app-icons/buzzcast.svg" width="56" height="56" align="left" alt="BuzzCast icon" /></a>
      <strong><a href="#app-buzzcast">BuzzCast</a></strong><br />
      <sub>20 patches · v3.3.02</sub><br />
      <sub>Local SVIP state, fewer ads and a cleaner live-room experience.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-instagram"><img src="assets/readme/app-icons/instagram.svg" width="56" height="56" align="left" alt="Instagram icon" /></a>
      <strong><a href="#app-instagram">Instagram</a></strong><br />
      <sub>5 patches · v452.1 / v439.0</sub><br />
      <sub>Story like/watch history, story archive, mention indicator, Instants saving and re-signed build trust support.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-instagram-instants-457"><img src="assets/readme/app-icons/instagram-instants.svg" width="56" height="56" align="left" alt="Instagram Instants (457) icon" /></a>
      <strong><a href="#app-instagram-instants-457">Instagram Instants (457)</a></strong><br />
      <sub>2 patches · v457.0</sub><br />
      <sub>Gallery upload with camera filters, plus a Mod Settings screen.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-telegraph"><img src="assets/readme/app-icons/telegraph.svg" width="56" height="56" align="left" alt="Telegraph (Graph Messenger) icon" /></a>
      <strong><a href="#app-telegraph">Telegraph (Graph Messenger)</a></strong><br />
      <sub>16 patches · v13.4.6.2</sub><br />
      <sub>Ad and tracker cleanup, ghost mode, fewer chat restrictions and local Premium state.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-tinder"><img src="assets/readme/app-icons/tinder.svg" width="56" height="56" align="left" alt="Tinder icon" /></a>
      <strong><a href="#app-tinder">Tinder</a></strong><br />
      <sub>23 patches · v17.44.0 / v17.46.1</sub><br />
      <sub>Fewer ads and promotions, privacy tweaks and quality-of-life controls.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-picsart"><img src="assets/readme/app-icons/picsart.svg" width="56" height="56" align="left" alt="Picsart icon" /></a>
      <strong><a href="#app-picsart">Picsart</a></strong><br />
      <sub>5 patches · v31.2.6</sub><br />
      <sub>Local Premium state, ad removal, a dark theme with AMOLED surfaces, and a cleaner editing interface.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-car-scanner"><img src="assets/readme/app-icons/car-scanner.svg" width="56" height="56" align="left" alt="Car Scanner icon" /></a>
      <strong><a href="#app-car-scanner">Car Scanner</a></strong><br />
      <sub>2 patches · v2.1.50 / v2.2.52</sub><br />
      <sub>Pro unlock for the 2.2.52 and 2.2.64 arm64 builds; Pro also hides ads.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-pinterest"><img src="assets/readme/app-icons/pinterest.svg" width="56" height="56" align="left" alt="Pinterest icon" /></a>
      <strong><a href="#app-pinterest">Pinterest</a></strong><br />
      <sub>4 patches · v14.39–14.41 / v14.44–14.47</sub><br />
      <sub>Delete button in the pin menu, promoted-pin removal, usage-tracking block and glass navigation bar.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-instaprime"><img src="assets/readme/app-icons/instagram.svg" width="56" height="56" align="left" alt="InstaPrime icon" /></a>
      <strong><a href="#app-instaprime">InstaPrime</a></strong><br />
      <sub>3 patches · v435.0.0.37.76 (7.2) / v451.0.0.53.80 (beta2)</sub><br />
      <sub>Local Premium state for InstaPrime 7.2 and 8.0.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-notifications-simulator"><img src="assets/readme/app-icons/notifications-simulator.svg" width="56" height="56" align="left" alt="Notifications Simulator icon" /></a>
      <strong><a href="#app-notifications-simulator">Notifications Simulator</a></strong><br />
      <sub>1 patch · v1.11.1</sub><br />
      <sub>Removes ads and rewarded-video blockers from scheduling flows.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-image-video-date-fixer"><img src="assets/readme/app-icons/image-video-date-fixer.svg" width="56" height="56" align="left" alt="Image & Video Date Fixer icon" /></a>
      <strong><a href="#app-image-video-date-fixer">Image & Video Date Fixer</a></strong><br />
      <sub>1 patch · v3.10.1 / v3.11.0</sub><br />
      <sub>Enables the app's Premium features locally.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-native-camera"><img src="assets/readme/app-icons/native-camera.svg" width="56" height="56" align="left" alt="Native Camera icon" /></a>
      <strong><a href="#app-native-camera">Native Camera</a></strong><br />
      <sub>1 patch · v1.4 / 1.4.1 / 1.4.4 / 1.4.8</sub><br />
      <sub>Enables Premium camera tools and handles PairIP license checks.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-bisbi"><img src="assets/readme/app-icons/bisbi.svg" width="56" height="56" align="left" alt="Bisbi icon" /></a>
      <strong><a href="#app-bisbi">Bisbi</a></strong><br />
      <sub>1 patch · v1.0.2</sub><br />
      <sub>Enables the local Premium state.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-icsee"><img src="assets/readme/app-icons/icsee.svg" width="56" height="56" align="left" alt="iCSee icon" /></a>
      <strong><a href="#app-icsee">iCSee</a></strong><br />
      <sub>2 patches · v7.9.5_G</sub><br />
      <sub>Hides splash ads, interstitial ads and promotional pop-ups.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-yoosee"><img src="assets/readme/app-icons/yoosee.svg" width="56" height="56" align="left" alt="Yoosee icon" /></a>
      <strong><a href="#app-yoosee">Yoosee</a></strong><br />
      <sub>2 patches · v6.47.1</sub><br />
      <sub>Removes ads and promotional pop-ups.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-amnis"><img src="assets/readme/app-icons/amnis.svg" width="56" height="56" align="left" alt="Amnis icon" /></a>
      <strong><a href="#app-amnis">Amnis</a></strong><br />
      <sub>1 patch · v1.0.18</sub><br />
      <sub>Premium unlock that also removes every ad and keeps torrent playback working after patching.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-claude"><img src="assets/readme/app-icons/claude.svg" width="56" height="56" align="left" alt="Claude icon" /></a>
      <strong><a href="#app-claude">Claude</a></strong><br />
      <sub>3 patches · v1.261119.19 / v1.261120.19 / v1.261209.19 / v1.261211.19</sub><br />
      <sub>Account switcher, Sentry telemetry block and microG support.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-cpu-z"><img src="assets/readme/app-icons/cpu-z.svg" width="56" height="56" align="left" alt="CPU-Z icon" /></a>
      <strong><a href="#app-cpu-z">CPU-Z</a></strong><br />
      <sub>4 patches · v1.60</sub><br />
      <sub>Ad removal, Premium unlock and translations for the interface and settings.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-glassify"><img src="assets/readme/app-icons/glassify.svg" width="56" height="56" align="left" alt="Glassify icon" /></a>
      <strong><a href="#app-glassify">Glassify</a></strong><br />
      <sub>2 patches · v1.6.1</sub><br />
      <sub>Removes ads, unlocks Pro widgets and drops the license check.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-hyperos-downloader"><img src="assets/readme/app-icons/hyperos-downloader.svg" width="56" height="56" align="left" alt="HyperOS Downloader icon" /></a>
      <strong><a href="#app-hyperos-downloader">HyperOS Downloader</a></strong><br />
      <sub>2 patches · v6.1.0</sub><br />
      <sub>Pro unlock, ad-free use, onboarding skip and tamper/license bypass.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-igames-ps2"><img src="assets/readme/app-icons/igames-ps2.svg" width="56" height="56" align="left" alt="IGAMES+PS2 icon" /></a>
      <strong><a href="#app-igames-ps2">IGAMES+PS2</a></strong><br />
      <sub>2 patches · v2.2.0</sub><br />
      <sub>Premium unlock, ad removal, install fix and a custom games folder.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-mediafire"><img src="assets/readme/app-icons/mediafire.svg" width="56" height="56" align="left" alt="MediaFire icon" /></a>
      <strong><a href="#app-mediafire">MediaFire</a></strong><br />
      <sub>3 patches · v5.9.18</sub><br />
      <sub>AMOLED theme, ad removal and local premium options.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-morphe-manager"><img src="assets/readme/app-icons/morphe-manager.svg" width="56" height="56" align="left" alt="Morphe Manager icon" /></a>
      <strong><a href="#app-morphe-manager">Morphe Manager</a></strong><br />
      <sub>3 patches · v2.7.1 / v2.8.0 / v2.10.2 / v2.11.0</sub><br />
      <sub>Hides source-update notices and adds a warning button for missing metadata.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-photo-search"><img src="assets/readme/app-icons/photo-search.svg" width="56" height="56" align="left" alt="Photo Search icon" /></a>
      <strong><a href="#app-photo-search">Photo Search</a></strong><br />
      <sub>2 patches · v2.1.50</sub><br />
      <sub>Removes ads and unlocks Premium features.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-preview-for-instagram-feed"><img src="assets/readme/app-icons/preview-for-instagram-feed.svg" width="56" height="56" align="left" alt="Preview for Instagram icon" /></a>
      <strong><a href="#app-preview-for-instagram-feed">Preview for Instagram Feed</a></strong><br />
      <sub>2 patches · v2.12.1</sub><br />
      <sub>Ad removal, no photo-selection limit and Pro unlock.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-privary-secure-photo-vault"><img src="assets/readme/app-icons/privary-secure-photo-vault.svg" width="56" height="56" align="left" alt="PRIVARY icon" /></a>
      <strong><a href="#app-privary-secure-photo-vault">PRIVARY Secure Photo Vault</a></strong><br />
      <sub>3 patches · v3.3.6 Lancelot</sub><br />
      <sub>Premium unlock, ad removal and Google Drive backup via microG.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-video-downloader"><img src="assets/readme/app-icons/video-downloader.svg" width="56" height="56" align="left" alt="Video Downloader icon" /></a>
      <strong><a href="#app-video-downloader">Video Downloader</a></strong><br />
      <sub>6 patches · v2.8.0</sub><br />
      <sub>Ad removal, Premium unlock, popup blocking, splash skip and signature fix.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-background-eraser"><img src="assets/readme/app-icons/background-eraser.svg" width="56" height="56" align="left" alt="Background Eraser icon" /></a>
      <strong><a href="#app-background-eraser">Background Eraser</a></strong><br />
      <sub>1 patch · v36.0.0</sub><br />
      <sub>Removes banner and full-screen ads.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-zarchiver"><img src="assets/readme/app-icons/zarchiver.svg" width="56" height="56" align="left" alt="ZArchiver icon" /></a>
      <strong><a href="#app-zarchiver">ZArchiver</a></strong><br />
      <sub>4 patches · v1.0.10</sub><br />
      <sub>Unlocks themes (Black/AMOLED), archive thumbnails and backup controls.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-snaptube"><img src="assets/readme/app-icons/snaptube.svg" width="56" height="56" align="left" alt="Snaptube icon" /></a>
      <strong><a href="#app-snaptube">Snaptube</a></strong><br />
      <sub>3 patches · v7.63.0.76330810</sub><br />
      <sub>Removes ads and tracking, blocks background wake-ups and hides update prompts.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-colornote"><img src="assets/readme/app-icons/colornote.svg" width="56" height="56" align="left" alt="ColorNote icon" /></a>
      <strong><a href="#app-colornote">ColorNote</a></strong><br />
      <sub>1 patch · v4.9.4</sub><br />
      <sub>Unlocks Premium and hides purchase prompts.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-blackmagic-camera"><img src="assets/readme/app-icons/blackmagic-camera.svg" width="56" height="56" align="left" alt="Blackmagic Camera icon" /></a>
      <strong><a href="#app-blackmagic-camera">Blackmagic Camera</a></strong><br />
      <sub>4 patches · v3.6.1.0001</sub><br />
      <sub>Unlocks the debug menu, custom bitrate, privacy hardening and license bypass.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-ometv"><img src="assets/readme/app-icons/ometv.svg" width="56" height="56" align="left" alt="OmeTV icon" /></a>
      <strong><a href="#app-ometv">OmeTV</a></strong><br />
      <sub>1 patch · v605116</sub><br />
      <sub>Disables telemetry and advertising identifiers.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-tdm"><img src="assets/readme/app-icons/tdm.svg" width="56" height="56" align="left" alt="TDM icon" /></a>
      <strong><a href="#app-tdm">TDM</a></strong><br />
      <sub>3 patches · v2.2.4</sub><br />
      <sub>Premium unlock, ad removal, telemetry block and strict TLS validation.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-auto-transfer"><img src="assets/readme/app-icons/auto-transfer.svg" width="56" height="56" align="left" alt="Auto Transfer icon" /></a>
      <strong><a href="#app-auto-transfer">Auto Transfer</a></strong><br />
      <sub>2 patches · v4.11.1</sub><br />
      <sub>Unlocks premium rules and removes ads.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-fake-gps-location"><img src="assets/readme/app-icons/fake-gps-location.svg" width="56" height="56" align="left" alt="Fake GPS Location icon" /></a>
      <strong><a href="#app-fake-gps-location">Fake GPS Location</a></strong><br />
      <sub>1 patch · v5.9.0</sub><br />
      <sub>Unlocks Pro tools and removes upgrade prompts.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-pixel-launcher"><img src="assets/readme/app-icons/pixel-launcher.svg" width="56" height="56" align="left" alt="Pixel Launcher icon" /></a>
      <strong><a href="#app-pixel-launcher">Pixel Launcher</a></strong><br />
      <sub>1 patch · v16</sub><br />
      <sub>Adds a compatibility layer for non-Pixel Android 16 ROMs.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-sticker-ly"><img src="assets/readme/app-icons/sticker-ly.svg" width="56" height="56" align="left" alt="Sticker.ly icon" /></a>
      <strong><a href="#app-sticker-ly">Sticker.ly</a></strong><br />
      <sub>3 patches · v3.43.1</sub><br />
      <sub>Unlocks Plus, removes ads and the sticker watermark.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-rastreador-correios"><img src="assets/readme/app-icons/rastreador-correios.svg" width="56" height="56" align="left" alt="Rastreio Black icon" /></a>
      <strong><a href="#app-rastreador-correios">Rastreador Correios (Rastreio Black)</a></strong><br />
      <sub>2 patches · v1.8.21</sub><br />
      <sub>Premium unlock, ad removal and PairIP bypass.</sub>
    </td>
    <td width="50%" valign="middle"></td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-plants-vs-zombies-free"><img src="assets/readme/app-icons/plants-vs-zombies-free.svg" width="56" height="56" align="left" alt="Plants vs. Zombies FREE icon" /></a>
      <strong><a href="#app-plants-vs-zombies-free">Plants vs. Zombies FREE</a></strong><br />
      <sub>5 patches · v3.19.0</sub><br />
      <sub>Infinite sun, faster recharge, startup fix and ad removal.</sub>
    </td>
    <td width="50%" valign="middle"></td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-torrent-stream"><img src="assets/readme/app-icons/torrent-stream.svg" width="56" height="56" align="left" alt="Torrent Stream icon" /></a>
      <strong><a href="#app-torrent-stream">Torrent Stream</a></strong><br />
      <sub>2 patches · v2.0.4</sub><br />
      <sub>Removes ads and unlocks premium features.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-xiaomi-notes"><img src="assets/readme/app-icons/xiaomi-notes.svg" width="56" height="56" align="left" alt="Xiaomi Notes icon" /></a>
      <strong><a href="#app-xiaomi-notes">Xiaomi Notes</a></strong><br />
      <sub>4 patches · v3.3.2.3</sub><br />
      <sub>Runs on non-Xiaomi phones and adds an in-app account sign-in.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-auto-transfer-phone-to-sd-card"><img src="assets/readme/app-icons/auto-transfer-phone-to-sd-card.svg" width="56" height="56" align="left" alt="Auto Transfer to SD icon" /></a>
      <strong><a href="#app-auto-transfer-phone-to-sd-card">Auto Transfer: Phone To SD Card</a></strong><br />
      <sub>1 patch · v1.73</sub><br />
      <sub>Removes ads and unlocks ad-gated features.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-stickermaker-wasticker"><img src="assets/readme/app-icons/stickermaker-wasticker.svg" width="56" height="56" align="left" alt="StickerMaker icon" /></a>
      <strong><a href="#app-stickermaker-wasticker">StickerMaker - WASticker</a></strong><br />
      <sub>2 patches · v1.30.80</sub><br />
      <sub>Unlocks Pro, removes ads and preserves signature checks.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-badoo"><img src="assets/readme/app-icons/badoo.svg" width="56" height="56" align="left" alt="Badoo icon" /></a>
      <strong><a href="#app-badoo">Badoo</a></strong><br />
      <sub>9 patches · v5.494.0</sub><br />
      <sub>Removes ads, tracking and unwanted prompts.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-background-eraser-remove-bg"><img src="assets/readme/app-icons/background-eraser-remove-bg.svg" width="56" height="56" align="left" alt="Background Eraser - Remove BG icon" /></a>
      <strong><a href="#app-background-eraser-remove-bg">Background Eraser - Remove BG</a></strong><br />
      <sub>2 patches · v2.381.110</sub><br />
      <sub>Removes ads, unlocks Pro and fixes crashes after re-signing.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-rastreio-correios"><img src="assets/readme/app-icons/rastreio-correios.svg" width="56" height="56" align="left" alt="Rastreio Correios icon" /></a>
      <strong><a href="#app-rastreio-correios">Rastreio Correios (Lardev)</a></strong><br />
      <sub>2 patches · v3.0.1</sub><br />
      <sub>Unlocks Pro, removes ads and hides shipping notices.</sub>
    </td>
    <td width="50%" valign="middle"></td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-devcheck"><img src="assets/readme/app-icons/devcheck.svg" width="56" height="56" align="left" alt="DevCheck icon" /></a>
      <strong><a href="#app-devcheck">DevCheck</a></strong><br />
      <sub>3 patches · v6.68 / v6.77</sub><br />
      <sub>Pro unlock, true-black AMOLED theme and menu cleanup.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-drivvo"><img src="assets/readme/app-icons/drivvo.svg" width="56" height="56" align="left" alt="Drivvo icon" /></a>
      <strong><a href="#app-drivvo">Drivvo</a></strong><br />
      <sub>2 patches · v14.3</sub><br />
      <sub>Premium unlock, ads removed and your account stays on the device if banned.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-f-droid"><img src="assets/readme/app-icons/f-droid.svg" width="56" height="56" align="left" alt="F-Droid icon" /></a>
      <strong><a href="#app-f-droid">F-Droid</a></strong><br />
      <sub>1 patch · v2.0.3</sub><br />
      <sub>Adds a pure-black AMOLED theme option.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-gb-clube"><img src="assets/readme/app-icons/gb-clube.svg" width="56" height="56" align="left" alt="GB Clube icon" /></a>
      <strong><a href="#app-gb-clube">GB Clube</a></strong><br />
      <sub>3 patches · v4.2.18</sub><br />
      <sub>Local VIP unlock, ad removal and telemetry off.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-gps-speedometer"><img src="assets/readme/app-icons/gps-speedometer.svg" width="56" height="56" align="left" alt="GPS SpeedoMeter icon" /></a>
      <strong><a href="#app-gps-speedometer">GPS SpeedoMeter</a></strong><br />
      <sub>2 patches · v1.3.2</sub><br />
      <sub>Runs on Android 16+ and stops sending phone data.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-google-translate"><img src="assets/readme/app-icons/google-translate.svg" width="56" height="56" align="left" alt="Google Translate icon" /></a>
      <strong><a href="#app-google-translate">Google Translate</a></strong><br />
      <sub>2 patches · v10.47.83</sub><br />
      <sub>Frosted-glass main screen, plus microG-RE support. Note: online translation won't work on re-signed builds.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-happymod"><img src="assets/readme/app-icons/happymod.svg" width="56" height="56" align="left" alt="HappyMod icon" /></a>
      <strong><a href="#app-happymod">HappyMod</a></strong><br />
      <sub>3 patches · v3.4.5</sub><br />
      <sub>Ad and tracker blocking plus privacy hardening.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-http-injector"><img src="assets/readme/app-icons/http-injector.svg" width="56" height="56" align="left" alt="HTTP Injector icon" /></a>
      <strong><a href="#app-http-injector">HTTP Injector</a></strong><br />
      <sub>1 patch · v6.5.0</sub><br />
      <sub>Premium unlock, with the native boot fixes applied automatically.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-lightroom"><img src="assets/readme/app-icons/lightroom.svg" width="56" height="56" align="left" alt="Lightroom icon" /></a>
      <strong><a href="#app-lightroom">Lightroom</a></strong><br />
      <sub>4 patches · v12.0.11 / v12.1.02 (Samsung Store)</sub><br />
      <sub>Premium unlock and promo/upsell hiding.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-mi-file-manager"><img src="assets/readme/app-icons/mi-file-manager.svg" width="56" height="56" align="left" alt="Mi File Manager icon" /></a>
      <strong><a href="#app-mi-file-manager">Mi File Manager</a></strong><br />
      <sub>3 patches · V1-250221</sub><br />
      <sub>Runs outside MIUI, permission prompt and ad removal; provider and crash fixes applied automatically.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-root-checker"><img src="assets/readme/app-icons/root-checker.svg" width="56" height="56" align="left" alt="Root Checker icon" /></a>
      <strong><a href="#app-root-checker">Root Checker</a></strong><br />
      <sub>3 patches · v6.5.13</sub><br />
      <sub>Pro unlock, ad removal and AMOLED dark theme.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-speedtest"><img src="assets/readme/app-icons/speedtest.svg" width="56" height="56" align="left" alt="Speedtest icon" /></a>
      <strong><a href="#app-speedtest">Speedtest</a></strong><br />
      <sub>7 patches · v7.1.6</sub><br />
      <sub>Ad-free unlock, analytics SDKs off and AMOLED theme.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-xiaomi-camera"><img src="assets/readme/app-icons/xiaomi-camera.svg" width="56" height="56" align="left" alt="Xiaomi Camera icon" /></a>
      <strong><a href="#app-xiaomi-camera">Xiaomi Camera</a></strong><br />
      <sub>3 patches · v6.7.000500.0</sub><br />
      <sub>Runs on any phone, analytics off and hidden features unlocked.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-hello-kitty-world"><img src="assets/readme/app-icons/hello-kitty-world.svg" width="56" height="56" align="left" alt="Hello Kitty World icon" /></a>
      <strong><a href="#app-hello-kitty-world">Hello Kitty World</a></strong><br />
      <sub>2 patches · v8.7</sub><br />
      <sub>Free shopping (currency never runs out) and ad removal.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-solid-explorer"><img src="assets/readme/app-icons/solid-explorer.svg" width="56" height="56" align="left" alt="Solid Explorer icon" /></a>
      <strong><a href="#app-solid-explorer">Solid Explorer</a></strong><br />
      <sub>1 patch · v3.7.2b</sub><br />
      <sub>Enables the features locked behind the Pro subscription.</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="middle">
      <a href="#app-payback-3"><img src="assets/readme/app-icons/payback-3.svg" width="56" height="56" align="left" alt="Payback 3 icon" /></a>
      <strong><a href="#app-payback-3">Payback 3</a></strong><br />
      <sub>1 patch · v3.0.4</sub><br />
      <sub>Unlocks purchases and removes ads.</sub>
    </td>
    <td width="50%" valign="middle">
      <a href="#app-cpu-x"><img src="assets/readme/app-icons/cpu-x.svg" width="56" height="56" align="left" alt="CPU X icon" /></a>
      <strong><a href="#app-cpu-x">CPU X</a></strong><br />
      <sub>2 patches · v4.1.8</sub><br />
      <sub>Premium unlock and a pure-black AMOLED theme option.</sub>
    </td>
  </tr>
</table>

<p align="center"><sub>Apps with a custom vector tile show it next to their name.</sub></p>

<div align="center">
  <a href="https://morphe.software/add-source?github=WaggBR/Wagg13Patch_Morphe"><strong>＋ Add Wagg13 patches to Morphe</strong></a>
  &nbsp; · &nbsp;
  <a href="https://github.com/WaggBR/Wagg13Patch_Morphe/releases"><strong>Browse releases</strong></a>
</div>

---

## Quick start

### Recommended · Add the source directly

Open this link on your Android device with Morphe Manager installed:

<div align="center">
  <a href="https://morphe.software/add-source?github=WaggBR/Wagg13Patch_Morphe"><img src="https://img.shields.io/badge/Add%20patch%20source-Morphe-7C3AED?style=for-the-badge&logo=android&logoColor=white" alt="Add patch source to Morphe" /></a>
</div>

### Manual setup

1. Open **Morphe Manager** on your Android device.
2. Go to **Patch Sources**.
3. Add this repository:
   ```text
   https://github.com/WaggBR/Wagg13Patch_Morphe
   ```
4. Enable the patches you need, selecting the exact app version that matches your APK.
5. Build and install the patched APK.

---

## Full patch catalogue

The list below contains the complete patch-level index, including exact supported versions and short descriptions. Expand an app to inspect its patches.

<!-- PATCHES_START -->
> **[v1.3.0](https://github.com/WaggBR/Wagg13Patch_Morphe/releases/tag/v1.3.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;219 patches total
<a id="app-f-droid"></a>
<details>
<summary>📦 F-Droid&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2.0.3 |
| :---: |

- **AMOLED theme**
  Adds a "Black (AMOLED)" option to the Theme setting: pure black backgrounds on every screen, with slightly lifted cards, bars and dialogs so layers stay readable. Works with Material You colors. Pick it in Settings > Theme.

</details>

<a id="app-mediafire"></a>
<details>
<summary>📦 MediaFire&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 5.9.18 |
| :---: |

- **AMOLED theme**
  Makes dark mode pure black. Light mode stays the same.
- **Remove ads**
  Removes the ads and upgrade pop-ups.
- **Unlock premium features**
  Turns on the premium options inside the app. Limits set by your MediaFire account still apply.

</details>

<a id="app-root-checker"></a>
<details>
<summary>📦 Root Checker&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 6.5.13 |
| :---: |

- **AMOLED theme**
  Turns the Dark Theme into pure black for OLED screens (backgrounds, toolbar, tabs, status bar and settings) and enables it by default. You can still switch it off in Settings.
- **Remove ads**
  Marks the Remove Ads purchase as owned: no banners, interstitials, native ads or consent prompts.
- **Unlock premium**
  Marks Root Checker Pro, Verify BusyBox and the Bundle as purchased: unlocks the Pro tabs and the Dark Theme setting and hides the upgrade offers.

</details>

<a id="app-zarchiver"></a>
<details>
<summary>📦 ZArchiver&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 1.0.10 |
| :---: |

- **AMOLED theme Extended**
  Makes the Black theme truly black on every screen (settings, about, editor, dialogs, menus, toolbar and status bar) and the default on a fresh install. A theme you already picked is kept.
- **Disable app backup**
  Stops Android backups (to a computer or the cloud) from copying the app's settings off the device.
- **Unlock archive thumbnails**
  Enables the option to show image thumbnails inside archives.
- **Unlock themes**
  Enables the six built-in themes, including Black (AMOLED), and their accent colors. The free version keeps them locked.

</details>

<a id="app-claude"></a>
<details>
<summary>📦 Claude&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 1.261119.19 | 1.261120.19 | 1.261209.19 | 1.261211.19 |
| :---: | :---: | :---: | :---: |

- **Account switcher**
  Enables the app's built-in account switcher, so you can keep several accounts (up to 3) and switch between them without signing out.
- **Block Sentry telemetry**
  Stops the app sending reports about crashes and errors to an outside service.
- **GmsCore support (microG)**
  Routes Google Play Services calls to GmsCore/microG so Google account sign-in works after the app is re-signed. Requires GmsCore (app.revanced.android.gms) installed.

</details>

<a id="app-google-translate"></a>
<details>
<summary>📦 Google Translate&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 10.47.83.1035954505.3-release |
| :---: |

- **Add microG-RE support**
  Builds microG Translate, a separate app next to Google Translate that signs in through microG-RE. Not for root installs. Requires MicroG-RE or ReVanced GmsCore installed.
  - ⚙️ Options: Package name
- **Glass effect**
  Gives the main screen a frosted-glass look: see-through cards and bars over the wallpaper, plus a soft light edge on the bottom bar. Settings and dialogs stay solid. With window blur (Android 12+) the wallpaper is also blurred; without it the surfaces stay translucent over the sharp wallpaper. WARNING: online translation will not work in patched builds. Morphe re-signs the APK and Google's servers reject re-signed apps (HTTP 400, 'check your connection' error, spatula app-credential check against the Google signing certificate). This affects every re-signed build, patched or not; use the original APK for online translation.

</details>

<a id="app-telegraph"></a>
<details>
<summary>📦 Telegraph (Graph Messenger)&nbsp;&nbsp;•&nbsp;&nbsp;16 patches</summary>
<br>

**🎯 Supported versions:**

| 13.4.6.2 |
| :---: |

- **Anti-delete messages**
  Keeps messages that other people delete, while your own deletes still work.
- **Anti-screenshot notification**
  Blocks screenshot notifications from being sent to the other user.
- **Block Graph servers**
  Stops the app contacting graphmessenger.com, which sends ads, forced-update warnings and recommended chats.
- **Bypass channel restrictions**
  Allows opening, viewing and forwarding content from restricted and sensitive channels.
- **Download speed boost**
  Uses larger download chunks and more parallel connections to speed up downloads.
- **Ghost mode**
  Hides your online status and keeps messages unread until you reply in the chat. Adds an on/off switch in Settings > Chat.
- **Hide typing indicator**
  Hides your typing indicator from other users in all chats.
- **Keep timed media**
  Stops photos, videos and voice messages with a timer from self-destructing after you open them.
- **Remove Telegraph ads**
  Removes sponsored messages, video ads and the sponsored proxy.
- **Remove Telegraph trackers**
  Stops hidden services from collecting how you use the app and from sending crash/usage reports.
- **Remove forced update**
  Removes the blocking dialog shown when Graph marks the installed version as outdated.
- **Remove restrictions**
  Allows copying, forwarding, saving and screenshots in restricted chats and channels.
- **Remove third-party ad SDKs**
  Blocks ad networks built into the app by other companies.
- **Unlock Telegraph Premium**
  Pretends your account is Premium inside the app. Premium-only features that Telegram checks on its own computers still need a real Premium account.
- **Use normal paste**
  Lets you paste copied text normally, including formatted text, instead of the app's special paste handling.
- **Voice to music**
  Plays voice notes in the full music player with a seek bar and background playback.

</details>

<a id="app-instagram"></a>
<details>
<summary>📦 Instagram&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**🎯 Supported versions:**

| 452.1.0.53.64 | 439.0.0.37.89 |
| :---: | :---: |

- **Archive current story**
  Adds "Archive current story" to the long-press menu of your own story avatar.
- **Save Instants to gallery**
  Adds a "Save to gallery" option to the Instants menu, so you can keep the photo or video you are viewing.
- **Story like history**
  Keeps a local history of the stories you liked in the last 24 hours and shows it in a native grid, opened from the story "..." menu.
- **Story mention indicator**
  Shows an "@N mention" pill in the story header when the story mentions someone. Tap it to list and open the mentioned profiles.
- **Watch history**
  Keeps a local history of the stories, posts, reels and profiles you open, without ads. Opened from the story "..." menu, or from the gear menu when that patch is also applied.

</details>

<a id="app-cpu-x"></a>
<details>
<summary>📦 CPU X&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 4.1.8 |
| :---: |

- **Black AMOLED theme**
  Adds a "Black AMOLED" option to Settings > Theme: pure black backgrounds and near-black cards on every screen, while Light and Dark stay unchanged.
- **Enable premium**
  Enables the ad-free (premium) state without a purchase: removes ads and hides the purchase screen and buttons.

</details>

<a id="app-devcheck"></a>
<details>
<summary>📦 DevCheck&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 6.68 | 6.77 |
| :---: | :---: |

- **Black AMOLED theme**
  Makes the dark theme of every accent color truly black (windows, cards, toolbar, dialogs and Material 3 surfaces). The light theme is not changed.
  - ⚙️ Options: Pure black cards
- **Hide menu items**
  Hides Manage subscription, Share and About from the main menu.
- **Unlock premium**
  Unlocks the Pro tools, tests, themes and colors.

</details>

<a id="app-buzzcast"></a>
<details>
<summary>📦 BuzzCast&nbsp;&nbsp;•&nbsp;&nbsp;20 patches</summary>
<br>

**🎯 Supported versions:**

| 3.3.02 |
| :---: |

- **Block app open reports**
  Stops the app from telling BuzzCast every time you open it.
- **Dark mode**
  Automatically darkens the app's screens. The app has no dark theme of its own, so this darkens screens automatically (video, photos and animations are not inverted). Blacks look dark grey, not pure black.
  - ⚙️ Options: Always dark
- **Disable trackers**
  Stops the app from collecting your usage and advertising data.
- **Download chat media**
  Adds a "Download" option to the menu that opens when you press and hold a photo or video in a chat, saving it to the gallery.
- **Hide fan club popup after follow**
  Hides the "Fan group / Join the fan club" promotional popup that opens right after you follow a streamer. Opening the fan club by tapping its button still works.
- **Hide first recharge popups**
  Hides the first-recharge offer pop-ups.
- **Hide floating hearts**
  Hides the hearts that float up at the bottom right of the live screen, above the gift icon.
- **Hide gift tip**
  Hides the "Send gifts to the broadcaster to help him/her on the top" bubble that pops up above the gift icon in live rooms.
- **Hide go-live tip**
  Hides the "Go live" bubble that floats above the camera button.
- **Hide home banner**
  Hides the promotional banner in the middle of the home list.
- **Hide join and follow messages**
  Hides the "joined" and "followed" messages, the join banner, and the automatic "follow me" and "support the streamer" chat messages, and the floating "Follow now +" row.
- **Hide live room cards**
  Hides the rotating event and gift cards in the corner of live rooms.
- **Hide live room games**
  Hides the floating game widgets in live rooms: the "Join" wheel (dish wheel / room games) and the Nautical King pirate ship card. The turntable can still be opened manually from the live menu.
- **Hide live room notice**
  Removes the "healthy live streaming" message shown in every live chat.
- **Hide rating prompts**
  Stops the pop-ups that ask you to rate the app.
- **Hide splash promo**
  Skips the full-screen promotion shown when the app opens.
- **Hide update prompt**
  Stops the pop-up that asks you to update the app.
- **Prevent screenshot detection**
  Stops the app noticing when you take a screenshot or record the screen.
- **Remove screenshot restriction**
  Allows screenshots and screen recording in the app.
- **Unlock SVIP**
  Unlocks SVIP features and removes ads and purchase pop-ups.

</details>

<a id="app-snaptube"></a>
<details>
<summary>📦 Snaptube&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 7.63.0.76330810 |
| :---: |

- **Block tracking**
  Stops the app from sending your usage data and from tracking you for ads.
- **Remove ads**
  Removes all ads, including the "watch an ad to download" prompts.
- **Stop background activity**
  Stops the app from waking itself up in the background.

</details>

<a id="app-pinterest"></a>
<details>
<summary>📦 Pinterest&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 14.39.0 | 14.40.0 | 14.41.0 | 14.44.0 | 14.45.0 | 14.46.0 | 14.47.0 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |

- **Block usage tracking**
  Stops the app from sending your activity to Firebase and AppsFlyer.
- **Delete button in pin menu**
  Adds a delete button to the menu that opens when you press and hold your saved pin. On older app versions it takes the place of the WhatsApp button.
- **Glass navigation bar**
  Gives the bottom navigation buttons a frosted glass look.
  - ⚙️ Options: Glass style
- **Remove promoted pins**
  Removes ads from your feed, search results and boards.

</details>

<a id="app-igames-ps2"></a>
<details>
<summary>📦 IGAMES+PS2&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 2.2.0 |
| :---: |

- **Change games folder**
  Saves downloaded games to Download/IGAMESPS2/ISO so the ISO files can be copied out and played in an emulator or with Open PS2 Loader (OPL) on a real PS2.
- **Unlock Premium**
  Enables Premium, removes ads and shows the subscription screen as purchased.

</details>

<a id="app-colornote"></a>
<details>
<summary>📦 ColorNote&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 4.9.4 |
| :---: |

- **ColorNote Unlock Premium**
  Unlocks all Premium features without a subscription and hides the Premium purchase banner and buttons.

</details>

<a id="app-plants-vs-zombies-free"></a>
<details>
<summary>📦 Plants vs. Zombies FREE&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**🎯 Supported versions:**

| 3.19.0 |
| :---: |

- **Custom sun value**
  Sets the starting sun and the amount each sun pickup adds.
  - ⚙️ Options: Starting sun • Sun per pickup
- **Faster plant recharge**
  Plants are ready again immediately, or keep the original recharge time.
  - ⚙️ Options: Recharge time
- **Infinite sun**
  Every level starts with a huge amount of sun that never goes up or down, so you can plant anything at any time.
  - ⚙️ Options: Sun amount
- **Initial plant damage**
  Configures initial damage values for selected plants.
  - ⚙️ Options: Damage 20 • Damage 40 • Damage 60 • Damage 115
- **Remove ads**
  Skips the video ads. Rewards from ad prompts are given right away.

</details>

<a id="app-blackmagic-camera"></a>
<details>
<summary>📦 Blackmagic Camera&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 3.6.1.0001 |
| :---: |

- **Custom video bitrate**
  Records video at exactly the quality/file-size you choose, instead of the Low/Medium/High presets. Small preview copies are unchanged.
  - ⚙️ Options: Bitrate (Mbps)
- **Harden privacy**
  Removes phone/Bluetooth permissions the app doesn't need and stops copies of app data being backed up to the cloud or a computer.
- **Remove review prompt**
  Stops the in-app "rate this app" Google Play dialog that appears after several recordings.
- **Unlock debug menu**
  Shows the hidden advanced camera settings normally reserved for the developers' testing.

</details>

<a id="app-badoo"></a>
<details>
<summary>📦 Badoo&nbsp;&nbsp;•&nbsp;&nbsp;9 patches</summary>
<br>

**🎯 Supported versions:**

| 5.494.0 |
| :---: |

- **Disable ad network SDKs**
  Stops several advertising companies from starting when the app opens. May break rewarded videos.
- **Disable telemetry**
  Stops analytics/tracking companies (AppsFlyer, Sentry…) from collecting data about you.
- **Hide profile plans**
  Removes the Badoo Extra / Premium plans card from the Plans tab of the profile.
- **Hide promo banners**
  Hides the 'buy Premium/Boost/credits' promotional cards. Sign-in and profile prompts are kept.
- **Hide read receipts**
  Stops telling the other person you read their message. The conversation stays unread on the server.
- **Hide typing indicator**
  Stops sending the "is typing" notification, so the other person never sees you typing.
- **Minimal permissions**
  Removes precise location and device account list access: the app gets approximate location only and no longer suggests e-mails from your accounts.
- **Remove ads**
  Drops the ad configuration the server sends, so no ad placements are loaded. Rewarded videos for credits are not affected.
- **Show unblurred photos**
  Turns off the on-device blur that Badoo applies to user card and locked photos.

</details>

<a id="app-xiaomi-camera"></a>
<details>
<summary>📦 Xiaomi Camera&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 6.7.000500.0 |
| :---: |

- **Disable analytics**
  Stops the app from sending usage data to Xiaomi.
- **Run on any phone**
  Lets the Xiaomi camera app run on phones that are not made by Xiaomi.
- **Unlock hidden features**
  Turns on the advanced settings page and extra camera options that are hidden by default.

</details>

<a id="app-gb-clube"></a>
<details>
<summary>📦 GB Clube&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 4.2.18 |
| :---: |

- **Disable telemetry**
  Turns off Firebase Analytics, Google Analytics, advertising ID collection and Crashlytics through the manifest.
- **Remove ads**
  Stops the app from loading AdMob banner, interstitial, rewarded and native ads.
- **Unlock Premium**
  Unlocks VIP/VIP+ in the app through the native RevenueCat layer (no server check, no Play Billing purchase).

</details>

<a id="app-ometv"></a>
<details>
<summary>📦 OmeTV&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 605116 |
| :---: |

- **Disable telemetry**
  Turns off analytics (Firebase, Crashlytics, Facebook) and removes unused ad permissions.

</details>

<a id="app-tdm"></a>
<details>
<summary>📦 TDM&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 2.2.4 |
| :---: |

- **Disable telemetry**
  Stops the app sending usage data and ad-tracking identifiers to its servers.
- **Remove ads**
  Removes all ad types and the consent form, and stops the ad service from starting.
- **Unlock Premium**
  Marks you as Premium — no ads, no purchase prompts, and you never have to pay.

</details>

<a id="app-instaprime"></a>
<details>
<summary>📦 InstaPrime&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 435.0.0.37.76 | 451.0.0.53.80 |
| :---: | :---: |
|  | arm64-v8a InstaPrime V8.1 Clone only (SHA-256 1226331FC74FFDCCC21A5C62F2E65A16F9B3B14A2C4CAEA514E32FF94AD4D97D) |

- **Disable update check**
  Turns off InstaPrime's update check so no update dialog or forced update is ever shown.
- **Enable Premium**
  Enables an unlimited local Premium subscription in the mod's features and removes the forced update.
- **InstaPrime v8 full mod (beta 2)**
  Full InstaPrime V8.1 mod (base 451.0.0.53.80, arm64): local Premium, ads/analytics/update off

</details>

<a id="app-amnis"></a>
<details>
<summary>📦 Amnis&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.0.18 |
| :---: |

- **Enable Premium**
  Unlocks Premium and blocks every ad — banners, full-screen and rewarded. Warning: some torrents may still fail to load or close the app.

</details>

<a id="app-bisbi"></a>
<details>
<summary>📦 Bisbi&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.0.2 |
| :---: |

- **Enable Premium**
  Unlocks all of Bisbi's paid Premium features for free.

</details>

<a id="app-privary-secure-photo-vault"></a>
<details>
<summary>📦 PRIVARY Secure Photo Vault&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 3.3.6 Lancelot |
| :---: |

- **Enable Premium**
  Unlocks premium features and skips the purchase screen.
- **Google Drive upload**
  Lets you back up photos to Google Drive even on phones without Google's services.
- **Remove ads**
  Removes all ads from the app.

</details>

<a id="app-solid-explorer"></a>
<details>
<summary>📦 Solid Explorer&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.7.2b |
| :---: |

- **Enable Pro**
  Enables the features locked behind the Solid Explorer Pro subscription.

</details>

<a id="app-picsart"></a>
<details>
<summary>📦 Picsart&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**🎯 Supported versions:**

| 31.2.6 |
| :---: |

- **Enable dark mode**
  Turns on Picsart's built-in dark theme, with pure-black backgrounds (best on OLED/AMOLED screens). Experimental: it rewrites a lot of the interface, so some screens can look wrong or misbehave.
  - ⚙️ Options: Follow system theme
- **Hide Try PRO button**
  Removes the "Try PRO" pill from the home toolbar and the create tab.
- **Remove Ads**
  Removes ads from Picsart.
- **Skip onboarding and login**
  Skips the login screen and the first-run onboarding quiz on cold start, opening straight on Home as a guest. You can still log in any time from the Profile tab. Note: after some time using the app as a guest, PicsArt may require you to log in to continue using it.
- **Unlock Premium**
  Unlocks premium features in Picsart.

</details>

<a id="app-auto-transfer"></a>
<details>
<summary>📦 Auto Transfer&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 4.11.1 |
| :---: |

- **Enable premium**
  Unlocks premium features such as date conditions, multiple rules, and backups.
- **Remove ads**
  Removes the banner ads and stops the ad services from starting.

</details>

<a id="app-fake-gps-location"></a>
<details>
<summary>📦 Fake GPS Location&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 5.9.0 |
| :---: |

- **Fake GPS Unlock Pro**
  Unlocks all Pro features (marker import/export, address lookup, draggable marker) and removes the Pro upgrade prompts.

</details>

<a id="app-hello-kitty-world"></a>
<details>
<summary>📦 Hello Kitty World&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 8.7 |
| :---: |

- **Free shopping**
  In-game currency never runs out and IAP packs show as owned, so the shop is free.
- **Remove ads**
  Skips interstitials, rewarded videos and banners; the game follows its own no-ad flow.

</details>

<a id="app-glassify"></a>
<details>
<summary>📦 Glassify&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 1.6.1 |
| :---: |

- **Glassify Remove Ads**
  Removes the full-screen ads and stops the app from requesting them.
- **Glassify Unlock Pro**
  Unlocks all Pro widgets and features without buying a license.

</details>

<a id="app-happymod"></a>
<details>
<summary>📦 HappyMod&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 3.4.5 |
| :---: |

- **HappyMod Privacy Hardening**
  Disables adb backup of app data, un-exports the services and receiver that other apps could start, and drops a legacy launcher-settings permission.
- **HappyMod Remove Ads**
  Blocks the ad networks the app talks to (AdMob, Unity Ads, Mintegral, OpenMediation and others), so interstitial, rewarded and banner ads can't load.
- **HappyMod Remove Trackers**
  Disables Firebase Analytics and Crashlytics collection, drops the advertising-ID permissions and blocks the telemetry hosts the app contacts (Umeng, Firebase, torrent-library stats).

</details>

<a id="app-lightroom"></a>
<details>
<summary>📦 Lightroom&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 12.0.11 | 12.1.02 |
| :---: | :---: |

- **Hide Premium promotions**
  12.0.11 ONLY (APKMirror/Play build). patches for those. Hides upsell banners and 'go premium' buttons so the app shows only your tools.
- **Hide Premium promotions (Samsung Store 12.1.02)**
  Samsung Galaxy Store build ONLY (12.1.02). Hides upsell banners and 'go premium' buttons so the app shows only your tools.
- **Unlock premium**
  12.0.11 ONLY (APKMirror/Play build). Unlocks premium features so paid tools and filters are available for free. NOTE: "Recommended Presets" tab shows "Service unavailable" & "Generative edits (Remove tool)" crash on save because Adobe's server detects the modified app.
- **Unlock premium (Samsung Store 12.1.02)**
  Samsung Galaxy Store build ONLY (12.1.02, Adobe-signed, no PairIP). Unlocks premium features so paid tools and filters are available for free.

</details>

<a id="app-morphe-manager"></a>
<details>
<summary>📦 Morphe Manager&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 2.7.1 | 2.8.0 | 2.10.2 | 2.11.0 |
| :---: | :---: | :---: | :---: |

- **Hide alerts while scrolling**
  Tucks the home alerts away while you scroll the app list and shows them again at the top.
- **Hide sources update notice**
  Hides the "updating sources" and "sources updated" messages shown on the home screen.
- **Sources warning button**
  Adds a warning button next to the bell. Source update warnings wait there instead of popping up.

</details>

<a id="app-xiaomi-notes"></a>
<details>
<summary>📦 Xiaomi Notes&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 3.3.2.3 |
| :---: |

- **Install alongside original (com.miui.notes.morphe)**
  Installs it as a separate cloned app (package com.miui.notes.morphe) so it can sit alongside the original Xiaomi Notes.
  - ⚙️ Options: Cloned package name
- **Non-MIUI support**
  Lets Xiaomi Notes install and run on non-Xiaomi phones by including the missing Xiaomi system pieces it expects.
- **Xiaomi account login**
  Experimental. Adds an in-app Xiaomi account login so the app can sign in to Xiaomi services. Cloud sync is not included.
- **Xiaomi cloud sync**
  Experimental. Turns on Xiaomi Cloud notes sync outside MIUI: adds a Xiaomi Cloud screen (sign in, auto sync, sync now) behind the app's cloud entry. Requires "Xiaomi account login". It syncs against your real account, so try a secondary account first.

</details>

<a id="app-instagram-instants-457"></a>
<details>
<summary>📦 Instagram Instants (457)&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 457.0.0.56.73 |
| :---: |

- **Instants Mod (457)**
  Gallery photo/video upload for Instagram Instants 457, with the camera's filters.
- **Mod Settings**
  Adds a Mod Settings screen to the Instants settings with toggles for the mod features and privacy options.

</details>

<a id="app-drivvo"></a>
<details>
<summary>📦 Drivvo&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 14.3 |
| :---: |

- **Keep account BAN on device **
  Prevents the server from disconnecting you if your account is banned, by keeping your local account on the device in offline mode.
- **Unlock premium**
  Unlocks premium features and removes ads.

</details>

<a id="app-gps-speedometer"></a>
<details>
<summary>📦 GPS SpeedoMeter&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 1.3.2 |
| :---: |

- **Make it work on new Android**
  Lets the app install and run on Android 16 and newer. Asks for location permission when it opens.
- **Stop sending phone data**
  Stops the app from reading your accounts and phone details and sending them to its developer.

</details>

<a id="app-mi-file-manager"></a>
<details>
<summary>📦 Mi File Manager&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| V1-250221 |
| :---: |

- **Permission prompt on start**
  Shows the "All files access" permission dialog when the app starts and opens the app's own settings page.
- **Remove ads**
  Removes native, interstitial and consent-dialog ads and stops the ad SDKs from starting.
- **Run on non-Xiaomi devices**
  Lets the app install and run outside MIUI/HyperOS: forces the Global build flow, uses the standard Android storage permission and removes the dependency on Xiaomi framework classes.

</details>

<a id="app-photo-search"></a>
<details>
<summary>📦 Photo Search&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 2.1.50 |
| :---: |

- **Photo Search Remove Ads**
  Removes all ads (banners, full-screen and app-open ads) and stops the app from requesting them.
- **Photo Search Unlock Premium**
  Unlocks all Premium features without a subscription and removes the paywalls.

</details>

<a id="app-pixel-launcher"></a>
<details>
<summary>📦 Pixel Launcher&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 16 |
| :---: |
| Android 16 (API 36) only. Android 15 and 17 have official Pixel Launcher builds. |

- **ROM compatibility layer**
  Lets Pixel Launcher run on non-Pixel Android 16 ROMs, -tested in HyperOS

</details>

<a id="app-sticker-ly"></a>
<details>
<summary>📦 Sticker.ly&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 3.43.1 |
| :---: |

- **Remove Ads**
  Removes all ads from the app. Works only on version 3.43.1.
- **Remove Sticker Watermark**
  Removes the watermark added to saved stickers. Works only on version 3.43.1.
- **Unlock Plus**
  Unlocks all Sticker.ly Plus features. Works only on version 3.43.1.

</details>

<a id="app-background-eraser-remove-bg"></a>
<details>
<summary>📦 Background Eraser - Remove BG&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 2.381.110 |
| :---: |

- **Remove BG Remove Ads**
  Removes all ads (banners, full-screen, app-open, native and rewarded) and stops the app from requesting them.
- **Remove BG Unlock Premium**
  Unlocks all Pro features without a subscription and removes the paywalls and "watch an ad to unlock" prompts.

</details>

<a id="app-car-scanner"></a>
<details>
<summary>📦 Car Scanner&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 2.1.50 | 2.2.52 |
| :---: | :---: |

- **Remove ads**
  Disables ads (banner, interstitial, open, rewarded) and the consent pop-up.
- **Unlock Pro (2.2.52)**
  Enables Car Scanner Pro on 2.2.52 (arm64) and keeps the app working after patching.

</details>

<a id="app-cpu-z"></a>
<details>
<summary>📦 CPU-Z&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 1.60 |
| :---: |

- **Remove ads**
  Stops the ad service from loading the full-screen ads. Requires "Unlock premium".
- **Translate interface**
  Shows labels like Device, System, Battery and Model in your language instead of English, and translates its tabs. Follows the phone language; set the option to force one.
  - ⚙️ Options: Language
- **Translate settings screens**
  Also translates the Settings and About screens. Turn this off if patching fails; "Translate interface" keeps working without it.
- **Unlock premium**
  Marks the "Remove Ads" purchase as owned: hides the purchase button/menu and the full-screen ad.

</details>

<a id="app-background-eraser"></a>
<details>
<summary>📦 Background Eraser&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 36.0.0 |
| :---: |

- **Remove ads**
  Removes the banner ads and the full-screen ads shown when saving or sharing.

</details>

<a id="app-preview-for-instagram-feed"></a>
<details>
<summary>📦 Preview for Instagram Feed&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 2.12.1 |
| :---: |

- **Remove ads**
  Removes the banner ads shown in the app.
- **Unlock Premium**
  Unlocks all Pro features without a subscription and removes the 12-photo limit of the photo picker.

</details>

<a id="app-rastreador-correios"></a>
<details>
<summary>📦 Rastreador Correios (Rastreio Black)&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 1.8.21 |
| :---: |

- **Remove ads**
  Removes all ad types and stops the ad service from starting. Requires "Unlock premium".
- **Unlock premium**
  Marks the Remove Ads purchase as owned and hides the purchase offer.

</details>

<a id="app-rastreio-correios"></a>
<details>
<summary>📦 Rastreio Correios (Lardev)&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 3.0.1 |
| :---: |

- **Remove ads**
  Removes the banner ad and stops the ad service from starting at boot. Requires "Unlock premium".
- **Unlock premium**
  Marks the app as the PRO build: removes the banner and hides the PRO offer. Also hides the postal-code (CEP) and shipping options, whose screens are missing from this build.

</details>

<a id="app-torrent-stream"></a>
<details>
<summary>📦 Torrent Stream&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 2.0.4 |
| :---: |

- **Remove ads**
  Removes banner, full-screen and rewarded ads.
- **Unlock premium**
  Unlocks all premium features and hides premium offers.

</details>

<a id="app-auto-transfer-phone-to-sd-card"></a>
<details>
<summary>📦 Auto Transfer: Phone To SD Card&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.73 |
| :---: |

- **Remove ads and unlock features**
  Removes all ads and unlocks the features that normally ask you to watch an ad first.

</details>

<a id="app-notifications-simulator"></a>
<details>
<summary>📦 Notifications Simulator&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.11.1 |
| :---: |

- **Remove ads and video blocking**
  Removes banners and rewarded video ads when scheduling or favoriting. Also adds a link to the developer's Telegram channel at the top.

</details>

<a id="app-hyperos-downloader"></a>
<details>
<summary>📦 HyperOS Downloader&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 6.1.0 |
| :---: |

- **Skip onboarding**
  Skips the first-run setup and its purchase offer.
- **Unlock Premium**
  Unlocks all Pro features, including ad-free use.

</details>

<a id="app-speedtest"></a>
<details>
<summary>📦 Speedtest&nbsp;&nbsp;•&nbsp;&nbsp;7 patches</summary>
<br>

**🎯 Supported versions:**

| 7.1.6 |
| :---: |

- **Speedtest Black AMOLED theme**
  Replaces the navy background and card colors with pure black and near-black, so the whole app is AMOLED friendly.
- **Speedtest Disable Appvestor**
  Stops the Appvestor stats and attribution SDK from starting.
- **Speedtest Disable CellRebel**
  Stops the CellRebel background network-measurement SDK from starting.
- **Speedtest Disable Firebase Performance**
  Turns off Firebase Performance Monitoring and Firebase Sessions data collection.
- **Speedtest Disable comScore**
  Stops the comScore audience analytics SDK from starting.
- **Speedtest Remove Ads**
  Hides the banner and the ad shown after a speed test, and stops the ad SDK from starting.
- **Speedtest Unlock Ad-Free**
  Marks the account as ad-free locally, so the app stops offering the ad-free purchase.

</details>

<a id="app-stickermaker-wasticker"></a>
<details>
<summary>📦 StickerMaker - WASticker&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 1.30.80 |
| :---: |

- **StickerMaker Remove Ads**
  Stops the app from requesting and showing any ad (interstitial, app open, native and banner).
- **StickerMaker Unlock Pro**
  Marks the app as Pro: no ads, no Pro paywalls or offer pop-ups, and the Pro-only editor tools unlocked.

</details>

<a id="app-tinder"></a>
<details>
<summary>📦 Tinder&nbsp;&nbsp;•&nbsp;&nbsp;23 patches</summary>
<br>

**🎯 Supported versions:**

| 17.44.0 | 17.46.1 |
| :---: | :---: |

- **Tinder AMOLED Theme**
  Turns the dark theme backgrounds (main surface, cards, sheets, menus and profile screens) pure black.
- **Tinder Block User Button**
  Replaces the swipe screen's First Impression button with Tinder's block-user flow.
- **Tinder Chat Privacy**
  Stops sending typing indicators (1:1 and room chats). Read receipts are derived server-side when a chat is opened, so they cannot be suppressed client-side.
- **Tinder Clean Shares**
  Strips tracking parameters from shared profile links and disables screenshot detection (the prompt that offers to share the profile after a screenshot).
- **Tinder Disable Consent Prompt**
  Suppresses Tinder's in-house privacy/consent (TCF) pop-up. No consent is granted.
- **Tinder Disable Paywall Flow**
  Short-circuits Tinder's central paywall launcher so no paywall screen opens. Also blocks upgrade screens you open yourself.
- **Tinder Disable Watch-an-Ad Sheet**
  Hides the "watch an ad" bottom sheets shown when you are out of likes or rewinds.
- **Tinder Disable WebView Preconnect**
  Prevents a startup crash on some devices caused by the Google Ads component.
- **Tinder Distance First**
  Shows profile distance before Bio and Interests.
- **Tinder Glass UI**
  Frosted-glass look for the main screen: floating pill tab bar, glass gamepad buttons and header controls.
- **Tinder Hide AI Features**
  Hides Tinder's AI photo suggestions entry in the profile media picker.
- **Tinder Hide Premium Settings**
  Removes the paid Settings entries (Get Super Likes, Get Boosts, Incognito, Passport Mode) and the Incognito option from Control My Visibility.
- **Tinder Mod Config**
  Adds a MOD Config button at the top of My Preferences that opens the mod menu.
- **Tinder Pin Likes You Card**
  Keeps the 'Likes you' card pinned at the top of your matches.
- **Tinder Remove Ads**
  Removes the ads shown between profiles in the swipe deck.
- **Tinder Remove Offer Pill**
  Removes the discount offer pill shown at the bottom of the swipe screen.
- **Tinder Remove Plan Banners**
  Removes the Gold/Platinum/Plus self-promotion banners and cards (profile, settings, discovery preferences), the See All Likes button and the Gold paywall that opens when you scroll to the end of the Likes tab.
- **Tinder Remove Rate Prompt**
  Removes the in-app review prompt that asks you to rate Tinder with stars on the Play Store.
- **Tinder Remove Upsell Dialogs**
  Removes upsell pop-ups such as Boost, Primetime Boost, and Secret Admirer.
- **Tinder Remove Upsells**
  Removes sponsored chat messages.
- **Tinder Show Liked Names**
  Experimental: asks the Likes grid to render the unblurred name for every like. Real data only appears if the server sent it; photos may stay blurred.
- **Tinder Typing Read Proxy**
  While the other person is typing, shows the sent-status marker on your outgoing messages and on the chat list, treating their typing as a read receipt.
- **Tinder Unlimited Rewind**
  Lets you rewind without the limit or paywall check.

</details>

<a id="app-http-injector"></a>
<details>
<summary>📦 HTTP Injector&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 6.5.0 |
| :---: |

- **Unlock Premium**
  Unlocks premium features.

</details>

<a id="app-image-video-date-fixer"></a>
<details>
<summary>📦 Image & Video Date Fixer&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.11.0 | 3.10.1 |
| :---: | :---: |

- **Unlock Premium**
  Unlocks all premium features in Image & Video Date Fixer.

</details>

<a id="app-native-camera"></a>
<details>
<summary>📦 Native Camera&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.4 | 1.4.1 | 1.4.4 | 1.4.8 |
| :---: | :---: | :---: | :---: |

- **Unlock Premium**
  Unlocks premium camera features and removes license verification.

</details>

<a id="app-payback-3"></a>
<details>
<summary>📦 Payback 3&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.0.4 |
| :---: |

- **Unlock Purchased**
  Marks the unlimited-coins and remove-ads purchases as owned.

</details>

<a id="app-video-downloader"></a>
<details>
<summary>📦 Video Downloader&nbsp;&nbsp;•&nbsp;&nbsp;6 patches</summary>
<br>

**🎯 Supported versions:**

| 2.8.0 |
| :---: |

- **Video Downloader Disable downloader from download menu**
  Stops this app offering itself in Android's 'Download file with' list for web downloads.
- **Video Downloader Popup blocker**
  Blocks popups and popunder redirects in the in-app browser with Allow / Block / Always Block prompts. Adds "Manage popup rules" as the last item of the 3-dot menu.
- **Video Downloader Remove Ads**
  Stops the app from requesting and showing banner ads.
- **Video Downloader Remove from default browser list**
  Stops this app appearing in Android's default-browser / 'open with' list for web links.
- **Video Downloader Skip splash screen**
  Skips the splash screen so the app opens directly to the main screen.
- **Video Downloader Unlock Premium**
  Marks the app as having the Remove Ads purchase: no ads, no "Remove Ads" menu items and no watch-a-video-to-unlock prompts.

</details>

<a id="app-yoosee"></a>
<details>
<summary>📦 Yoosee&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 6.47.1 |
| :---: |

- **Yoosee Remove Ads**
  Removes the opening ad, banners and rewarded videos, and stops the ad service from starting.
- **Yoosee Remove Pop-ups**
  Hides the promotional notice window, promo banners and the floating promotion icons.

</details>

<a id="app-icsee"></a>
<details>
<summary>📦 iCSee&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 7.9.5_G |
| :---: |

- **iCSee Remove Ads**
  Removes the ads shown when the app opens and between screens.
- **iCSee Remove Pop-ups**
  Hides the promotion window that pops up on the main screens.

</details>

<a id="app-universal"></a>
<details>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

- **Bypass screenshot restrictions**
  Lets you take screenshots and screen recordings inside apps that normally block them, and stops those apps noticing.
- **MicroG integration**
  Lets apps that need Google Play Services work with the free MicroG replacement instead. MicroG must already be installed.

</details>

<!-- PATCHES_END -->

### Patch Details

#### 🔥 Tinder — Ads, Promotions & Privacy
- **Package:** `com.tinder`
- **Functionality:**
  - **Tinder Remove Ads:** removes the ads shown between profiles in the swipe deck.
  - **Tinder Remove Upsells:** removes sponsored chat messages.
  - **Tinder Remove Upsell Dialogs:** removes upsell pop-ups such as Boost, Primetime Boost, and Secret Admirer.
  - **Tinder Remove Plan Banners:** removes the Gold/Platinum/Plus self-promotion banners and cards (profile, settings, discovery preferences), the "See All Likes" button and the Gold paywall that opens when you scroll to the end of the Likes tab.
  - **Tinder Remove Offer Pill:** removes the discount offer pill shown at the bottom of the swipe screen.
  - **Tinder Remove Rate Prompt:** removes the in-app review prompt that asks you to rate Tinder with stars on the Play Store.
  - **Tinder Block User Button:** replaces the swipe screen's First Impression button with Tinder's block-user flow.
  - **Tinder Pin Likes You Card:** keeps the 'Likes you' card pinned at the top of your matches.
  - **Tinder Distance First:** shows profile distance before Bio and Interests.
  - **Tinder Unlimited Rewind:** lets you rewind without the limit or the paywall check.
  - **Tinder Mod Config:** adds a MOD Config button at the top of My Preferences that opens the mod menu.
  - **Tinder Hide Premium Settings:** removes the paid Settings entries (Get Super Likes, Get Boosts, Incognito, Passport Mode) and the Incognito option from Control My Visibility.
  - **Tinder Hide AI Features:** hides Tinder's AI photo suggestions entry in the profile media picker.
  - **Tinder Clean Shares:** strips tracking parameters from shared profile links and disables screenshot detection (the prompt that offers to share the profile after a screenshot).
  - **Tinder Chat Privacy** *(off by default)*: stops sending typing indicators in 1:1 and room chats. Read receipts are derived server-side when a chat is opened, so they cannot be suppressed client-side.
  - **Tinder Typing Read Proxy** *(off by default)*: while the other person is typing, shows the sent-status marker on your outgoing messages and on the chat list, treating their typing as a read receipt.
  - **Tinder Show Liked Names** *(off by default, experimental)*: asks the Likes grid to render the unblurred name for every like. Real data only appears if the server sent it; photos may stay blurred.
  - **Tinder AMOLED Theme** *(off by default)*: turns the dark theme backgrounds (main surface, cards, sheets, menus and profile screens) pure black.
  - **Tinder Glass UI** *(off by default)*: frosted-glass look for the main screen — floating pill tab bar, glass gamepad buttons and header controls.
  - **Tinder Disable WebView Preconnect** *(on by default)*: prevents a startup crash on some devices caused by the Google Ads component.
  - **Tinder Disable Consent Prompt** *(off by default)*: suppresses Tinder's in-house privacy/consent (TCF) pop-up. No consent is granted.
  - **Tinder Disable Paywall Flow** *(off by default)*: short-circuits Tinder's central paywall launcher so no paywall screen opens. Also blocks upgrade screens you open yourself.
  - **Tinder Disable Watch-an-Ad Sheet** *(off by default)*: hides the "watch an ad" bottom sheets shown when you are out of likes or rewinds.
- **Compatibility:** v17.44.0 and v17.46.1 (some patches target 17.46.1 only — see the generated list for per-patch versions)
- **Where to get the APK:** Use Google Play, APKMirror or Uptodown and verify the APK signer. Availability of the exact pinned version may vary.
- **Status:** ✅ Active & Maintained (stable)
- **Limitations:** No Tinder premium subscription can be unlocked by these patches - everything validated by Tinder's servers (including the people who liked your profile) stays locked. The signature spoof needed for push notifications is applied automatically with any patch selection. See **Important Warnings** at the top of this page.
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 🚗 Car Scanner — Pro Unlock
- **Package:** `com.ovz.carscanner`
- **Functionality:**
  - **Unlock Pro (2.2.52):** Pro unlock for the 2.2.52 arm64 build, rewriting its managed store and native guard so the app keeps working after patching.
  - **Unlock Pro (2.2.64):** Pro unlock for the 2.2.64 arm64 build, same managed-store transformation. With Pro active the app hides its ads.
- **Compatibility:** v2.1.50 and v2.2.52
- **Status:** ✅ Active & Maintained
- **Limitations:** The Pro state is simulated locally. Features or services validated by Car Scanner's servers remain unavailable.

#### 📌 Pinterest — Pin Menu, Promoted Pins & Tracking
- **Package:** `com.pinterest`
- **Functionality:**
  - **Delete button in pin menu:** replaces the WhatsApp action in the long-press menu of a saved Pin with a trash-can action that deletes the Pin.
  - **Remove promoted pins:** removes ads from the feed, search results and boards.
  - **Block usage tracking:** stops the app from sending your activity to Firebase and AppsFlyer.
  - **Glass navigation bar:** gives the bottom navigation buttons a frosted glass look (v14.44.0+).
- **Compatibility:** v14.39.0 / v14.40.0 / v14.41.0 / v14.44.0 / v14.45.0 / v14.46.0 / v14.47.0
- **Status:** ✅ Active & Maintained
- **Limitations:** The trash action is available only for Pins owned by the current account.

#### 📷 Native Camera — Premium Unlock
- **Package:** `com.rawcam.app`
- **Functionality:** Enables advanced camera features and stops the app's copy-protection check from closing it.
- **Compatibility:** v1.4, v1.4.1, v1.4.4 and v1.4.8
- **Status:** ✅ Active & Maintained

#### 📸 Instagram — Story Mention Indicator
- **Package:** `com.instagram.android`
- **Functionality:** Shows a pill in the story header with the number of mentions on the story. Tap it to list and open the mentioned profiles.
- **Compatibility:** v439.0.0.37.89 only (the patch is tied to this exact version)
- **Default:** off — enable it manually in Morphe.
- **Status:** 🧪 **Beta** — errors and bugs are expected.
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 📸 Instagram — Story Like History
- **Package:** `com.instagram.android`
- **Functionality:** Records the stories you like in the last 24 hours in a local history and shows them in a native grid, opened from the story "..." menu. Nothing is sent anywhere; the history lives only on the device.
- **Compatibility:** v452.1.0.53.64 only (arm64-v8a)
- **Status:** 🧪 **Beta** — errors and bugs are expected.
- **Limitations:** All Instagram patches except *Story mention indicator* target 452.1.0.53.64; *Story mention indicator* targets 439.0.0.37.89 — they cannot all be combined in the same APK.
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 📸 Instagram — Archive Current Story
- **Package:** `com.instagram.android`
- **Functionality:** Adds "Archive current story" to the long-press menu of your own story avatar, so the story is archived without waiting for it to expire.
- **Compatibility:** v452.1.0.53.64 only (arm64-v8a)
- **Status:** 🧪 **Beta** — errors and bugs are expected.
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 📸 Instagram — Watch History
- **Package:** `com.instagram.android`
- **Functionality:** Keeps a local history of the stories, posts, reels and profiles you open, without ads. Opened from the story "..." menu, or from the gear menu when the *Story like history* patch is also applied.
- **Compatibility:** v452.1.0.53.64 only (arm64-v8a)
- **Status:** 🧪 **Beta** — errors and bugs are expected.
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 📸 Instagram — Save Instants to Gallery
- **Package:** `com.instagram.android`
- **Functionality:** Adds a "Save to gallery" option to the Instants menu, so you can keep the photo or video you are viewing.
- **Compatibility:** v452.1.0.53.64 only (arm64-v8a)
- **Status:** 🧪 **Beta** — errors and bugs are expected.
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 📱 Bisbi — Premium Unlock
- **Package:** `com.nouxi.bisbi`
- **Functionality:** Unlocks premium features in Bisbi.
- **Compatibility:** v1.0.2 only
- **Status:** ✅ Active & Maintained

#### 🔔 Notifications Simulator — Ad Removal
- **Package:** `com.xinesoft.notifications`
- **Functionality:** Removes the AdMob banner and the rewarded video dialog shown when scheduling or favoriting.
- **Compatibility:** v1.11.1 only (the patch edits the app's bundled JavaScript and stops with an error on any other version)
- **Status:** ✅ Active & Maintained

#### 🏴‍☠️ InstaPrime — Premium Unlock
- **Package:** `com.instaprime.android`
- **Functionality:**
  - **Disable update check:** turns off the update check so no update dialog or forced update appears.
  - **Enable Premium:** makes the app treat the current account as infinite VIP (local state).
  - **InstaPrime v8 full mod (beta 2):** applies the prebuilt InstaPrime V8 core and customizes the in-app texts.
  - **Acknowledgment:** credits to Ovila for the telemetry patches.
- **Compatibility:** v435.0.0.37.76 (Mod 7.2 CLONE) and v451.0.0.53.80 (V8)
- **Status:** ✅ Active & Maintained
- **Limitations:** Premium is a local flag. "VIEW BLOCKED PROFILE" is provided by the server; it will not work.
- **Tip:** Don't pay for APK mods — community patches are free.

#### 📷 Instagram Instants — Instants Mod
- **Package:** `com.instagram.moonshot`
- **Functionality:**
  - **Instants Mod (457):** gallery photo/video upload for Instagram Instants 457, with the camera's filters.
  - **Mod Settings:** adds a Mod Settings screen to the Instants settings with toggles for the mod features and privacy options.
- **Compatibility:** v457.0.0.56.73 only (arm64-v8a).
- **Status:** 🧪 **Beta** — errors and bugs are expected.
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 🎥 BuzzCast — Unlock SVIP & Live Room Cleanup
- **Package:** `com.guochao.faceshow`
- **Functionality:**
  - **Unlock SVIP:** forces the SVIP state on the client side (VIP level, VIP flag, expiry and badge), stubs the Google Play purchase flow and disables Unity Ads (including the related ad permissions/activities in the manifest).
  - **Hide live room notice:** removes the "healthy live streaming" message that is posted to the chat every time you enter a live room.
  - **Hide join and follow messages:** hides the "joined" and "followed the streamer" messages in the live chat, the join banner at the top, the automatic "follow me" / "support the streamer" chat messages and the "Follow now +" / "Followed ✓" row.
  - **Hide live room cards:** hides the rotating event/honor wall/daily recharge cards in the corner of live rooms.
  - **Hide live room games:** hides the floating game widgets in live rooms — the "Join" wheel (dish wheel / room games) and the Nautical King pirate-ship card. Room games are not started by the app, so this also applies when you are the broadcaster. The turntable can still be opened manually from the live menu.
  - **Hide floating hearts:** hides the hearts that float up at the bottom right of the live screen, above the gift icon.
  - **Hide fan club popup after follow:** hides the "Fan group / Join the fan club" popup that opens right after you follow a streamer. Opening the fan club by tapping its button still works.
  - **Hide gift tip:** hides the "Send gifts to the broadcaster to help him/her on the top" bubble that pops up above the gift icon in live rooms. The gift button itself is not touched.
  - **Hide go-live tip:** hides the "Go live" bubble that floats above the camera button.
  - **Hide home banner:** hides the promotional banner carousel shown in the middle of the home live list.
  - **Dark mode** *(optional, off by default)*: automatically darkens the app's screens (video, photos and animations are not inverted). Option **Always dark** (on by default) keeps it dark regardless of the phone setting; turn it off to follow the phone's dark mode. Blacks look dark grey, not pure black, and some screens may look off.
  - **Download chat media:** adds a **Download** option to the menu that opens when you press and hold a photo or a video in a chat (next to Reply/Delete). It saves the file to the gallery (DCIM/Camera) using the same routine the app already uses in its photo/video viewers. Photos fall back to the thumbnail if the original has not been downloaded yet; a video has to be loaded once (just open it) before it can be saved.
  - **Disable trackers:** turns off AppsFlyer, Firebase Analytics, Bugly, the Unity Ads startup and the app's own analytics (events it uploads to BuzzCast's servers), and removes the advertising ID permissions.
  - **Block app open reports:** stops the app from reporting every app open and the install channel to BuzzCast's server. **Enabled by default.**
  - **Hide first recharge popups:** hides the first-recharge offer dialogs.
  - **Hide splash promo:** skips the full-screen promotional screen ("Skip N" / GO button) shown when the app opens.
  - **Hide update prompt:** hides the "Update now / Later" pop-up.
  - **Hide rating prompts:** hides the pop-ups that ask you to rate the app.
  - **Remove screenshot restriction:** allows screenshots and screen recording in the app.
  - **Prevent screenshot detection:** stops the app noticing when you take a screenshot or record the screen.
- **Compatibility:** v3.3.02 only (the patches are tied to this exact version — several of them rely on version-specific class names and resource IDs)
- **Status:** ✅ Active & Maintained
- **Limitations:** Only features decided on the device can be unlocked. Gifts and paid content checked by BuzzCast's servers still need a real purchase. *Hide live room games* hides every room game, not only the wheel and the ship. The screenshot patches only change what the app itself does; they do not bypass protections enforced by the system or by other apps.
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 🎨 Picsart — Premium, Ads & Themes
- **Package:** `com.picsart.studio`
- **Functionality:**
  - **Unlock Premium:** forces the local subscription state, unlocking the tools, effects and badges locked behind the subscription.
  - **Remove Ads:** disables the banner, full-screen, native and rewarded ads.
  - **Hide Try PRO button:** removes the "Try PRO" pill from the home toolbar and the create tab.
  - **Enable dark mode:** turns on Picsart's built-in dark theme, with pure black (AMOLED) surfaces. Experimental: it rewrites a lot of the interface, so some screens can look wrong or misbehave.
  - **Skip onboarding and login:** skips the login screen and the first-run onboarding quiz on cold start, opening straight on Home as a guest. You can still log in any time from the Profile tab.
- **Compatibility:** v31.2.6 only (the patches are tied to this exact version)
- **Status:** ✅ Active & Maintained
- **Limitations:** The premium state is simulated locally. Anything validated by Picsart's servers remains unavailable. The signature-check bypass is applied automatically with any of these patches.
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 🗓️ Image & Video Date Fixer — Premium Unlock
- **Package:** `eu.duong.imagedatefixer`
- **Functionality:** Unlocks all premium features locally (lifetime, subscription and premium flags).
- **Compatibility:** v3.10.1 and v3.11.0
- **Status:** ✅ Active & Maintained

#### ✈️ Telegraph (Graph Messenger) — Ads, Privacy & Premium
- **Package:** `ir.ilmili.telegraph`
- **Functionality:**
  - **Remove Telegraph ads:** removes sponsored messages, video ads and the sponsored proxy.
  - **Remove third-party ad SDKs:** blocks ad networks built into the app by other companies.
  - **Remove Telegraph trackers:** stops hidden services from collecting how you use the app and from sending crash/usage reports.
  - **Block Graph servers:** stops the app contacting graphmessenger.com, which sends ads, forced-update warnings and recommended chats.
  - **Unlock Telegraph Premium:** makes the app treat the account as Premium and disables the app's own license/trial system, which also controls ad display.
  - **Keep timed media:** stops photos, videos and voice messages with a timer from self-destructing after you open them.
  - **Anti-delete messages:** keeps messages that other people delete, while your own deletes still work.
  - **Ghost mode:** hides your online status and keeps messages unread until you reply in the chat.
  - **Hide typing indicator:** hides your typing indicator from other users in all chats.
  - **Bypass channel restrictions:** allows opening, viewing and forwarding content from restricted and sensitive channels.
  - **Remove restrictions:** allows copying, forwarding, saving and screenshots in restricted chats and channels.
  - **Anti-screenshot notification:** blocks screenshot notifications from being sent to the other user.
  - **Remove forced update:** removes the blocking dialog shown when Graph marks the installed version as outdated.
  - **Download speed boost:** uses larger download chunks and more parallel connections.
  - **Use normal paste:** lets you paste copied text normally, including formatted text, instead of the app's special paste handling.
  - **Voice to music:** plays voice notes in the full music player with a seek bar and background playback.
- **Compatibility:** v13.4.6.2 only
- **Status:** ✅ Active & Maintained
- **Limitations:** Premium is only simulated on the device. Features checked by Telegram's servers (cloud storage limits, premium stickers, etc.) still need a real subscription. The signature fix is applied automatically with the other patches.
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 📹 iCSee — Ad & Pop-up Removal
- **Package:** `com.xm.csee`
- **Functionality:**
  - **iCSee Remove Ads:** flips the app's own manifest switches for the splash ad and the full-screen ad between screens.
  - **iCSee Remove Pop-ups:** stops the promotion window from being requested and from being drawn on the main screens.
- **Compatibility:** v7.9.5_G only (arm64-v8a; the app is obfuscated, so the patches are pinned to this build)
- **Status:** ✅ Active — not yet tested on a device

#### 📹 Yoosee — Ad & Pop-up Removal
- **Package:** `com.yoosee`
- **Functionality:**
  - **Yoosee Remove Ads:** makes the opening ad, the banners (Settings, device list, web pages) and the rewarded video answer "timed out" through the app's own listener, so every screen behaves as it does when no ad is available. Also stops the ad SDK (and the third-party ad networks it starts) from initializing.
  - **Yoosee Remove Pop-ups:** the promotional notice window the device list opens by itself, the server-fed promo banners and the floating promotion icons are no longer loaded or shown.
- **Compatibility:** v6.47.1 only (64-bit `.xapk`). Patches are made for this exact version.
- **Limitations:** Paid features such as cloud storage are validated by Yoosee's servers, so there is nothing to unlock on the device. Notices that are not promotional (for example service maintenance) may also be hidden by the pop-up patch.
- **Status:** 🧪 New 
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 🌊 Amnis — Torrent Playback & Ads
- **Package:** `com.amnis`
- **Functionality:**
  - **Enable Premium:** marks the "Remove Ads" purchase as owned, blocks every ad (banners, full-screen and rewarded ads) and the ads consent pop-up and keeps torrent playback working after the APK is patched.
- **Compatibility:** v1.0.18 only
- **Status:** 🧪- UNSTABLE ON SOME PLAYERS

#### 🤖 Claude — Account Switcher & Telemetry
- **Package:** `com.anthropic.claude`
- **Functionality:**
  - **Account switcher:** enables the app's built-in account switcher (up to 3 accounts) without signing out.
  - **Block Sentry telemetry:** clears the Sentry DSN at startup, which disables crash, error and performance reporting.
  - **GmsCore support (microG):** lets you sign in with a Google account without Google's own apps, using the free replacement app GmsCore. You must install GmsCore first.
- **Compatibility:** v1.261119.19, v1.261120.19, v1.261209.19 and v1.261211.19
- **Status:** 🧪 New
- **Ban risk:** ⚠️ Account restrictions or bans are possible. The author is not responsible for them.

#### 🧮 CPU-Z — Ads, Premium & Translations
- **Package:** `com.cpuid.cpu_z`
- **Functionality:**
  - **Unlock premium:** marks the "Remove Ads" purchase as owned and hides the purchase button, menu and full-screen ad.
  - **Remove ads:** stops the AdMob SDK from starting and loading the full-screen ads. Requires *Unlock premium*.
  - **Translate interface:** translates the labels the app never translates (Device, System, Battery, Model, Root Access...) and its tabs. Follows the phone language; the option can force one.
  - **Translate settings screens:** also translates the Settings and About screens. Turn this off if patching fails; *Translate interface* keeps working without it.
- **Compatibility:** v1.60 only
- **Status:** 🧪 New

#### 🖼️ Background Eraser — Ad Removal
- **Package:** `com.handycloset.android.eraser`
- **Functionality:** Hides the banner ads on every screen and skips the full-screen ad shown when saving or sharing.
- **Compatibility:** v36.0.0 only (`.apkm` from APKMirror; the app is obfuscated, so the patch is pinned to this build)
- **Limitations:** The app has no Premium or in-app purchases (all tools are already free), so there is nothing to unlock.
- **Status:** 🧪 New

#### 🧩 Glassify — Ads & Pro Unlock
- **Package:** `com.mahmoudzadah.glassifywidgets`
- **Functionality:**
  - **Glassify Remove Ads:** removes the full-screen ads and stops the app from requesting them.
  - **Glassify Unlock Pro:** unlocks all Pro widgets and features without buying a license.
- **Compatibility:** v1.6.1 only
- **Status:** 🧪 New

#### ⬇️ HyperOS Downloader — Premium, Onboarding & License
- **Package:** `en.hyperosdownloader`
- **Functionality:**
  - **Unlock Premium:** unlocks all Pro features, including ad-free use, and neutralizes the license and tamper checks that would otherwise close the app.
  - **Skip onboarding:** skips the first-run setup and its purchase offer.
- **Compatibility:** v6.1.0 only
- **Status:** 🧪 New

#### 🎮 IGAMES+PS2 — Premium & Games Folder
- **Package:** `app.igames.ps2`
- **Functionality:**
  - **Unlock Premium:** enables Premium features, removes ads and shows the subscription screen as purchased. It also keeps the app open after re-signing.
  - **Change games folder:** saves downloaded games to `Download/IGAMESPS2/ISO` and keeps a finished install from going back to "Waiting".
- **Compatibility:** v2.2.0 only
- **Status:** 🧪 New

#### ☁️ MediaFire — Ads, Premium & AMOLED
- **Package:** `com.mediafire.android`
- **Functionality:**
  - **Remove ads:** removes the ads and upgrade pop-ups.
  - **Unlock premium features:** turns on the premium options inside the app.
  - **AMOLED theme:** makes dark mode pure black. Light mode stays the same.
- **Compatibility:** v5.9.18 only
- **Status:** 🧪 New
- **Limitations:** Limits set by your MediaFire account still apply.

#### 🧰 Morphe Manager — Cleaner Home Screen
- **Package:** `app.morphe.manager`
- **Functionality:**
  - **Hide alerts while scrolling:** tucks the home alerts away while you scroll the app list and shows them again at the top.
  - **Hide sources update notice:** hides the "updating sources" and "sources updated" messages on the home screen.
  - **Sources warning button:** adds a warning button next to the bell. 'Patch info not found' messages wait there instead of popping up.
- **Compatibility:** v2.7.1, v2.8.0, v2.10.2 and v2.11.0
- **Status:** 🧪 New

#### 🔎 Photo Search — Ads & Premium
- **Package:** `com.bigqsys.photosearch.searchbyimage2020`
- **Functionality:**
  - **Photo Search Remove Ads:** removes banners, full-screen and app-open ads and stops the app from requesting them.
  - **Photo Search Unlock Premium:** unlocks all Premium features without a subscription and removes the paywalls.
- **Compatibility:** v2.1.50 only
- **Status:** 🧪 New

#### 👁️ Preview for Instagram Feed — Ads & Pro
- **Package:** `io.onelightapps.inpreview`
- **Functionality:**
  - **Remove ads:** removes the banner ads shown in the app.
  - **Unlock Premium:** unlocks all Pro features without a subscription and removes the 12-photo limit of the photo picker.
- **Compatibility:** v2.12.1 only
- **Status:** 🧪 New

#### 🔐 PRIVARY Secure Photo Vault — Premium & Ads
- **Package:** `com.fourchars.privary`
- **Functionality:**
  - **Enable Premium:** unlocks premium features and skips the purchase screen.
  - **Remove ads:** removes all ads from the app.
  - **Google Drive upload:** backs up to Google Drive without Google Play Services by using microG.
- **Compatibility:** v3.3.6 Lancelot only
- **Status:** 🧪 New

#### 🌊 Torrent Stream — Ads & Premium
- **Package:** `com.inceptionapps.torrentstream`
- **Functionality:**
  - **Remove ads:** removes banner, full-screen and rewarded ads.
  - **Unlock premium:** unlocks all premium features and hides premium offers.
- **Compatibility:** v2.0.4 only
- **Status:** 🧪 New

#### 📥 Video Downloader — Ads, Premium & Browser Cleanup
- **Package:** `video.downloader.videodownloader`
- **Functionality:**
  - **Video Downloader Remove Ads:** stops the app from requesting and showing banner ads.
  - **Video Downloader Unlock Premium:** marks the Remove Ads purchase as owned and removes ad-unlock prompts.
  - **Video Downloader Popup blocker:** blocks popups and pop-under redirects in the in-app browser.
  - **Video Downloader Skip splash screen:** opens the app directly to the main screen.
  - **Video Downloader Remove from default browser list:** removes the app from the system browser/default-open chooser for web links.
  - **Video Downloader Disable downloader from download menu:** removes the app from the system "Download file with" chooser.
- **Compatibility:** v2.8.0 only
- **Status:** 🧪 New
- **Note:** the signature/integrity fix is applied automatically with any patch selection.

#### 🗜️ ZArchiver — Themes, Thumbnails & Backup
- **Package:** `ru.zdevs.zarchiver`
- **Functionality:**
  - **Unlock themes:** enables the six built-in themes, including Black (AMOLED), and their accent colors.
  - **AMOLED theme Extended:** makes the Black theme truly black on every screen and defaults it on a fresh install. A theme already picked is kept.
  - **Unlock archive thumbnails:** enables image thumbnails inside archives.
  - **Disable app backup:** stops Android backups (to a computer or the cloud) from copying the app's settings off the device.
- **Compatibility:** v1.0.10 only
- **Status:** 🧪 New

#### ⭐ Sticker.ly — Unlock Plus & Remove Ads
- **Package:** `com.snowcorp.stickerly.android`
- **Functionality:**
  - **Unlock Plus:** makes the app treat you as a Plus subscriber.
  - **Remove Ads:** stops all ads from loading, including video ads and ads shown when the app opens.
  - **Remove Sticker Watermark:** removes the watermark added to saved stickers.
- **Compatibility:** v3.43.1 only, `.apkm` from APKMirror (the patches are tied to this exact version)
- **Status:** Beta — not yet tested on a device.
- **Limitations:** Only features decided on the device can be unlocked; anything checked by Sticker.ly's servers cannot be. To log in with Facebook, uninstall the Facebook app first (the patched app fails its login check).
- **Ban risk:** Account restrictions or bans are possible. The author is not responsible for them.

#### 📺 Snaptube — No Ads, No Tracking
- **Package:** `com.snaptube.premium`
- **Functionality:** Removes all ads (including the "watch an ad to download" prompts), blocks usage and ad tracking, stops background self-wake-ups and hides update pop-ups.
- **Compatibility:** v7.63.0.76330810 only (the patches are tied to this exact version)
- **Status:** 🧪 **Beta** — errors and bugs are expected.
- **Limitations:** This version has no paid plan, so there is no Premium to unlock. Error reports are also turned off.

#### 🎨 Lightroom — Premium Unlock
- **Package:** `com.adobe.lrmobile`
- **Functionality:**
  - **Unlock Premium:** unlocks premium features so paid tools and filters are available for free.
  - **Hide Premium promotions:** hides upsell banners and "go premium" buttons so the app shows only your tools.
  - **Unlock premium (Samsung Store 12.1.02):** same premium unlock for the Samsung Galaxy Store build.
  - **Hide Premium promotions (Samsung Store 12.1.02):** hides upsell banners and "go premium" buttons on the Samsung build.
- **Compatibility:** v12.0.11 and v12.1.02 (Samsung Galaxy Store)
- **Status:** ✅ Active & Maintained
- **Limitations:** The premium state is simulated locally. Anything validated by Adobe's servers remains unavailable. On the 12.0.11 build, the Recommended Presets tab shows "Service unavailable" and generative edits (Remove tool) crash on save because Adobe's server detects the modified app.

#### 🌐 Universal — MicroG Integration
- **Functionality:** Allows an app to work without root by using MicroG instead of Google Play Services.
- **Requirement:** MicroG (`app.revanced.android.gms`) installed on the device.
- **Status:** 🧪 New

#### 🌐 Universal — Bypass Screenshot Restrictions
- **Functionality:** Lets you take screenshots and screen recordings inside apps that normally block them, and stops those apps noticing.
- **Status:** 🧪 New

---

## Requirements

- **Morphe Manager** installed on your device
- **Supported Architecture:** arm64-v8a (primary), others may work but untested
- **Android:** 8.0 and above
- **Original APK:** Google Play, APKMirror or Uptodown, with signer verification

> ⚠️ **Note:** Patches are tested on arm64-v8a architecture. Other architectures (armeabi-v7a, x86, x86_64) may have compatibility issues.

---

## Usage guide

### Building a Patched APK

1. **Prepare your APK:**
   - Download the original APK for the target app
   - Ensure it's the correct architecture (arm64-v8a recommended)

2. **Apply patches in Morphe:**
   - Select the app from the available patches list
   - Choose the version that matches your APK
   - Enable desired patches
   - Configure patch options if available

3. **Generate and Sign:**
   - Click "Build APK"
   - Morphe will sign the patched APK automatically
   - Install the generated APK on your device

### Configuration

Most patches work out-of-the-box with sensible defaults. Some patches may expose configuration options within the app's settings.

---

## Reporting issues

Found a bug or compatibility issue? Help us improve:

1. **Check:** Does the issue persist with the latest patch version?
2. **Gather:** Collect the following information:
   - App version tested
   - Device model and Android version
   - APK source (Google Play, APKMirror or Uptodown)
   - Architecture (arm64-v8a, etc.)
   - **Error logs (required — reports without logs will be ignored and closed)**

3. **Report:** Open an [issue on GitHub](https://github.com/WaggBR/Wagg13Patch_Morphe/issues) with:
   ```
   Title: [App Name] — Brief description of issue

   Details:
   - App Version: X.Y.Z
   - Device: [Model]
   - Android: X
   - APK Source: [Source]
   - Architecture: arm64-v8a

   Logs (required):
   [Paste the Morphe patching log and/or the crash log here]

   Description:
   [Detailed explanation of the issue]
   ```

> ℹ️ Requests for new premium features for any app will be discontinued, as the vast majority depend on the app's servers and cannot be implemented via an update.

---

## Build from source

### Prerequisites

- **Git**
- **JDK 21**
- **Android SDK** (with `ANDROID_HOME` set)
- **GitHub personal access token** with `read:packages` (used by Gradle to download Morphe dependencies from GitHub Packages)

### Setup

1. Clone this repository:
   ```bash
   git clone https://github.com/WaggBR/Wagg13Patch_Morphe.git
   cd Wagg13Patch_Morphe
   ```

2. Set your environment variables:
   ```bash
   export ANDROID_HOME="$HOME/Android/Sdk"
   export GITHUB_ACTOR="your-github-username"
   export GITHUB_TOKEN="your-github-token"
   ```
   Alternatively, put `gpr.user` and `gpr.key` in `~/.gradle/gradle.properties`.
   **Never** put your token in the project's `gradle.properties` — that file is committed.

3. Build the patch bundle:
   ```bash
   ./gradlew buildAndroid
   ```

4. Find the built patch bundle at:
   ```
   patches/build/libs/patches-*.mpp
   ```

5. Load the `.mpp` file in Morphe (Desktop or Manager) like any other patch bundle.

---

## License

This project is licensed under the **GNU General Public License v3.0 (GPLv3)** — see the [LICENSE](LICENSE) file for details.

---

## Disclaimer

- This project is provided **as-is** for educational and research purposes.
- **Use at your own risk. The author is not responsible for account bans, suspensions, restrictions, data loss, or any other consequence of using these patches.**
- Respect the terms of service of the applications being patched.
- This tool should only be used for personal, non-commercial purposes.
- Always download original APKs from Google Play, APKMirror or Uptodown and verify the signer.
- This project is independent and not affiliated with any of the apps patched here or with Morphe. All trademarks are the property of their respective owners.

---

## Contributing

Interested in contributing? We welcome:

- **Bug reports** — **with error logs attached** (see the rules below)
- **New app requests** — only when you already have a working patch (see the rules below)
- **Patch improvements** with clear explanations
- **Documentation** enhancements

Please open an issue or discussion before submitting pull requests for significant changes.

### 🐞 Bug reports: logs are mandatory

> 🚨 **Bug reports without error logs will be ignored and closed.** No logs, no investigation — there is no way to find the cause of a crash or a failed patch without them.

A valid bug report must include:

- The **error log** (required): the patching log from Morphe and, if the app crashes or closes after patching, the Android crash log (for example `adb logcat -b crash`, or the error text from the Android feedback/crash screen)
- App version, device model, Android version, APK source and architecture (see [Reporting Issues](#reporting-issues))

### ➕ New app requests: bring working code

> ℹ️ **New apps are only added if the requester already provides a working patch** (code that has been tested and runs) for that app, ready to be incorporated into this project.

Requests that only name an app, with no working code, will not be accepted. Include the app name, package name, the exact version the code was made for and how you tested it.

---

## Support & feedback

- **Issues:** [GitHub Issues](https://github.com/WaggBR/Wagg13Patch_Morphe/issues)
- **Discussions:** [GitHub Discussions](https://github.com/WaggBR/Wagg13Patch_Morphe/discussions)

For questions about Morphe itself, visit [Morphe's official documentation](https://morphe.software/).

---

## Project statistics

- **Total Patches:** 64 applications (219 patches, including 2 universal patches)
- **Last Updated:** December 2026
- **Status:** Actively maintained
- **Architecture Support:** arm64-v8a (primary)

---

## Acknowledgments

- [Morphe Framework](https://morphe.software/) — The powerful patching engine
- Android community for continuous feedback and support

---

<div align="center">

**Made with care by Wagg13**

Last updated: December 2026

</div>

---

## Support this project

If these patches save you time, consider supporting development:

<div align="center">
  <a href="https://buymeacoffee.com/wagg13" target="_blank">
    <img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" height="50" />
  </a>
</div>

**🪙 Crypto donations:**

| Network           | Address                                        |
| ----------------- | ---------------------------------------------- |
| 🔷 Ethereum (ETH) | `0x17d312Effe6Ba2A208b10D142736636f50D4a02E`   |
| 🟠 Bitcoin (BTC)  | `bc1qwppr0ymjas0q6ww3fw982rx2u8r3yzfg9kwmuu`   |
| 🟣 Solana (SOL)   | `3REozV2tdDgeiCQsUPgg64RSSUGMDhXy6LqBZtZQKKFu` |

> ⚠️ Double-check every character before sending — crypto transfers can't be reversed, and a single wrong character sends funds to an address no one controls.
