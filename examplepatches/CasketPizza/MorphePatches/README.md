# CasketPizza Patches

Start with the original Waze **5.27.0.1 (1030748)** APKM. Apply either or both of the voice and car patches. Open **Customization** in Waze's side menu for shortcuts to the installed controls, or use the original settings pages below.

## Use the system voice for navigation

Open **Settings → Voice & sound** and turn on **System text-to-speech**. Use **Edit announcements and sounds** to preview prompts and choose preset speech, custom text or audio files.

This is a modified version of the [Dutch project’s Waze patch](https://gitlab.com/johninnld/nl-morphe-patches). See [source revision and license](attribution/989f6e3dff1e). Do not enable a second system TTS patch alongside it.

## Override car icon

Open **Settings → Map display → Override car icon**. Choose a UV-mapped OBJ and its PNG texture, turn on **Use custom car**, and adjust **Car size (%)**. Export the model with Z up and the nose pointing toward +Y.

## All moods

**Remember my mood** is on by default with **All moods**. Picking another mood updates the saved choice. Turn it off under **Customization → All moods** to clear the saved choice and let Waze manage your mood. The preference is local to this installation.

## Change app name and icon

In Morphe, choose a bundled launcher design or select **Custom launcher PNG** to override it. Use a square PNG (432 × 432 recommended, up to 2048 × 2048 and 8 MiB). Keep important details in the center 60% for adaptive masks. Transparent areas use a white adaptive background. Repatch to change the launcher icon.

Build with `gradlew.bat :patches:buildAndroid` and load the `.mpp` from `patches/build/libs` in Morphe Manager.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.4.0](https://github.com/CasketPizza/MorphePatches/releases/tag/v1.4.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**173 patches** across **12 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**AliExpress**](PATCHES.md#aliexpress-comalibabaaliexpresshd) | 10 | `8.180.0`, `8.180.1` | [`com.alibaba.aliexpresshd`](https://play.google.com/store/apps/details?id=com.alibaba.aliexpresshd) |
| 2 | [**Deezer**](PATCHES.md#deezer-deezerandroidapp) | 13 | `9.0.27.3` | [`deezer.android.app`](https://play.google.com/store/apps/details?id=deezer.android.app) |
| 3 | [**EasyPark**](PATCHES.md#easypark-neteasyparkandroid) | 1 | `26.40.1` | [`net.easypark.android`](https://play.google.com/store/apps/details?id=net.easypark.android) |
| 4 | [**EasyPark NL**](PATCHES.md#easypark-nl-comparkmobile) | 1 | `26.42.4` | [`com.parkmobile`](https://play.google.com/store/apps/details?id=com.parkmobile) |
| 5 | [**Gboard**](PATCHES.md#gboard-comgoogleandroidinputmethodlatin) | 40 | `18.8.0.1022711984-beta-arm64-v8a`, `18.8.0.1022711984-beta-armeabi-v7a` | [`com.google.android.inputmethod.latin`](https://play.google.com/store/apps/details?id=com.google.android.inputmethod.latin) |
| 6 | [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 33 | `26.44.06.1006895251`, `26.47.00.1022347503` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 7 | [**Home Assistant**](PATCHES.md#home-assistant-iohomeassistantcompanionandroid) | 2 | `2026.10.1-full` | [`io.homeassistant.companion.android`](https://play.google.com/store/apps/details?id=io.homeassistant.companion.android) |
| 8 | [**Reolink**](PATCHES.md#reolink-commcureolink) | 6 | `4.64.3.20261023` | [`com.mcu.reolink`](https://play.google.com/store/apps/details?id=com.mcu.reolink) |
| 9 | [**SoundCloud**](PATCHES.md#soundcloud-comsoundcloudandroid) | 5 | `2026.11.02-release` | [`com.soundcloud.android`](https://play.google.com/store/apps/details?id=com.soundcloud.android) |
| 10 | [**Spotify**](PATCHES.md#spotify-comspotifymusic) | 19 | `9.1.94.1929` | [`com.spotify.music`](https://play.google.com/store/apps/details?id=com.spotify.music) |
| 11 | [**Tuya Smart Life**](PATCHES.md#tuya-smart-life-comtuyasmart) | 1 | `7.12.6` | [`com.tuya.smart`](https://play.google.com/store/apps/details?id=com.tuya.smart) |
| 12 | [**Waze**](PATCHES.md#waze-comwaze) | 42 | `5.26.90.901`, `5.27.0.1` | [`com.waze`](https://play.google.com/store/apps/details?id=com.waze) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

UserXYZ Patches are licensed under the [GNU General Public License v3.0](LICENSE)
