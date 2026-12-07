# ⚽ Sofascore Delay Patches

**Tired of being spoiled by Sofascore because your stream is behind?**

This [Morphe](https://morphe.software) patch holds back Sofascore's push notifications (goals, cards, results) and their
text-to-speech announcement for a configurable delay (default: 1 minute). Everything else in the app stays live.

## 📲 Use

Add this repo to Morphe Manager or AutoMorph: `https://github.com/johannes000/sofascore-morphe-patches`

<a href="https://morphe.software/add-source?github=johannes000/sofascore-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="40">
</a>

For an exact delay, allow **Alarms & reminders** for Sofascore (or `adb shell appops set com.sofascore.results SCHEDULE_EXACT_ALARM allow`).
Without it, Android may deliver notifications up to ~45 s later.

## 🩹 Patches

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/johannes000/sofascore-morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Sofascore**](PATCHES.md#sofascore-comsofascoreresults) | 1 | `26.11.23` | [`com.sofascore.results`](https://play.google.com/store/apps/details?id=com.sofascore.results) |
<!-- PATCHES_END -->

## 📜 License

GPLv3, based on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template). See [LICENSE](LICENSE) and [NOTICE](NOTICE).
