# Oto Music Patches

Fourteen individually selectable patches for Oto Music `com.piyush.music`, version `5.1.8`, version code `280050108`. All patches are off by default. The build produces `build/libs/oto-patches-1.2.12.mpp`.

## Add to Morphe Manager

<a href="https://morphe.software/add-source?github=SimpleDevPerson/oto-patches&amp;name=Oto%20Music%20Patches&amp;app=com.piyush.music">
  <img src="docs/images/add-to-morphe.svg" alt="Add Oto Music Patches to Morphe Manager" height="48">
</a>

On Android, tap **Add to Morphe** and confirm that you want to add the source. You can also enter `https://github.com/SimpleDevPerson/oto-patches` under **Sources → + → Remote**. [Morphe patch source guide](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md)

To import a downloaded bundle, select it under **Sources → + → Local**. [Download the `.mpp` bundle](https://github.com/SimpleDevPerson/oto-patches/releases/latest)

## Available patches

The table shows English descriptions alongside the Italian patch names displayed by Morphe. Some controls added by the patches and the screenshots also use Italian labels.

| Patch | Description | Screenshot |
| --- | --- | :---: |
| Priority queue (`Coda prioritaria`) | Playing a track from **Songs** starts a queue with related genres first in **Autoplay**. **Queue** shows the history, the current track, and pending manual additions. **Add to queue** appends to the manual queue. **Play next** inserts at the front. In the Autoplay overflow menu, **Add to queue** moves only the selected track. **Add to queue through this track** (`Aggiungi alla coda fino a qui`) also moves all earlier tracks in that section. The current track keeps playing in both cases. | <a href="docs/images/queue.png"><img src="docs/images/queue.png" alt="Manual queue and Autoplay sections in Oto" width="125"></a> <a href="docs/images/queue-menu.png"><img src="docs/images/queue-menu.png" alt="Add to queue and Add to queue through this track in the overflow menu" width="125"></a> |
| Last.fm scrobbling (`Scrobbling Last.fm`) | Adds a **Last.fm** page in the **LAST.FM** category above **REPLAYGAIN** in **Audio** settings. For local tracks longer than 30 seconds, it uses the track metadata and scrobbles after half the track or four minutes of actual playback, whichever comes first. | <a href="docs/images/lastfm.png"><img src="docs/images/lastfm.png" alt="Last.fm account and scrobbling settings" width="170"></a> |
| Missing album tracks (`Brani mancanti negli album`) | Fills out album track lists with dimmed rows for missing local files. Singles in the library with matching titles and artists are playable from their album positions. | — |
| Phone Link cover art (`Copertine per Collegamento al telefono`) | Publishes cover art already loaded by Oto through the local media session and playback notification. | — |
| Floating navigation bar (`Barra di navigazione fluttuante`) | Adds three layouts with previews for the bottom bar and mini player, selectable in **Themes & colors**. | <a href="docs/images/floating-navigation.png"><img src="docs/images/floating-navigation.png" alt="Floating mini player and navigation bar in the library" width="170"></a> |
| Glow theme customization (`Personalizzazione tema Glow`) | Adds switches in **Now playing** for the Material You wavy progress bar and rounded Glow player icons. | <a href="docs/images/glow.png"><img src="docs/images/glow.png" alt="Glow theme with a wavy progress bar" width="170"></a> |
| Queue gestures (`Gesti per la coda`) | Swipe left to queue a track. Swipe right to add it to a playlist or remove it from the open playlist. | <a href="docs/images/swipe.png"><img src="docs/images/swipe.png" alt="Green feedback while swiping a track in the library" width="170"></a> |
| Track sources and Canvas (`Fonti dei brani e Canvas`) | Finds Spotify Canvas clips through Aura Music and plays them muted in **Now playing**. Also supports local clips. | <a href="docs/images/canvas-settings.png"><img src="docs/images/canvas-settings.png" alt="Canvas provider and local clip settings" width="170"></a> |
| Online search and streaming (`Ricerca e streaming online`) | Adds a **YouTube Music** section below local search results. Streams results in Oto's player. | — |
| Lyrics sources (`Fonti dei testi`) | Adds 14 lyrics sources you can enable and reorder, with word-by-word timing where available. | <a href="docs/images/lyrics-sources.png"><img src="docs/images/lyrics-sources.png" alt="Lyrics sources with reorder handles and word-by-word badges" width="170"></a> |
| Paused playback notification (`Notifica di riproduzione in pausa`) | Keeps the playback service available to the notification's **Play** button when you dismiss Oto from Recents with a track paused. | — |
| Custom app icon (`Icona app personalizzata`) | Imports an adaptive icon made in Morphe Manager and uses it in the launcher. | — |
| ReplayGain tags (`Tag ReplayGain`) | Shows existing track and album tags and writes missing track gain and peak to selected files individually or in bulk. | — |
| ABX test and compression (`Test ABX e compressione`) | Compares a local track with an AAC copy in a blind test, shows the space savings, and exports smaller copies. | — |

## Custom app icon

1. In Morphe Manager, open YouTube Music's **Custom branding** options and select **Create adaptive icon**. Choose an image, adjust the background and position, and save it. The editor works without patching YouTube Music.
2. Select the Oto APKM and enable **Icona app personalizzata** in Expert mode. Set **Icon folder** (`Cartella dell’icona`) to the exported folder containing the `mipmap-*` subfolders.
3. Apply the patch and install Oto. The launcher uses Android's adaptive icon mask and the monochrome layer for themed icons if the export includes one.

On desktop, use the same bundle with `-e 'Icona app personalizzata' -O "customIcon=$iconDir"`, where `$iconDir` is the exported folder. [Morphe icon editor guide](https://github.com/MorpheApp/morphe-manager/blob/main/docs/custom-app-icon.md)

## Build

The project uses the official Morphe template at commit `4373175558b018152dc68025bfde0f9fa3f63da5`, including its Gradle wrapper and source and extension layout. The build calls the public patcher APIs in the official Morphe Desktop JAR, so you can build without a GitHub Packages token. [Morphe template](https://github.com/MorpheApp/morphe-patches-template/tree/4373175558b018152dc68025bfde0f9fa3f63da5)

| Tool | Version |
| --- | --- |
| JDK | OpenJDK 25.0.1 |
| Gradle wrapper | 9.7.1 with the SHA-256 checksum pinned in the wrapper |
| Kotlin compiler | 2.4.0, bundled with Gradle 9.7.1 |
| Android SDK | Platform 36 and Build Tools 36.0.0 |
| Morphe Desktop / Patcher | 2.6.3 / 2.8.2 |
| Analysis tools | JADX and baksmali from JADX 1.5.7, and `aapt2` from Build Tools 36.0.0 |

Run these commands from the project root in PowerShell with Android Platform 36 and Build Tools 36.0.0 installed. Set `ANDROID_HOME` to your Android SDK folder.

```powershell
$sdk = $env:ANDROID_SDK_ROOT
if (-not $sdk) { $sdk = $env:ANDROID_HOME }
if (-not $sdk) { throw 'Set ANDROID_HOME to the Android SDK path.' }
$work = Join-Path $env:TEMP 'oto-morphe-build'
New-Item -ItemType Directory -Force $work | Out-Null
$cli = Join-Path $work 'morphe.jar'
Invoke-WebRequest 'https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar' -OutFile $cli
.\gradlew.bat "-PandroidSdk=$sdk" "-PmorpheDesktop=$cli" clean build
```

The `build` task runs the tests and creates the MPP with the JVM classes, patch DEX, and MPE extensions. To run only the tests, use `.\gradlew.bat "-PandroidSdk=$sdk" test`. The build verifies the SHA-256 checksum of the Morphe Desktop JAR. If you omit `-PmorpheDesktop`, the `morpheTools` task downloads and verifies the same JAR in `build/tools`. [Morphe Desktop v2.6.3](https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.6.3)

If your profile's Gradle cache is read-only, set `$env:GRADLE_USER_HOME = Join-Path $work 'gradle-home'` before running the wrapper.

## Applying patches

Morphe Desktop 2.6.3 accepts the APKM, merges its 36 modules, and generates a signed APK with libraries for all four ABIs. The commands below use the full APKM for each test. The extracted `base.apk` is used for analysis. Pass the Italian patch names exactly as shown in the commands. [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop/tree/v2.6.3)

```powershell
$apkm = (Resolve-Path -LiteralPath (Read-Host 'Path to the Oto Music 5.1.8 APKM')).Path
$mpp = (Resolve-Path .\build\libs\oto-patches-1.2.12.mpp).Path
java -jar $cli list-patches --patches $mpp --with-versions --with-packages
$verify = @('--exclusive', '--validate', "--verify-with-sdk=$sdk", '-p', $mpp)
java -jar $cli patch @verify -e 'Coda prioritaria' -o "$work\queue.apk" -r "$work\queue.json" $apkm
java -jar $cli patch @verify -e 'Scrobbling Last.fm' -o "$work\lastfm.apk" -r "$work\lastfm.json" $apkm
java -jar $cli patch @verify -e 'Brani mancanti negli album' -o "$work\album.apk" -r "$work\album.json" $apkm
java -jar $cli patch @verify -e 'Copertine per Collegamento al telefono' -o "$work\artwork.apk" -r "$work\artwork.json" $apkm
java -jar $cli patch @verify -e 'Barra di navigazione fluttuante' -o "$work\navigation.apk" -r "$work\navigation.json" $apkm
java -jar $cli patch @verify -e 'Personalizzazione tema Glow' -o "$work\glow.apk" -r "$work\glow.json" $apkm
java -jar $cli patch @verify -e 'Gesti per la coda' -o "$work\swipe.apk" -r "$work\swipe.json" $apkm
java -jar $cli patch @verify -e 'Fonti dei brani e Canvas' -o "$work\sources.apk" -r "$work\sources.json" $apkm
java -jar $cli patch @verify -e 'Ricerca e streaming online' -o "$work\online.apk" -r "$work\online.json" $apkm
java -jar $cli patch @verify -e 'Fonti dei testi' -o "$work\lyrics.apk" -r "$work\lyrics.json" $apkm
java -jar $cli patch @verify -e 'Notifica di riproduzione in pausa' -o "$work\notification.apk" -r "$work\notification.json" $apkm
java -jar $cli patch @verify -e 'Tag ReplayGain' -o "$work\replaygain.apk" -r "$work\replaygain.json" $apkm
java -jar $cli patch @verify -e 'Test ABX e compressione' -o "$work\abx.apk" -r "$work\abx.json" $apkm
java -jar $cli patch @verify -e 'Tag ReplayGain' -e 'Test ABX e compressione' -o "$work\audio-tools.apk" -r "$work\audio-tools.json" $apkm
java -jar $cli patch @verify -e 'Coda prioritaria' -e 'Scrobbling Last.fm' -e 'Brani mancanti negli album' -e 'Copertine per Collegamento al telefono' -e 'Barra di navigazione fluttuante' -e 'Personalizzazione tema Glow' -e 'Gesti per la coda' -e 'Fonti dei brani e Canvas' -e 'Ricerca e streaming online' -e 'Fonti dei testi' -e 'Notifica di riproduzione in pausa' -e 'Tag ReplayGain' -e 'Test ABX e compressione' -o "$work\all.apk" -r "$work\all.json" $apkm
```

The output and test signing files are in the temporary folder. Use an emulator or a test device separate from the profile containing your Oto data. Check the target serial with `adb devices -l`, then install with `adb -s SERIAL_TEST install "$work\all.apk"`. These commands build an app with package name `com.piyush.music`.

## Audio tools

Find both entries under **Settings → Playback → Audio → Audio tools** (`Strumenti audio`). Morphe lets you enable either patch independently.

- **ReplayGain tags** reads the track and album gain and peak values through Oto's TagLib. Select multiple files or a folder to inspect them, then tap a track or **Add missing tags** to confirm the write. The patch measures mono and stereo files with Android's audio decoder. It uses integrated BS.1770 loudness at a −18 LUFS reference and stores the track's sample peak. It preserves pre-existing ReplayGain values and does not calculate album gain. When a provider supports in-place writing, it verifies the staged tags before updating the selected file. If a failed write cannot be undone, the screen offers the original file as a recovery export. [ReplayGain specification](https://wiki.hydrogenaudio.org/index.php?title=ReplayGain_2.0_specification)
- **ABX test and compression** generates an AAC-LC M4A at 96 to 320 kbps using Android's codecs. The test plays A and B from the same position and randomly assigns X for each trial. After answering, you see whether you were right and which sample X was. The final screen shows the score and chance probability. You can compare the actual file sizes and export the smaller copy through Android's file picker. Your original stays in place. The patch copies common tags and artwork when TagLib and the target container support them. [Android media formats](https://developer.android.com/media/platform/supported-formats)

To try the patches on Android, copy a few tagged and untagged FLAC, MP3 or M4A files into a test folder. Check the four ReplayGain values before and after a batch and scan the folder again to confirm the new values. For ABX, select a lossless file, prepare a 128 kbps copy, listen to A, B and X at the same position, and finish the selected number of trials. Export the compressed copy and open it in the library to verify playback and metadata.

During a folder scan, ReplayGain first shows how many folders and audio files it has found. During tag reading, it shows the current file, a progress bar, and the number of files processed. **Stop** keeps the results already read.

**Scan Oto library** uses the indexed local tracks from Oto's active folders. ReplayGain saves the latest results on the device and restores them when you reopen the page. Android can request permission before changing tags on library tracks. The ABX track picker searches the same Oto library by title, artist or album.

## Lyrics sources

Open **Settings → Now playing → Lyrics sources** (`Fonti dei testi`). Enable the sources you want and drag the handles to set their priority. The order is saved when you release a row. The **Word by word** badge (`Parola per parola`) marks providers with that timing support. The initial order is Apple Music, lrc.red, Zarz-LRC, LyricsPlus, and LRCLIB. You can also enable NetEase, Musixmatch, QQ Music, Spotify, Deezer, YouTube, KuGou, Genius, and BetterLyrics. [Mornye lyrics settings](https://github.com/mornyeapp/Mornye/blob/a5ee06b/lib/screens/settings/lyrics_provider_priority_page.dart)

Open a track's lyrics editor and use **Search lyrics**. Oto queries the active sources in order, uses the first available result, and shows its source. You can review the lyrics before saving them. When a source provides word timing, the patch keeps it in TTML for Oto's player. To test the order, import lyrics with one provider enabled, repeat with another provider, then reopen settings to check that your changes were saved.

Search sends the track title and artist to the selected services, along with album and duration where supported. Spotify, Deezer, and Musixmatch depend on availability from the corresponding source on the LyricsPlus servers. BetterLyrics returns tracks available in its public cache. YouTube Music can restrict lyrics by track, region, and access. [LyricsPlus API](https://github.com/ibratabian17/LyricsPlus/) · [BetterLyrics](https://betterlyrics.org/)

## Online search and streaming

Open **Search in library** and search for a title or artist. Under **All** and **Songs**, **YouTube Music** results appear below local matches. Use **Add to queue** or **Play next** to queue results alongside local tracks. The queue marks these tracks with a **YouTube Music** tag. Oto resolves the online tracks again when restoring the queue and streams their audio using HTTPS range requests.

With **Priority queue** enabled, tapping a YouTube Music result plays it in the existing queue and preserves Autoplay. If the queue has no sections yet, the selected track goes into **Queue** and the remaining results go into **Autoplay**.

The section only shows results YouTube Music catalogs as audio tracks. Oto requests 768 × 768 square cover art where supported and keeps the original thumbnail as a fallback. Streaming buffers ahead and resolves the next track's URL in advance. The player's information line shows the stream's format, bitrate, and sample rate when available. The **Lyrics** section uses LRCLIB for online tracks. It matches recordings by title, artist, and duration, and shows synchronized lyrics when available. [LRCLIB API](https://lrclib.net/docs)

The build includes NewPipe Extractor v0.26.5 and its dependencies with pinned versions and checksums. The JavaScript resolver uses Rhino 1.7.15 on Android. Gradle downloads the artifacts through `onlineTools` on the first build. Subsequent builds can use `--offline`. [NewPipe Extractor v0.26.5](https://github.com/TeamNewPipe/NewPipeExtractor/releases/tag/v0.26.5)

## Track sources and Canvas

Open **Settings → Now playing → Configure Canvas** (`Configura Canvas`) to see the selected provider and options for the current track. Use **Track Spotify link** to pick the exact version for the Canvas lookup. [Obsidian Music](https://github.com/Varun7009/Obsidian-Music)

Canvas is initially off. A film icon appears at the lower right of the cover when Oto finds a clip. Tap it to show the video or return to the cover. The selection applies to subsequent tracks during the same session. Oto shows the cover on tracks without a clip and resumes showing Canvas when it finds another clip. [Font Awesome Free 6.7.2 film icon](https://github.com/FortAwesome/Font-Awesome/blob/6.7.2/svgs/solid/film.svg)

**Settings → Now playing → Canvas as background** is on by default. The video fills the screen behind the artwork and controls. When the track changes, the outgoing video fades into Oto's background and the next video fades in when ready. The button on the cover controls whether the video is visible.

**Dark gradient behind controls**, in the same section, adds a gradient behind the buttons and progress bar while a Canvas is visible. It is off by default and works with full-screen and cover art videos.

For local tracks, go to **Settings → Now playing → Configure Canvas → Choose clip** to associate an MP4 using Android's file picker. The patch also looks for `track-name.canvas.mp4` beside the audio file when Android grants access to the folder. The video is muted, loops, and follows playback and cover transitions.

Aura Music is selected by default. It looks up videos by title, artist, album, and duration, or by Spotify ID if you have associated a link. Oto gives local clips priority and temporarily caches downloaded Canvas clips. **Configure Canvas** also offers **Local clips only** and a custom HTTPS provider. [Aura Music Canvas Server](https://github.com/TeamAuraMusic/AuraMusicCanvasServer)

To query Spotify directly, select **Configure Canvas → Canvas source → Spotify**. Enter the Web Player access token and client token in their respective fields. Oto encrypts them on the device with Android Keystore and sends them only to Spotify. When they expire, replace them in **Configure Spotify tokens**. A manually associated Spotify link uses the exact track. Without a link, Oto searches by title, artist, and duration. [Reference implementation](https://github.com/MorpheApp/morphe-patches/tree/v2.6.0/extensions/music/src/main/java/app/morphe/extension/music/patches/animatedartwork)

If you select **Custom HTTPS provider** in **Canvas source**, set its URL under **Provider address**. The provider receives a `trackId` resolved from the track's Spotify link or MusicBrainz. It must return `data.canvasesList` with a matching `trackUri` and an HTTPS `canvasUrl` on `canvaz.scdn.co` or `canvaz-ak.scdn.co`. [Canvas response schema](https://github.com/Paxsenix0/Spotify-Canvas-API/blob/main/README.md)

To test, open **Now playing** for a track with a Canvas, such as SZA's *Kill Bill*, and tap the film icon. Check pause, resume, switching to a track without Canvas, and returning to one with a clip. Associate an MP4 with a track to verify that the local clip takes precedence.

## Glow theme customization

In **Settings → Now playing → Glow theme customization**, **Wavy progress bar** animates only the section to the left of the thumb during playback. The waves rise gradually when playback starts and flatten when you pause. The section to the right stays straight. The switch is on after the first launch of version 1.1.1 and can be turned off at any time. **Rounded icons** updates Previous, Next, Shuffle, Repeat, and Favorite. Both options apply to the Glow theme.

The artwork slide animation follows the selected track during rapid **Previous** and **Next** presses.

Shuffle, Repeat, and Heart use the original SVG paths from Font Awesome Free 6.7.2. Previous and Next use the original Step Backward icon, mirrored for Next. The icons are distributed under CC BY 4.0. [Font Awesome Free source and attribution](https://github.com/FortAwesome/Font-Awesome)

## Floating navigation bar

Open **Settings → Themes & colors → Navigation bar and player** (`Barra di navigazione e player`), below **Custom palette**. The **Layout** selector saves your choice on the device.

- **Floating bar** is the default patch layout. It puts the navigation icons inside a pill and uses Oto's standard mini player.
- **Material 3 Expressive** uses Oto's original navigation bar and mini player.
- **Floating bar and player** adds a second pill above the navigation bar for the mini player controls and uses circular artwork.

**Mini player glow** animates two gradients derived from the current artwork. The colors crossfade between tracks. In the **Floating bar** layout, the glow extends behind the navigation bar. The mini player returns to its standard background for tracks without artwork.

**Frosted navigation bar**, immediately below the glow switch, adds fine grain to the floating bar. On Android 12 and later, it blurs the content behind the pill. In the **Floating bar** layout, the blur includes Oto's mini player from launch. On earlier Android versions, the bar uses grain and transparency.

Open the main screen and switch between the bottom tabs. The pill uses native tab icons and highlights the active tab with a neutral indicator. Tap and long-press feedback matches the shape and size of that indicator. TalkBack still reads the tab names. Try light and dark themes, gesture and three-button navigation, then expand and collapse the player to check the transition.

## Phone Link cover art

Play a local track with cover art on Android and open the media controls in **Phone Link** on Windows. Switch to a track from a different album and then to a track without artwork to check that the cover updates and clears. The patch publishes media session bitmaps and a URI for artwork at the resolution loaded by Oto. The notification uses the same URI when available and requests 768-pixel artwork from Glide for its bitmap path. The provider grants Link to Windows and Android System UI temporary access to the current cover only. [Android MediaMetadata](https://developer.android.com/reference/android/media/MediaMetadata)

## Missing album tracks

Open **Albums** and select a local album with some tracks already indexed. The patch reads the track list from the `album.getInfo` response that Oto already requests for album details. If the response lacks a track list, it looks up the release in MusicBrainz, which Oto uses for tags. Keep **Automatically download metadata** enabled in **Settings → Images**. The patch works independently of **Last.fm scrobbling**. [Last.fm API](https://www.last.fm/it/api/show/album.getInfo) · [MusicBrainz API](https://musicbrainz.org/doc/MusicBrainz_API)

To test, keep the first and last tracks under the album's name. Keep a middle track under its single release name, with matching title and artist. Leave another middle track missing. The single should be playable in its album position, and the missing track should appear dimmed and labeled **Unavailable**. **Play** and **Shuffle** include the single and skip the dimmed rows. Matching normalizes capitalization, spacing, and Unicode. When multiple files share the same credits, the patch prefers the duration closest to the catalog entry.

Dimmed rows use Oto's native track layout. The first lookup starts as soon as the album opens. The patch recognizes variants in credit separators, such as a comma in place of “feat.” For tracks already assigned to the album, it can also match by title, disc, and track number if a local file omits a featured artist. After the first load, Oto Music Patch can reopen the track list offline and after a restart. The cache keeps up to 64 albums for 30 days.

In **Settings → Images → Open unavailable tracks** (`Apri brani non disponibili`), choose **Ask every time**, **Spotify**, **Deezer**, **Qobuz**, **TIDAL**, or **SpotiFLAC**. Tapping a dimmed row searches for the title and artist on the selected service. Oto opens the service's app when it can handle the search and uses a web link otherwise. For SpotiFLAC or Mornye, it opens the installed app and copies the query for you to paste into search.

## Priority queue

Tap a track in the local library's **Songs** tab. The selected track starts in **Queue** and the remaining tracks appear in **Autoplay**. Tracks that share at least one genre tag come first. Both groups are shuffled. A track with no genre starts an entirely shuffled sequence. When playback finishes, Oto plays any pending manual additions first. Once those run out, the next Autoplay track moves into **Queue** as it starts.

Queue entries use `QueueSong` occurrences. Oto's native playback timeline holds the history, manual queue, and shuffled continuation. The queue screen, service, and system controls share that timeline. The native cursor and consumed occurrences determine what is still pending. The service identifies the preloaded occurrence and rechecks the selection at handoff for MediaPlayer, FFmpeg gapless playback, and crossfade. Manual additions leave the preloaded shuffle track available for later.

Opening the panel during a priority session shows **Queue** first. Previously played tracks stay in that section when navigating back. The section boundary is saved with the queue and resets when a new shuffle sequence starts. Oto's jump-to-current button still goes to the active row. **Queue** and **Autoplay** both use Roboto Flex at 26 sp with a 1 dp divider below each heading. The layout hides the centered queue title and keeps the drag handle.

Tapping an **Autoplay** track starts it immediately and moves it and all earlier tracks in that section into **Queue**, in their existing order. Pending manual additions keep priority for the next transition. To move only the selected track when tapping it, turn off **Also queue earlier tracks** (`Accoda anche i brani precedenti`) in **Settings → Playback → Audio → Autoplay**.

Oto's drag handles reorder every track in **Queue**, including the current one. Tracks in **Autoplay** can be reordered within that section. Dragging the current track keeps the same occurrence playing. Pending manual tracks retain priority even if moved above the active row.

**Previous** follows Oto's playback history. **Repeat all** loops back to the start of the shuffled sequence and leaves completed manual additions marked as played. **Repeat one** follows Oto's native playback behavior. Both lists in native storage preserve each occurrence's type. The patch can also read queues saved in the original format. Turning off shuffle in Oto ends the current priority session.

## Queue gestures

Swipe a track **left** to queue it. From the library or search, swipe **right** to open the playlist picker. Inside an editable playlist, swiping right removes that row. If the same track appears multiple times, only the selected occurrence is removed.

While you drag, Oto's native icons appear on blue for queueing, green for adding to a playlist, and red for removing. To cancel, drag the row back toward its starting position before releasing. Queue gestures can be enabled independently of **Priority queue**.

## Last.fm

Open **Settings → Playback → Audio → Last.fm**. The built-in API key and secret come from the Last.fm patch in Morphe v2.6.0. **Configure Last.fm API** accepts your own credentials. Select **Connect account**, enter your email address or username and password, and tap **Sign in**. Scrobbling turns on the first time you connect an account. Direct sign-in uses `auth.getMobileSession` over HTTPS and saves the username returned by Last.fm. The password stays in memory during the request. Android Keystore encrypts the key, secret, and local session. Disconnecting leaves the API credentials available for your next sign-in. [Last.fm mobile authentication](https://www.last.fm/api/show/auth.getMobileSession) · [Create an API account](https://www.last.fm/api/account/create)

**Browser** connects the account through `auth.getToken`, browser authorization, and `auth.getSession`. The authorization token stays in memory during the connection. [Last.fm authentication](https://www.last.fm/pt/api/authspec)

With an API key that can read charts, **Stats** shows a **Data from Last.fm** badge, total scrobbles, and the top five tracks, artists, and albums for the past seven days, the past month, or all time. The total always covers the entire profile. If Last.fm requires Pro for the configured key, you can open the profile library in your browser or view Oto's local stats while keeping the account connected. The screen also offers a retry for temporary errors. [Profile totals](https://www.last.fm/api/show/user.getInfo) · [Tracks](https://www.last.fm/api/show/user.getTopTracks) · [Artists](https://www.last.fm/api/show/user.getTopArtists) · [Albums](https://www.last.fm/api/show/user.getTopAlbums)

**Update Now Playing status** is on by default and shows the current track on your Last.fm profile immediately. **Scrobbling** records the listen in your history once the track reaches the required threshold. The thresholds respect Last.fm's minimum requirements. You can also sync favorites, clean up metadata, apply a regular expression, extract artist and title from the track title, and look up a missing album on Last.fm. [Scrobbling specification](https://www.last.fm/es/api/scrobbling) · [Now Playing](https://www.last.fm/pt/api/show/track.updateNowPlaying) · [Track information](https://www.last.fm/it/api/show/track.getInfo)

The persistent queue stores qualifying listens in arrival order and associates them with the account and API key. Temporary errors are retried in the background. Disconnecting the account or pausing scrobbling pauses submissions. Pending entries resume when scrobbling is enabled with the same account and API key. [Scrobbling specification](https://www.last.fm/es/api/scrobbling) · [track.scrobble](https://www.last.fm/ja/api/show/track.scrobble)

The settings were compared with the YouTube Music Scrobbling patch from the official Morphe Patches 2.5.0 bundle. This project implements its own scrobbling code and accepts user-configured credentials. See [LICENSE](LICENSE) and [NOTICE](NOTICE) for licensing and template attribution. [Morphe's YouTube Music scrobbling patch](https://github.com/MorpheApp/morphe-patches/pull/1856/files)

## Verification

| Check | Result |
| --- | --- |
| Input identity | APKM SHA-256 `bb01ef8ee44ed3ff77036a1c819c23315331c25f8827076f2f27b8ac8ef6e25e`. Base APK SHA-256 `0afb5611ab5fcb10513f34d0691b6f636d57110b998d59e38f7dc32f7fb82cd1`. |
| Input analysis | The manifest, resource table, `classes.dex`, and `classes2.dex` were inspected outside the repository. Fingerprints check descriptors, references, and the expected number of insertion points. |
| Automated tests | 322 JVM checks cover queue ordering, player page and YouTube Music track IDs, missing-track matching, Spotify links, lyrics sources, cover art, audio source reuse and information, Last.fm defaults, ReplayGain loudness, and ABX scoring and feedback. A mock server verifies authentication, scrobbling, charts by period, and Last.fm responses including error code 33. |
| APKM patching | Morphe and the Android SDK validated the bundle with all 14 patches applied to a copy with a separate package name. |
| Device testing | The copy with a separate package name was installed and launched on Android. Tests on a Galaxy covered queue and playlist gestures, cover art in the YouTube Music player, more than one minute of streaming at normal speed, and playback resuming after seeking. |
| Live Last.fm account | Connecting a real account and displaying its stats on Android still need verification. |

Launch the Android test copy and run these scenarios with local tracks.

1. Start with A playing and B, C, and D in Autoplay. Add X and Y. Verify the order A → X → Y → B → C → D. Add Z while Y is playing and check that Z comes before B.
2. Repeat after B has preloaded. Test with gapless and crossfade off, then with each enabled. Check reordering, removal, **Play next**, two quick **Next** presses, **Previous**, repeat modes, duplicates, the end of the sequence, and restoring the queue after a restart.
3. Connect a Last.fm account on Android. Try a short track, a track with pauses and seeks, and two separate listens to the same track. Play past the threshold offline, restart Oto, and reconnect. Verify the activity and timestamps on the configured account.
4. Open **Stats** with Last.fm connected. Check the badge and compare the three charts with the profile for the selected periods. Disconnect the account and reopen **Stats** to verify that local data returns. Reconnect using the saved API credentials.
5. In **Songs**, select a track with a known genre. Verify that it starts alone in **Queue** and that tracks with a shared genre come first in **Autoplay**. Let the track finish and check that only the first Autoplay track moves into **Queue** and starts playing.
