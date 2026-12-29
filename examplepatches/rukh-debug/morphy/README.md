# Morphy

Personal Morphe patches repository for **Waze** (`com.waze`), **YouTube Music** (`com.google.android.apps.youtube.music`), and future custom Android app patches.

> **Upstream Credit:** The original Waze patches in this repository are based on **[Forsigh/waze-patches](https://github.com/Forsigh/waze-patches)** (GPLv3) by **Forsigh**, along with upstream contributions from **Loupric**, **pomee4**, **bearinmindcat**, and **MorpheApp**. See [Credits](#credits) and [CREDITS.md](CREDITS.md) for full per-patch attribution.

## Add to Morphe

**One tap** (open on the phone that runs Morphe Manager):
[**Add to Morphe**](https://morphe.software/add-source?github=rukh-debug/morphy)

**Manually:** Morphe Manager -> patch sources **+** -> **Remote** -> paste
`https://github.com/rukh-debug/morphy`

> GPLv3. Not affiliated with Waze or Google.

## Patches

<!-- PATCHES_START EXPANDED -->
> **[v1.0.2](https://github.com/rukh-debug/morphy/releases/tag/v1.0.2)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;16 patches total
<details open>
<summary>📦 Waze&nbsp;&nbsp;•&nbsp;&nbsp;15 patches</summary>
<br>

**🎯 Supported versions:**

| 5.29.0.0 | 5.28.4.900 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| **Any audio app as a Waze audio partner** | Adds a music app of your choice to Waze's audio player, even though it does not ship Waze's SDK. It only needs a media browser service, like Android Auto. | • Audio app package name<br>• Audio app name |
| **Auto zoom** | Keeps your auto-zoom choice from being reset. | • Auto-zoom mode |
| **Brief voice guidance** | Shorter spoken directions. |  |
| **Cameras & hazards** | Shows every camera and road hazard, with switches for the extra kinds. | • Average-speed zones<br>• Camera chime below the limit<br>• The other camera types<br>• Crosswalk hazards |
| **Car trip screen text** | Adds arrival time and time left to the car trip bar. |  |
| **Enable police & enforcement alerts** | Turns police and enforcement alerts on. |  |
| **Lane guidance** | Shows lane guidance, including straight-ahead hints. |  |
| **Live drive sharing** | Adds the hidden share-your-drive link. |  |
| **Remove ads** | Removes ads. | • Block beacon popups |
| **Save current spot on Android Auto** | Adds a one-tap star button on the Android Auto map to bookmark your current location and street address straight into Waze Saved Places while driving. | • Bookmark name prefix<br>• If all 4 map slots are used |
| **Speed limits** | Sign always shown, limit-drop warnings, reporting and sign style. | • Sign always shown<br>• Limit-drop warnings<br>• Report the speed limit<br>• Sign style |
| **Speedometer & limit sign** | Size of the speedometer and limit sign, and keeps them on screen. | • Always show speedometer<br>• Speedometer size<br>• Speed limit sign size |
| **Traffic meter** | Shows the traffic meter on the car screen. |  |
| **YouTube Music as a Waze audio partner** | Lets Morphe YouTube Music and stock YouTube Music play through Waze's audio player. |  |
| **rukhOS Car DJ car-screen alerts** | Shows passenger access approval requests directly inside Waze on Android Auto using Waze's native two-button countdown Alert card (Cancel by default on timeout). | • Allowed companion package<br>• Optional bridge token |

</details>

<details open>
<summary>📦 YouTube Music&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 9.35.54 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| **rukhOS Car DJ queue bridge** | Allows rukhOS to insert passenger tracks at the front of YouTube Music's live queue in FIFO order, remove passenger tracks, and read live Now Playing + Up Next snapshots via local IPC. | • Allowed companion package<br>• Optional bridge token |

</details>

<!-- PATCHES_END -->

## Building locally

- `./gradlew buildAndroid` -> builds `patches/build/libs/patches-*.mpp`
- `./gradlew clean generatePatchesList` -> rebuilds the bundle and updates `patches-list.json`

## License

[GNU General Public License v3.0](LICENSE).

## Credits

Huge credit and thanks to the original authors whose GPLv3 work made the Waze patches in this bundle possible:

- **Original Waze patches**: **[Forsigh/waze-patches](https://github.com/Forsigh/waze-patches)** (GPLv3) by **Forsigh** — original author of the Waze config override engine (`ConfigOverridesPatch`, `ConfigOps`, `SdkPartner529`) and the upstream Waze patches curated here (*Auto zoom*, *Brief voice guidance*, *Cameras & hazards*, *Car trip screen text*, *Enable police & enforcement alerts*, *Lane guidance*, *Live drive sharing*, *Remove ads*, *Speed limits*, *Speedometer & limit sign*, *Traffic meter*, *Any audio app as a Waze audio partner*, and *YouTube Music as a Waze audio partner*).
- **YouTube Music as a Waze audio partner**: ported from **[Loupric/morphe-waze-music-patch](https://github.com/Loupric/morphe-waze-music-patch)** (GPLv3) by **Loupric**.
- **Any audio app as a Waze audio partner**: technique by **pomee4** (**[pomee4/waze-audio-patches](https://github.com/pomee4/waze-audio-patches)**).
- **Speed-limit sign style, limit reporting & extra ad/alert keys**: ported from **[bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches)** (GPLv3) by **bearinmindcat**.
- **Morphe patcher framework & YouTube Music queue architecture**: **[MorpheApp/morphe-patches](https://github.com/MorpheApp/morphe-patches)** (GPLv3, see [NOTICE](NOTICE)).

Full per-file provenance and commit details live in [CREDITS.md](CREDITS.md).
