# Skip Intro for Stremio

**[Try the demo and install](https://stremio-skip-intro.vercel.app/)** · [Install on Android](https://stremio-skip-intro.vercel.app/#android) · [Original project](https://github.com/OsamuDazai666/stremio-skip-intro)

Desktop **0.7.1** [scans playback automatically](#automatic-playback-scans), including videos outside Jellyfin. It can [use Jellyfin timings automatically](#automatic-jellyfin-timings) or use [in-player timing controls](#skip-settings-and-jellyfin-times), named chapters and an optional [local file scanner](#detect-repeated-segments-in-local-files). [Android **0.4.1**](https://github.com/lazargugleta/stremio-skip-intro/releases/tag/android-v0.4.1) supports 2.3.2 and 2.6.1 phone APKs, reads chapter labels in 12 languages and compares episode audio on the phone. The timing editor and library tools are for desktop.

The desktop installers share the original install location. Run this fork’s installer to switch updates to this repository. Use only one version at a time.

Netflix-style **Skip Intro**, **Skip Recap**, **Skip Credits** and **Next Episode** buttons for Stremio. It is built with anime in mind but works for any series or movie that has timestamps.

The [Stremio addon protocol](https://github.com/Stremio/stremio-addon-sdk/blob/master/docs/protocol.md) can deliver playback events. It has no command to add a player button or seek. Install Skip Intro on each device with the instructions below. It uses a desktop plugin or a native Android patch.

- **Normal Stremio desktop (Windows, v5)**, where mpv plays the video. A small watcher adds the plugin to Stremio's page. See below.
- **The official Stremio app for macOS**, through a small launcher app.
- **The official Stremio app for Linux** (Flatpak), through a small helper library that Flatpak loads into it.
- **The Stremio app for Android phones**, through a [Morphe](https://morphe.software) patch (in `android/`). The phone app is native, so it gets its own Java version of the same lookup.
- **[Stremio Enhanced](https://github.com/REVENGE977/stremio-enhanced)**, which has a built-in plugin system. Note that its Chromium player can't play some files, such as HEVC 10-bit MKV.

## Skip settings and Jellyfin times

The controls and local analysis tools draw on [Intro Skipper for Jellyfin](https://github.com/intro-skipper/intro-skipper). The desktop plugin works without Jellyfin. If you already use Intro Skipper, [pair the player once](#automatic-jellyfin-timings) to pick up results without importing files.

On desktop, select the double arrow in the player bar to open **Skip settings**. Choose a mode for each type, including sponsor breaks. Change the first episode rule, countdown, button timeout, offsets or preview behavior. Named Matroska chapters can work without a timestamp service.

Select **Undo skip** within five seconds to return to the moment you skipped. It works after a button press or an automatic skip on desktop and on Android 2.3.2 with patch 0.3.0. Replaying that segment does not trigger another automatic skip. Undo stays in the current video and is unavailable after **Next Episode** or a skip to the end.

**Edit skip times** shows seconds for this video. Select a type and enter both times, or use **Now** at each boundary. Save or remove a row to override that type for this video ID and runtime. **Rescan** keeps your corrections. **Restore automatic** clears the override for the selected type.

Select **Only use my edits for this video** to hide all automatic and imported results for this cut, even after a rescan. If you have no edits, this hides every skip button for this video. Clear the checkbox to use automatic times again.

Two optional detection settings start off. **Find recaps and previews in subtitle files** reads SRT, WebVTT, ASS or SSA files added while the episode is playing. A “Previously on” cue needs an intro or opening theme marker to identify where the recap ends. A “Next time on” cue must be near the end. Subtitle text stays in the player. **Treat short anime tails as previews** estimates a preview if 10–60 seconds remain after the credits of a mapped anime episode. Leave this off to protect post-credit scenes. Disable **Skip the preview with credits** to keep separate buttons.

### Automatic playback scans

Start a video as usual. No import, Jellyfin server or separate scanner is required. The desktop plugin uses labeled MKV chapters, paired Jellyfin timings, saved imports and online sources first. **Scan playback on this device** is on by default. It can check skip times and fill gaps for HTTP(S) videos when Stremio’s own streaming service is available on this computer.

- **Series** — The first unmatched episode teaches the player a short audio fingerprint. A different episode in the same season can reveal a repeated opening or ending of at least 16 seconds. Replay the first episode to compare it with the others. A new theme, a different cut or a missing episode ID can prevent a match.
- **Movies and direct links** — During the last ten minutes, or after halfway for a short video, the player can check a few frames for rows of text on dark backgrounds. It stops at the last confirmed frame in a run. Short, colorful or interrupted credits may be missed.
- **Land on a quiet pause** — During a scan, the player looks for a pause of at least 0.34 seconds near a chapter, online timing, subtitle hint or repeated audio match. It can land up to two seconds earlier to help preserve the next line. If the check is still running or finds no clear pause, the original time applies. Saved times, manual edits, imports, Jellyfin markers and your offsets stay intact. Turn this option off to use the original destination.
- **Control** — Choose automatic skipping for intros or credits to skip the first audio match. This can start with the second distinct episode you play in a season. If two earlier episodes agree, the skip uses only the range they share. Your countdown and first episode rule still apply. Select **Undo skip** within five seconds to go back. Audio matches stay in the current video. Matches that leave less than five seconds and credits found from images wait for a click. Use **Skip settings → Edit skip times** to correct a range. **Only use my edits for this video** turns off playback scans for that cut.
- **Privacy and data usage** — The plugin sends the selected stream URL only to the configured loopback Stremio service for analysis. It can read up to three minutes of opening audio, two minutes of ending audio and 14 thumbnails. The pause check reuses this audio when possible. It may also read audio fragments around up to three existing markers. If the local service returns HTTP 500 when it opens the audio playlist, the plugin tries once more in a fresh session. It does not repeat a scan that already started reading audio. The service can request more data from your stream provider, which can affect metered or single-connection streams. Turn the option off if playback slows down.
- **Storage** — The local scan cache keeps coarse audio fingerprints, a hashed series and season identifier, episode numbers and dates for up to 16 episodes. It removes records older than 30 days on load or the next scan. It stores no raw audio, pictures, titles or stream URLs. Choose **Skip settings → Local scans → Clear scan history** to remove the cache.

The [phone patch](#install-android-stremio-app) also supports local audio comparison and pause checks starting with 0.3.0. Credit frame matching needs the desktop streaming service. A remote server, a protected stream or an unsupported codec can leave a video without a button.

### Automatic Jellyfin timings

Jellyfin scans its own library. Enable automatic analysis and media segment updates in Intro Skipper. Once it publishes times, Stremio reads them at playback and on **Rescan**. It does not send video files to the server or scan streams outside the library.

1. On the Jellyfin server, use Python 3.10 or later and a clone of this repository. The bridge reads the Jellyfin 12 SQLite schema. Run it as an unprivileged user with read access to the local `jellyfin.db`, `-wal` and `-shm` files. For Docker use the host path of the mounted data directory.
2. Create a private timing key once. Replace the database path and example addresses below. Bind to the server's private IPv4 address and allow the player's address. Repeat `--allow` for each trusted device. Keep the bridge running, for example as a system service.

   ```sh
   (umask 077 && set -C && python3 -c "import secrets; print(secrets.token_hex(32))" > timing.key)
   python3 tools/jellyfin_bridge.py /path/to/jellyfin.db --key-file timing.key \
     --bind 192.168.1.20 --allow 192.168.1.30
   ```

3. During playback open **Skip settings → Automatic Jellyfin timings**. Paste `http://192.168.1.20:8796#<code>` with the server's address and the contents of `timing.key` in place of `<code>`. Choose **Connect**. Allow local network access if prompted. **Disconnect** removes the pairing from this player.

Use a trusted private network. Keep the port off the internet. The player stores the pairing details locally. It sends a keyed identifier and verifies each signed reply. HTTP does not encrypt the timing data. Never use a Jellyfin password or API key for pairing.

A match needs an IMDb or TMDB ID, the same season and episode for a series, and a single runtime within one second. Different edits can have the same length. If the server is offline or no cut matches, other sources still work. Manual edits take priority, then named chapters, live Jellyfin times, saved imports and online sources.

### Optional file import

For an offline copy, run this command from a clone with Python 3.10 or later. Replace the URL with your Jellyfin HTTPS address, or use `http://127.0.0.1:8096` on the server. Enter the token at the hidden prompt. Keep it out of the browser and command line.

```sh
python tools/jellyfin_times.py https://jellyfin.example.org
```

Select **Edit skip times → Import timings** and choose `jellyfin-times.json`. The tool reads Jellyfin's library and published media segments. It exports only provider IDs, episode numbers, runtimes and skip times. The file can reveal what is in your library. Keep it private. Choose a new output file with `-o` on the next run.

- For a single video, import its Jellyfin `/MediaSegments/{itemId}` JSON response while playing the same cut. This response has no runtime for the plugin to check.
- A library import needs a matching video ID and runtime within one second. If Stremio supplies both IMDb and TMDB IDs, the player can also match the other ID for the same movie or season and episode. A different release of the same length can still have different cuts. Check the times before enabling automatic skipping.
- **Clear imports** keeps manual edits and the server pairing. **Export video** saves marker times before playback offsets, so an import applies your offsets only once. Each import is limited to 3 MB.

## Detect repeated segments in local files

Use Python 3.10 or later, FFprobe and FFmpeg with the Chromaprint muxer. Check for `chromaprint` in `ffmpeg -muxers`. Run from the repository root. Supply the series IMDb or TMDB ID and a folder of episodes named with season and episode numbers such as `S01E02.mkv`.

```sh
python tools/scan_times.py tt1234567 "/media/Example" --cache skip-cache.json
```

The scanner checks named chapters and compares audio within each season. It needs at least two different episodes for audio matching. It adjusts the boundaries to nearby silences and chapter starts. Review `skip-times.json` in **Skip settings → Edit skip times → Import timings** before enabling automatic skips. Files stay local.

Use `--language jpn` to prefer a Japanese track, `--specials` to include season zero, or `--no-audio` to skip fingerprinting. Use `--movie` with one movie file for chapter detection. Run `--help` for duration and window limits. The optional private cache contains file paths and fingerprints. Reuse it with a new output path (`-o new-times.json`) to scan only changed files, or add `--rescan` to rebuild. Keep a separate cache for each series.

### Chapter names in your library

The player and local scanner recognize full chapter titles in English, Chinese, French, German, Italian, Japanese, Korean, Polish, Portuguese, Russian, Serbian and Spanish. For example, **Opening**, **Previously on…**, **Next time**, **Uvodna špica** and **Одјавна шпица** are built in. See [the shared chapter examples](test/chapter-names.tsv). A title such as “Opening the door” stays part of the story.

The Android player reads the same labels starting with patch 0.2.1. Stremio 2.3.2 can also show **Skip Preview** and a separate recap before the opening. The 2.6.1 player uses its native actions.

Use `--chapter "intro=Opening Song" --chapter "outro=Schlussmusik"` to recognize other chapter names. Each rule matches a whole title with a case-insensitive Python regular expression. The scanner tries your rules in order before the built-in names. Choose `intro`, `outro`, `recap`, `preview` or `commercial`. Duration checks still apply.

### Credits with a scene in the middle

```sh
python tools/scan_times.py tt1234567 "/media/Example.mkv" --movie --visual -o movie-times.json
```

`--visual` samples the end of episodes or movies twice a second. It looks for sustained rows of text over a dark or uniform colored background. Separate runs produce separate credit segments, so you can keep a scene between them. Use `--black-only` for dark backgrounds only. `--keyframes` adjusts detected boundaries to nearby keyframes and can take longer. The default scan limits are 450 seconds for episodes and 900 for movies. Credits over live action may be missed. Check for false matches on text-heavy scenes.

### Recaps and previews from local subtitles

Add `--captions` to read an adjacent SRT file with the same base name or a text subtitle track. The scanner looks for an explicit recap announcement and the next opening. Add `--black-frames` to use a fade to black before the opening and keep a cold open. A black frame alone cannot trigger this skip. A late preview announcement can mark a preview. For anime, `--anime-previews` can also mark a 10–60 second tail after credits. Review that estimate for post-credit scenes.

## Subtitles (Windows)

A second, separate plugin, `subtitles.plugin.js`. It adds an **Add subtitles** button to the player bar, which works even when the stream has no subtitles:

- **Open file from PC:** `.srt`, `.vtt`, `.ass` or `.ssa`. You can also drop the file on the player. Files Stremio would normally refuse (odd numbering, old encodings) are repaired first.
- **Search online:** subtitles from OpenSubtitles, grouped by language, with the ones that best match your file first. No account needed. It works for videos with an IMDb or Kitsu id.

What you choose turns on straight away and is listed in Stremio's own subtitles menu, where you can change its size and delay.

**Automatic timing:** the plugin listens to the video's audio through Stremio's own local server and moves the subtitle to match the speech. It usually takes a second or two, fixes shifts and wrong playback speeds, and checks again every 5 minutes as you watch. If it isn't sure, it leaves the subtitle alone and says so. Nothing is uploaded. Turn it off with **Match timing to the audio** in the panel.

## Audio in another language (Windows)

A third, separate plugin, `audio.plugin.js`. It adds an **Add audio** button to the player bar, which plays your film or episode with the audio of another release:

- **Pick a language:** one click. The plugin looks at the other releases your own stream addons offer for the same video, checks which of them are really available, and uses the first one that works. If one is dead, too slow or lacks the language, it moves on to the next.
- **Open file from PC:** an audio file, or a video file whose audio you want.

When it's found, the film reloads at the same spot with the new audio on. The original audio stays in Stremio's own audio menu, and one button brings it back.

**What it downloads:** a second copy of the film, as you watch, often 1 to 3 GB. Audio and video are stored mixed together, so the audio can't be downloaded alone. Files your connection couldn't carry beside the film are left out. On a connection with a data limit, that counts on top of the film itself.

**Automatic matching:** versions in different languages share the same music and effects, so the plugin compares the two recordings, shifts the new audio to fit, and checks again every 5 minutes. It also corrects the small speed difference between 24 and 23.976 frames per second. If it isn't sure, it says so, and you can move the audio by hand. The comparing happens on your PC.

**Limits:** for less popular films, many listed releases aren't shared by anyone any more, so a language can fail even though it's listed. The panel says why. Audio that runs 4% faster or slower (some TV versions) is refused.

## Turning a plugin on or off (Windows)

The Windows installer below installs all three plugins. If you installed before one of them existed, run the installer again to get it. To turn one off or on without affecting the others:

```powershell
powershell -ExecutionPolicy Bypass -File "$env:LOCALAPPDATA\StremioSkipIntro\launcher\Set-StremioPlugin.ps1" subtitles off
```

Use `on` to bring it back, and `skip-intro` or `audio` for the other plugins.

## Install: normal Stremio (Windows)

### Easy way
Finish playback first. The installer restarts Stremio. Open the [Windows guide](https://stremio-skip-intro.vercel.app/#win), select **Copy command** and paste the command into PowerShell. Press **Enter** and approve the Windows prompt. You can [read the script](docs/install.ps1) first.

```powershell
irm https://stremio-skip-intro.vercel.app/install.ps1 | iex
```

It installs to `%LOCALAPPDATA%\StremioSkipIntro`, and the plugin updates itself from this repo.

To uninstall:

```powershell
irm https://stremio-skip-intro.vercel.app/uninstall.ps1 | iex
```

### Manual way (from a clone)
1. **One-time, needs admin:** run `launcher\Enable-StremioDebugPort.ps1` as administrator.
   - It adds one per-app WebView2 setting for `stremio-shell-ng.exe` under `HKCU\Software\Policies\Microsoft\Edge\WebView2\AdditionalBrowserArguments`. This opens a debugging port on `127.0.0.1:9334`, reachable only from this PC, while Stremio runs.
   - Stremio still loads `https://web.stremio.com` and plays through mpv, so your sign-in and playback don't change.
2. Run `launcher\Install-Autostart.ps1`. It starts a hidden watcher now and at every Windows sign-in.
   - When Stremio is open, the watcher adds the plugin. When you edit `skip-intro.plugin.js`, it hot-swaps the new version in.
   - Its log is at `%TEMP%\stremio-skip-intro.log`.
3. Open Stremio as usual and restart it once.

**To undo:** run `launcher\Uninstall-Autostart.ps1`, then run `launcher\Disable-StremioDebugPort.ps1` as administrator, then restart Stremio.

### How it talks to mpv
Stremio Web sends commands to the shell as:
```
chrome.webview.postMessage(JSON.stringify({id: 0, type: 6, args: [command, params]}))
```
mpv's state comes back as `mpv-prop-change` events, which carry `time-pos`, `duration` and `pause`.
- **Listening:** the plugin listens to those events.
- **Seeking:** it sends `mpv-set-prop ["time-pos", t]`, the same message Stremio's own seek bar sends.
- **Duration:** if the plugin was added after mpv reported the duration, it reads the total time from Stremio's seek bar instead.

## Install: macOS (official Stremio app)

```bash
curl -fsSL https://stremio-skip-intro.vercel.app/install-mac.sh | bash
```

No admin rights are needed. Afterwards, open Stremio with the new **Stremio Skip Intro** app. Putting it in your Dock instead of Stremio works well.

**How it works:**
- Stremio for Mac is a WebKit view with libmpv, and its code signature allows `DYLD_INSERT_LIBRARIES` (`com.apple.security.cs.allow-dyld-environment-variables` and `disable-library-validation`).
- The launcher starts the official `/Applications/Stremio.app` with `macos/SkipIntroInject.dylib`.
- When Stremio creates its WebKit view, the library adds `skip-intro.plugin.js` to the page as a `WKUserScript`. The app bundle is never modified.
- On macOS, Stremio's page talks to mpv through the same `window.chrome.webview` bridge as on Windows, so the plugin needs no changes.

**Upstream testing** on macOS 27.0.1 (Apple Silicon) with Stremio 5.1.31. The plugin loads, the mpv bridge works, Skip Intro seeks mpv, and Next Episode opens the next episode. The library is universal (it includes Intel), but it hasn't been tested on an Intel Mac.

To uninstall:

```bash
curl -fsSL https://stremio-skip-intro.vercel.app/uninstall-mac.sh | bash
```

**Development:** build with `macos/build.sh`, which needs the Xcode Command Line Tools. `macos/dev-launch.sh` starts Stremio in developer mode: debug log, Safari Web Inspector, and an eval channel used by `macos/dev-eval.sh`.

## Install: Linux (official Stremio Flatpak)

```bash
curl -fsSL https://stremio-skip-intro.vercel.app/install-linux.sh | bash
```

No sudo is needed. You need the official Stremio app from Flathub (`flatpak install flathub com.stremio.Stremio`). Afterwards, open Stremio as usual.

**How it works:**
- Stremio for Linux ([stremio-linux-shell](https://github.com/Stremio/stremio-linux-shell)) is GTK4 + WebKitGTK + libmpv. It adds its IPC bridge to the page with `webkit_user_content_manager_add_script()`.
- `linux/libskipintro.so` replaces that function through `LD_PRELOAD`. When Stremio adds its bridge, the library adds `skip-intro.plugin.js` to the same page. It does nothing in any other process.
- The installer puts the files in Stremio's own Flatpak data folder, `~/.var/app/com.stremio.Stremio/data/stremio-skip-intro`. It then sets `LD_PRELOAD` with a per-user `flatpak override`, so Stremio loads the helper however you open it. The Stremio app isn't modified.
- On Linux, Stremio's page talks to mpv through the same `chrome.webview` bridge as on Windows and macOS, so the plugin needs no changes.
- A systemd user timer fetches plugin updates every 6 hours.

**Upstream testing** with Stremio 1.3.0 (Flatpak) on Ubuntu 26.04 in WSL: the plugin loads, Skip Intro seeks mpv, and Next Episode works. The library is built for x86_64 and aarch64, but the ARM build hasn't been run yet. The older Qt-based Stremio 4 packages aren't supported; use Stremio Enhanced there.

To uninstall:

```bash
curl -fsSL https://stremio-skip-intro.vercel.app/uninstall-linux.sh | bash
```

**Development** — `bash linux/build.sh` builds the library with GCC and the ARM cross-compiler. The [Linux helper workflow](.github/workflows/linux-helper.yml) tests it against the real Stremio Flatpak on a virtual screen.
- `linux/dev-test.js` checks, from inside the page, that the plugin is loaded, the mpv bridge is hooked, an mpv event arrives, the AniSkip lookup works and the anime map works.
- `install-linux.sh` and `uninstall-linux.sh` run end to end.

The bundled libraries in `linux/` were built on Ubuntu 22.04 with `bash linux/build.sh`. The installer checks the SHA-256 for each architecture.

## Install: Android (Stremio app)

1. Install [Morphe Manager](https://morphe.software) on the phone. Download the original [Stremio Android Mobile 2.3.2 APK](https://www.stremio.com/downloads) for your device.
2. [Add this source](https://morphe.software/add-source?github=lazargugleta/stremio-skip-intro&app=com.stremio.one&name=Skip%20Intro%20for%20Stremio) and confirm **Add**. You can also paste `https://github.com/lazargugleta/stremio-skip-intro` in **Sources → +**.
3. In Morphe, enable **Settings → Expert mode**. Open **Apps → Stremio**. Select **2.3.2** for Auto and Undo, even if Morphe recommends 2.6.1. Tap **No, I already have it** and choose the original APK.
4. On the **Skip Intro for Stremio** tab, tap the gear beside **Skip Intro**. Leave **Compare episode audio** on. Set **Intro action** or **Credits action** to **Auto** if you want automatic skips. Return and tap **Patch**.
5. Save your settings and check your sign-in details before replacing the app. Morphe signs the patched APK with a different key. Android may require removing the original app first, which clears its local data. Install the patched copy, sign in and use the built-in player.

**Missing the patch?** Check **Sources → Skip Intro for Stremio → Apps** and enable Stremio. Under **Apps**, long-press **Stremio**, tap **Patch sources** and select this fork. Verify the owner is **lazargugleta**. Use only one Skip Intro source. In Expert mode, the patch list appears after you choose the APK. Both audio settings and all four actions are inside one patch.

If Android asks for access to all files, you can turn off **Custom file picker** in Morphe settings. The Android file picker lets you share just the APK.

**Phone versions**

- **2.3.2** uses the Media3 player view. The button checks the current stream, ad state, duration and playback position on tap. **Skip Credits** seeks to the end of the credits range, preserving any marked scene after it. Stremio still handles the next episode.
- **2.6.1** uses Stremio’s own seek and next-episode actions. **Watch Credits** cancels the ten-second countdown when binge watching is on. Other releases are experimental.
- The chapter check reads up to 512 KiB from the start of the playing HTTP(S) file. Named MKV chapters such as **Opening**, **Recap** and **Credits** work even on direct links with no catalog ID. The host must support byte ranges. AniSkip and TheIntroDB fill missing times for known IDs.
- Access to Stremio’s own premium data still requires a subscription. External players, TV and iOS are unsupported.

**Phone options in Morphe with patch 0.4.1**

Choose the options in **Skip Intro** before patching. After an update, refresh the source in Morphe and patch the original APK again with the same signing key.

For **Stremio 2.3.2**, set the action for **Intro**, **Recap**, **Credits** and **Preview** separately. **Button** is the default. **Off** hides that type. **Auto** skips once during playback, starting with the first audio match. This can happen on the second episode you play in a season. If the jump would leave less than five seconds of video, the match waits for a tap. Select **Undo skip** within five seconds to go back. The same segment then waits for a tap. These controls do not change the native 2.6.1 actions.

Both audio options are on by default.

- **Compare episode audio** learns a short audio fingerprint when a timing is missing. It compares the next episode you play with up to three different episodes of the same series and season. It needs at least 16 seconds of varied, matching sound. It never opens another episode. The 2.3.2 player can offer both openings and endings. The 2.6.1 player only gets estimated openings because its credits action starts the next episode.
- **Land on a quiet pause** checks for at least 340 ms of quiet near the skip destination. It can land up to two seconds earlier to preserve dialogue. It works with a single file and leaves the saved times unchanged.

The phone checks the first audio track of a compatible MP4 or MKV file on an unmetered connection. It uses Android’s decoder and needs no PC or Jellyfin library. Allow up to **48 MiB of extra reads per scan** and about 45 seconds. A slow source, high bitrate, encrypted file, unsupported audio track, playlist or redirect can prevent a match. On a metered network, chapter and online lookups still work.

Only fingerprints go in the app cache, with hashed identifiers. No audio is uploaded or saved by the scanner. It keeps up to 32 records and discards records older than 30 days on the next comparison. Clear Stremio’s cache to remove them sooner.

**Upstream testing** on a Samsung Galaxy A06 (Android 16) with Stremio 2.6.1: intro skip, credits, and next episode.

To uninstall, uninstall the patched Stremio and install Stremio again from Google Play.

The [Android workflow](.github/workflows/android-patches.yml) builds a GPL-3.0 Morphe bundle from `android/patches` and `android/extensions`. See [Contributing](CONTRIBUTING.md) for local checks and how to publish a new version through a pull request.

## Install: Stremio Enhanced

1. Install Stremio Enhanced and sign in.
2. Open **Settings → Plugins → Open plugins folder**.
3. Copy `skip-intro.plugin.js` into that folder.
4. Restart Stremio Enhanced, then turn on **Skip Intro** in the plugin list.

## What you get

| While playing… | You see |
|---|---|
| "Previously on…" | `Skip Recap` |
| Intro / anime OP | `Skip Intro` |
| End credits / anime ED, with nothing after it | `Watch Credits` · `▶ Next Episode` |
| End credits followed by a post-credits scene or preview | `Skip Credits` · `▶ Next Episode` |
| Credits of a movie or the last episode | `Skip Credits` |
| Post-credit preview | `Skip Preview` |
| A marked ad or sponsor break on desktop | `Skip Ad` |

- The buttons sit bottom-right and move up when Stremio's control bar is visible.
- Press **Enter** to use the visible skip button. If a control has keyboard focus, Enter activates that control.
- **Auto-skip** (per segment type, in settings): the button fills up over the countdown, then skips and shows a short "Intro skipped" toast. Pausing or seeking cancels the countdown. If you seek back into a segment you already skipped, you get the button again, not a second auto-skip.

### Settings
On desktop, select the double arrow in the player bar. In Stremio Enhanced you can also use **Settings → Skip Intro**.
- Intros, recaps, previews and commercial breaks support `button` (default), `auto` and `off`.
- **Credits:**
  - `next` (default): Watch Credits + Next Episode.
  - `auto`: plays the next episode automatically, unless something follows the credits, in which case it only skips the credits.
  - `button`: a Skip Credits button.
  - `off`.
- **Auto-skip countdown:** instant, 3, 5 or 10 s.
- **Enter shortcut** on/off.
- **AniSkip** on/off and **TheIntroDB** on/off.
- **TheIntroDB API key** (optional, in Stremio Enhanced settings).

## Where the timestamps come from

| Source | Used for |
|---|---|
| Local edits | The selected video and runtime on this device |
| Named Matroska chapters | Intros, recaps, credits, previews and sponsor breaks |
| [Automatic Jellyfin timings](#automatic-jellyfin-timings) | Published media segments for the matching episode or movie |
| Imported JSON | Jellyfin media segments, local scan results or a previous video export |
| [AniSkip](https://api.aniskip.com) | Anime openings, endings and recaps (crowd-sourced, keyed by MyAnimeList id) |
| [TheIntroDB](https://theintrodb.org) | Intros, recaps, credits and previews for TV, movies and anime |

For anime, AniSkip wins wherever both sources have data. TheIntroDB fills in the rest.

### Anime episode mapping
Stremio identifies episodes in several ways:
- `tt2560140:3:13` (IMDb season/episode, from Cinemeta)
- `kitsu:42765:1` (Anime Kitsu addon)
- `mal:` / `anilist:` ids

AniSkip needs a **MyAnimeList id + episode**. The plugin downloads the [Fribb/anime-lists](https://github.com/Fribb/anime-lists) mapping once a week (about 1.3 MB compressed, cached) and converts the ids. That covers:
- split seasons, e.g. AoT S3E13 → MAL 38524 ep 1, and JJK S3E13 → MAL 63824 ep 1
- absolute numbering, e.g. One Piece ep 1000 → MAL 21 ep 1000

AniSkip times are matched to your file's length, within ±30 s, so a release of a different length doesn't skip at the wrong moment.

## Development

Each desktop plugin is a plain JavaScript file. Run the tests from the repository root with a recent Node.js version and Python 3.10 or later.

```sh
node --test test/*.test.js
python -m unittest discover -s test
```

For a local Android build, use JDK 21, the Android SDK and GitHub Packages access for the Morphe dependencies. Set `GITHUB_ACTOR` and `GITHUB_TOKEN` in the build environment. From `android/`, run `./gradlew :patches:buildAndroid --no-daemon` or `.\gradlew.bat :patches:buildAndroid --no-daemon` on Windows. The bundle appears in `patches/build/libs/`.

The Linux workflow exercises install and removal. Use an isolated Linux account for these steps because the installer changes that account’s Stremio Flatpak configuration.

`test/harness.html` fakes Stremio's player DOM and core state, so you can test the UI and the live lookups in a normal browser:

```powershell
python -m http.server 8765 --bind 127.0.0.1
```
Then open http://localhost:8765/test/harness.html, pick a test case and press **Load**. Use the "Jump to …" buttons to land in each segment.

Debugging inside Stremio Enhanced (DevTools console):
```js
SkipIntro.status()      // current video id, MAL mapping, segments
SkipIntro.settings      // effective settings
```

## Known limitations
- **Platforms:** Windows, macOS, Linux (Stremio Flatpak), Android phones (Stremio 2.3.2 and 2.6.1) and Stremio Enhanced. Not Android TV or iOS yet.
- **Stremio updates:** in normal Stremio, the plugin depends on Stremio Web's shell message format. A Stremio update that changes that format would stop skipping from working, but playback itself would not be affected.
- If no source has usable timestamps, open **Skip settings** to set them manually. Your edits stay local.
- Stremio's CSS class names are hashed, so the plugin finds elements by class *substring* (`player-container`, `overlayHidden`). A big Stremio Web redesign could need selector updates.
