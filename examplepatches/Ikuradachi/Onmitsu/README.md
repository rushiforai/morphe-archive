# Onmitsu

Quality-of-life (QoL) patches for the Crunchyroll Android app, for use with Morphe.

## ❓ About

Onmitsu provides client-side **Quality of Life (QoL)** patches for the Crunchyroll Android app, aimed at improving everyday viewing comfort and app efficiency for existing users:

- **Playback & ergonomics:** Player gestures, expanded playback speeds, manual resolution selection, customizable ASS subtitle styling, aspect ratio modes, auto-skip, Picture-in-Picture, screen/orientation lock, and configurable player defaults.
- **Interface cleanup:** Optional hiding of non-essential promotional surfaces, overlays, Cast UI, and recurring prompts.
- **Performance & efficiency:** Reducing idle background wakeups, cold-start overhead, and unused bundled assets.
- **Privacy & user control:** Disabling third-party analytics/telemetry SDKs and supporting user-configured proxy routing.
- **AniList sync (Expert mode only):** Off by default; turn on **Expert mode** in Morphe Manager to select it. Updates your AniList progress when you watch 80% of an episode or mark an episode, season, or series as watched. Connect in **Account > Connected Apps**. Not every episode can be matched; trailers, recaps, and unclear matches are skipped. On an anime page, tap the line under the season name to see which AniList titles it syncs to, pick other titles, or turn sync off for that season.

### AniList privacy

Nothing is sent until you connect an account. After that, the patch sends series titles, episode progress, and your login token to [AniList](https://anilist.co), and AniList IDs to [ani.zip](https://api.ani.zip) to look up episode dates and names. Titles are sent only when you check or change a match, reach 80% of an episode, or mark an episode, season, or series as watched, never just by opening a page. You log in on AniList's own website, so the app never sees your password. The token stays in the app's private storage, outside backups. **Disconnect** deletes it and all saved sync data from your device. To also cancel the login on AniList, remove the app in your AniList account under **Settings > Apps**.

### Scope & non-affiliation

- **No paywall bypass or piracy:** Onmitsu does **not** unlock subscriber-only content, bypass DRM, or enable unauthorized media redistribution. A valid Crunchyroll account and subscription remain required for content access. (Note: the Picture-in-Picture patch overrides Crunchyroll's client-side PiP feature flag, `PictureInPictureManager.isEnabled()`, without unlocking subscriber content or bypassing DRM.)
- **No proprietary files distributed:** This repository contains only open-source patch definitions. No APKs, copyrighted media, keys, or Crunchyroll assets are hosted or distributed here. Users apply patches locally to an official app they obtained themselves.
- **Independent project:** Onmitsu is not affiliated with, endorsed by, or connected to Crunchyroll, LLC (Sony Pictures Entertainment) or the Morphe project. All trademarks belong to their respective owners.

Patch requests and bug reports should relate strictly to Crunchyroll QoL improvements.

### How to use these patches

Click the button below, or manually add this repo URL to Morphe Manager: <https://github.com/Ikuradachi/Onmitsu>

<a href="https://morphe.software/add-source?github=Ikuradachi/Onmitsu">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 🙏 Credits

Thanks to [MeGaNeKoS](https://github.com/MeGaNeKoS) for their work on lightweight, selective SOCKS/HTTP proxy routing architectures, which inspired Onmitsu's configurable proxy requests patch.

Onmitsu was also inspired by Yomiroll, a former extension for Aniyomi. Thanks to its creators and contributors.

## ⚠️ Disclaimer

Onmitsu is provided "as is" solely for personal, non-commercial client customization and Quality of Life improvements. Users are solely responsible for how they use these patches and for complying with applicable laws and Crunchyroll's Terms of Service.

## 📜 License

Onmitsu is licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for naming and branding restrictions.
