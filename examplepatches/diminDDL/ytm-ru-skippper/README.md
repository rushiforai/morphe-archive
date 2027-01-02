# YTM ru Skippper

Do streaming platforms keep failing to distinguish between ruzzian and Ukrainian music? Are you tired of blocking and skipping these tracks manually? 

You're in luck! This repository contains Morphe patches for YouTube Music that instantly skip russian (or any other country) tracks and can show each artist's country as a flag in the now playing screen. 

The patch first checks the title for russian-only letters, if that is inconclusive it looks up each artist's country on [MusicBrainz](https://musicbrainz.org). A track matching the skip list is skipped through the "Next" action, meaning it still sends a signal to Google that you skipped it.

## How to use the patches

Add this repo as a patch source in Morphe Manager: 
tap the button below, or go into **Sources -> + -> Remote** and enter `https://github.com/diminDDL/ytm-ru-skippper`.

<a href="https://morphe.software/add-source?github=diminDDL/ytm-ru-skippper">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Then patch YouTube Music with **Auto-skip russian tracks** enabled, with at least the **MicroG support** official Morphe patch. The rest of the official patches are optional.

- **MicroG support** allows the patched app to be installed alongside the original (for cases when YTM came pre-installed on your device) and signed in through [Morphe MicroG](https://github.com/MorpheApp/morphe-microg/releases/latest), which has to be installed too. It is needed for a normal non-root install. Older Morphe patches called it **GmsCore support** and used MicroG RE.
- It also adds the Morphe settings screen, where **Settings -> Morphe -> Auto-skip** will appear. For a root install without MicroG support, enable any other official patch that has a Morphe setting, such as **Hide ads**. Without Morphe's settings screen the skipper still runs, just with the default settings.

**Supported version:** YouTube Music `9.40.51`, which needs Morphe patches `2.9.0-dev.3` or newer. The patches need to hook into obfuscated app code, so other versions are not supported.

## Settings

Open **Settings -> Morphe -> Auto-skip**.

| Setting | Default | Notes |
| --- | --- | --- |
| Enable auto-skip | on | Master switch for skipping. |
| Show skip toast | on | Names the skipped track and the rule. |
| Show artist flags | off | MusicBrainz country flags after linked artists on Now Playing. Works with auto-skip off. |
| Show lookup status icons | on | With artist flags, shows an icon for artists without a flag, see below. |
| Skip russian titles | on | Titles with ы, э or ъ are skipped immediately. |
| Keep Ukrainian titles | on | Titles with і, ї, є or ґ are kept without a country lookup. |
| Skip by artist country | on | Looks up each credited artist on MusicBrainz. |
| Blocked countries | `RU` | ISO codes, comma-separated. A code also matches its English name, since MusicBrainz sometimes returns an area name. |
| Never skip | empty | Artist names, one per line, case-insensitive exact match. Overrides every other rule. |
| Always skip | empty | Artist names, one per line, skipped regardless of country. |
| Skip delay | 0 s | Plays a matching track this long before skipping (0–60). |
| Country lookup time limit | 15 s | A country result arriving later than this no longer skips the track (3–120). |
| Play tracks you go back to | on | Lets a skipped track play when you go back to it on purpose. |
| Times to go back | 2 | Going back fewer times than this skips the track again (1–10). |
| Remember artists | on | Stores MusicBrainz results on the device. Turning it off deletes them. |
| Prepare my playlists | off | Looks up the artists of your library's playlists in the background, see below. |
| Forget unused artists | 365 days | Each time an artist plays restarts this time (1–3650). |
| Confirm artists again | 180 days | A stored country older than this is still used, but checked with MusicBrainz again in the background (1–3650). |
| Statistics and clearing | | Shows what the cache holds and how far **Prepare my playlists** is, and clears the cache. |

Rules apply in the following order: Never skip -> Always skip -> russian title -> Ukrainian title -> artist country.

**Status icons:** a turning arc is a lookup in progress, a magnifier with a cross is an artist MusicBrainz does not know, a question mark is a known artist without a country, a globe is an area without a flag, and a warning triangle is a failed lookup.

**Going back:** the app does not report how a track was reached, so going back is recognized when the skipped track plays again right after the one that followed it. Times more than 10 minutes apart do not add up, and a track that was allowed keeps playing until the app closes.

**Cache:** results are stored per artist, which also covers every other song by them. Artists without a known country are checked again after 7 days, or sooner if **Confirm artists again** is shorter.

**Statistics and clearing:** shows the stored artists and their top countries, how many lookups the cache answered, and the status, progress and pace of **Prepare my playlists**. The page updates while it is open. **Clear the cache** deletes the stored artists and the statistics, and reads the playlists again if that setting is on. It does not reset the daily limit.

**Prepare my playlists:** every three days, the liked songs and the other playlists in your library are read, up to 2000 songs each. Their artists that are not cached yet are then looked up one every 30 seconds, and at most 150 a day, so a large library takes several days. This only happens on an unmetered connection while the app runs, which includes the times Android wakes it to refresh smart downloads. After you turn it on, it starts with the next request the app makes for your account, so restart the app to start it right away. To read the playlists, the patch reuses the account headers of the app's own requests and sends them only to YouTube.

**Privacy:** for tracks that reach the country check, or when flags are on, the credited artist names are sent to MusicBrainz. With **Prepare my playlists** on, so are the artist names of your playlists. Requests are spaced at least 1.1 seconds apart and retried at most four times with growing pauses, following MusicBrainz's [rate limits](https://musicbrainz.org/doc/MusicBrainz_API/Rate_Limiting).

**Known limitation:** MusicBrainz lookups use the top search result for an artist name, so artists sharing a name with another artist can get the wrong country.

## Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.1.0](https://github.com/diminDDL/ytm-ru-skippper/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**YouTube Music**](PATCHES.md#youtube-music-comgoogleandroidappsyoutubemusic) | 2 | `9.40.51` | [`com.google.android.apps.youtube.music`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music) |
<!-- PATCHES_END -->

## Development

The project follows the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template). Build with JDK 21 and the Android SDK:

```sh
./gradlew :patches:buildAndroid :extensions:skipper:testDebugUnitTest
```

The bundle is written to `patches/build/libs/`. [Morphe setup guide](https://github.com/MorpheApp/morphe-documentation/blob/main/docs/morphe-development/1_setup.md)

`patches/src/main/kotlin/dev/ytmruskippper/patches/` holds the patches, which run at patch time:

- `Patches.kt` defines the two patches.
- `Fingerprints.kt` locates the hooked app code. They avoid obfuscated names, but `NotificationTrack` reads obfuscated members of YouTube Music `9.40.51`, so check those before adding another version.
- `PlaybackHooks.kt` adds the track callbacks: player response, media session metadata and notification track.
- `SettingsScreen.kt` declares Settings → Morphe → Auto-skip as a Morphe add-on preferences file (`morphe_addon_prefs.xml`), which the official Settings patch merges in.
- `Shared.kt` holds the app compatibility and the extension class names.

`extensions/skipper/src/main/java/dev/ytmruskippper/skipper/` holds the code that runs in the app:

- `TrackSkipper` decides whether to skip the current track and sends Next.
- `SkipRules` holds the title, artist list and country rules.
- `MusicBrainz` looks up artist countries, with rate limiting and retries.
- `ArtistCache` stores the results in a local SQLite database, and `CachePolicy` decides when they expire.
- `CachePrefill` looks up the artists of the library's playlists in the background. `PlaylistClient` requests the playlists and `PlaylistParser` reads the responses.
- `StatusPreference` and `ClearCachePreference` make up the statistics page, with the texts from `CacheStatistics` and `PrefillStatus`. `Statistics` keeps the counters. `IconCategory` gives the settings entry its icon.
- `BackTracker` notices when the user goes back to a skipped track.
- `ArtistFlags` adds the flags to the Now Playing artist line, and `StatusIcon` draws the icons for artists without one.
- `NotificationTrack` reads the video ID and artist runs from the app's track model.
- `SkipperSettings` and `MorpheSettings` read the settings. `MorpheSettings` registers them with Morphe's `Setting` classes, which come from `app.morphe:morphe-extensions-library` at compile time and from the official shared extension at runtime.
- `PlaybackProbe` backs **Playback metadata probe**, a debug patch, off by default, that logs track callbacks under the `YtmPlaybackProbe` Logcat tag. The skipper logs under `YtmRuSkipper`.

### Releases

Pushes to `main` run `.github/workflows/release.yml`. Semantic-release picks the version from [conventional commits](https://www.conventionalcommits.org) (`feat:` → minor, `fix:` → patch), builds the `.mpp`, attaches it to a GitHub release and updates `patches-bundle.json`, which Morphe Manager reads. Commits such as `chore:` or `docs:` only verify that the project compiles.

Releases are unsigned unless you add a `MORPHE_SIGNING_KEY` repository secret and commit the matching `morphe-signing.pub`.

### Local testing

`scripts/build-local.sh` builds the bundle and patches a local APK with it, for example `scripts/build-local.sh ~/Downloads/youtube-music-9.40.51.apk`. It expects Morphe Desktop and the official patch bundle at the paths at the top of the script, which can be overridden with environment variables of the same name. By default it also applies the official default patches; set `OFFICIAL=minimal` to apply only MicroG support. Set `CLONE=app.morphe.some.name` to install the result next to an existing patched app.
