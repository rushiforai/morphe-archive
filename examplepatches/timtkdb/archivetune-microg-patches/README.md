# ArchiveTune microG Patches

[Morphe](https://github.com/MorpheApp) patches for [ArchiveTune](https://github.com/rukamori/ArchiveTune) that add
sign-in through [microG-RE](https://github.com/MorpheApp/MicroG-RE), sign you in again automatically when the session
expires, and make brand accounts selectable.

> Unofficial. Not affiliated with or endorsed by ArchiveTune, Morphe, ReVanced, microG or Google.
> These patches do not bypass authentication: you still sign in to your own Google account, only the
> way you do it changes.

## ⚠️ Warning
This project is completly made by Ai which inclues everythign aside from some template files. If you dont agree with this then dont use these patches.
I am not responsible if these patches break the app. With the limited testing I have done they seem fine. Im alos lazy plus i use the free plan for claude so maintenance if at all will be blotchy

This is also my first time using GitHub so i have no idea what im doing.

## ❓ About

ArchiveTune signs in with a copied web cookie, which expires and offers no obvious way to use a brand account.
These patches let you pick a Google account from microG instead of typing a password, and make brand accounts
show up in ArchiveTune's account switcher.

**Sign in with microG**: on the Login screen, microG's account picker replaces Google's password page. microG
provides a one-time sign-in link for the chosen account (the mechanism Google's own apps use to open a signed-in
web page), the login page loads it, and ArchiveTune's normal login completes. When ArchiveTune asks you to
refresh your login for a particular song, you land back on that song's page. If microG is missing, refuses, or
you cancel, the original Google page loads so login is never blocked.

**Show all brand accounts**: ArchiveTune hides every account YouTube reports as having no YouTube channel, which
includes most music-only brand accounts. This stops that filtering so they appear under
Settings > Account > the dropdown arrow next to the Account button > "YouTube channels".

**Automatic re-login**: when your saved session stops working, ArchiveTune opens its login screen for the song
that failed. This patch signs you in again straight away with the microG account you used last time, without
the account picker, and keeps your brand account selected (a fresh login would otherwise switch you to the main
account). If microG needs you, the account was removed, or it already tried in the last 5 minutes, you get the
normal picker instead. Tapping Login yourself always shows the picker. It remembers the account from your next
microG sign-in, so after updating, sign in once through the picker.

**Disable forced updates**: once you are two or more versions behind, ArchiveTune locks you on its update screen
until you update. A patched app cannot install the official update over itself, so that screen is a dead end. This
keeps the normal "update available" notice, so you still hear about new versions, but never makes an update
mandatory. To actually update, patch the new version once these patches support it.

**Disable gatekeeper** (off by default): ArchiveTune contains a "gatekeeper" that can cut off all of the app's
internet access when ArchiveTune's server does not approve the app. Current releases build it switched off, so
you do not need this today. Turn it on if a future release switches the gatekeeper on and the app stops
connecting with "Connection blocked by ArchiveTune Remote". It is not tied to one app version and applies as long
as that message stays the same.

**Always show playlist shuffle**: long playlists may take a while to start playing when shuffled.

Some YouTube playlists, such as your yearly Recap, open without a Shuffle button
even though YouTube offers "Shuffle play" for them. ArchiveTune only checks the first entry of the playlist's menu
for it. This adds the missing button. ArchiveTune's shuffle loads the whole playlist and shuffles it on your phone,
so it works the same as on other playlists. Mixes still play in order, as before. The "Start mix" button may also
appear on those playlists; it does the same as Shuffle.

**Custom app name** (off by default): changes the name under the app icon and in the system's app list, so the
patched app is easy to tell apart from the official one on any phone. Default "ArchiveTune microG"; set your own in
the patch's options. The name inside the app stays "ArchiveTune". Works on any ArchiveTune version.

To install the patched app next to the official one, use the **Clone app** patch from Morphe's own patch bundle,
which changes the package name (".morphe" is added by default). Cloned apps keep their own separate data.

**Boost perceived shuffle speed** (on by default): ArchiveTune loads a whole YouTube playlist before it plays the
first shuffled song. This starts a random song it has already loaded straight away, then loads and shuffles the rest
behind it. Open the playlist before you tap Shuffle, or it works as before. You cannot skip that first song until the
rest has loaded.

Tip: for liked songs, shuffle from Liked in your library instead of YouTube's version of that playlist. It is already
on your phone, so every song is shuffled straight away. It is as up to date as its last sync.

**Show status messages**: shows a short message at the bottom of the screen when these patches do something, for
example when you are being signed in again or when a boosted shuffle has finished loading. It does nothing on its own.
Errors, such as microG missing, always show, with or without this patch.

**Keep playback token cookies** (off by default): for the "BotGuard request was redirected more than 5 times" error.
Before playing, ArchiveTune visits youtube.com to make a playback token, but throws away the cookies YouTube sets. When
Google's "unusual traffic" check lets the request through, it does so with a cookie, so without it the app is sent
straight back to the check until it gives up. This keeps youtube.com's cookies from those requests in memory (never
saved or logged) and sends them back on the next token requests, as a browser would. Your account is not involved.

### Requirements

- ArchiveTune **16.1.0**, official release APK. Older versions are not supported (15.1.0 also has a bug that
  makes brand accounts fail with "No stream available", fixed by ArchiveTune in 16.0.0).
- [microG-RE](https://github.com/MorpheApp/MicroG-RE) (package `app.revanced.android.gms`) with your Google account added.
- Morphe Manager.

### Limitations

- The session is still a web cookie, so it can expire. With "Automatic re-login" that happens without you
  doing anything; without it, re-login is one tap in microG instead of a password.
- Each listed version is checked against its real FOSS and GMS release APKs before release. Day-to-day use is
  tested on the FOSS universal APK.
- Versions newer than those listed are untested. If a patch fails with "Failed to match the fingerprint", the
  app changed that code.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/timtkdb/archivetune-microg-patches

<a href="https://morphe.software/add-source?github=timtkdb/archivetune-microg-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.3.0](https://github.com/timtkdb/archivetune-microg-patches/releases/tag/v1.3.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;10 patches total
<details open>
<summary>📦 ArchiveTune&nbsp;&nbsp;•&nbsp;&nbsp;10 patches</summary>
<br>

**Package name:** `moe.rukamori.archivetune`

**🎯 Supported versions:**

| 16.1.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Always show playlist shuffle](#always-show-playlist-shuffle) | Long playlists may take a while to start playing when shuffled.<br>Some YouTube playlists, such as your yearly Recap, open without a Shuffle button even though YouTube offers shuffle for them. This adds the missing Shuffle button. Mixes still play in order. |  |
| [Automatic re-login](#automatic-re-login) | When your saved session stops working and ArchiveTune asks you to log in again, signs in again automatically with the microG account you used last time, without showing the account picker, and keeps your brand account selected. Falls back to the picker if microG needs you. |  |
| [Boost perceived shuffle speed](#boost-perceived-shuffle-speed) | Shuffling a long YouTube playlist waits until the whole playlist has loaded. This starts a random song you have already loaded straight away, and the rest is loaded and shuffled behind it. Open the playlist first. You can't skip that first song until the rest has loaded.<br>For liked songs, shuffle from Liked in your library instead. That list is already on your phone, so every song is shuffled straight away. |  |
| [Custom app name](#custom-app-name) | Changes the name shown under the app icon and in the system's app list, so the patched app is easy to tell apart from the official one on any phone. The name used inside the app is not changed. | • App name |
| [Disable forced updates](#disable-forced-updates) | ArchiveTune locks you on its update screen once you are two or more versions behind. A patched app cannot install the official update over itself, so that screen is a dead end. This keeps the normal update notice but never makes an update mandatory. |  |
| [Disable gatekeeper](#disable-gatekeeper) | ArchiveTune contains a "gatekeeper" that can cut off all of the app's internet access when its server does not approve the app (for example a modified or outdated build). It is switched off in current releases. This makes its network block do nothing, in case a future release switches it on. Not tied to one app version: it applies as long as the gatekeeper's error text stays the same. |  |
| [Keep playback token cookies](#keep-playback-token-cookies) | For the "BotGuard request was redirected more than 5 times" error. Before playing, ArchiveTune visits youtube.com to make a playback token and throws away the cookies YouTube sets, so when Google's "unusual traffic" check lets it through, it gets sent straight back to the check. This keeps those youtube.com cookies in memory and sends them back on the next token requests, as a browser would. Your account and sign-in are not involved. |  |
| [Show all brand accounts](#show-all-brand-accounts) | ArchiveTune's account switcher hides every account that YouTube reports as having no YouTube channel. Music-only brand accounts usually have none, so they never show up under "YouTube channels" in the account menu. This makes them show up. |  |
| [Show status messages](#show-status-messages) | Shows a short message at the bottom of the screen when these patches do something, such as signing you in again or finishing loading a boosted shuffle. Does nothing on its own. Errors always show, with or without this. |  |
| [Sign in with microG](#sign-in-with-microg) | Sign in with an account from microG (GmsCore) instead of typing a Google password. microG signs the login page in as the chosen account, then ArchiveTune's normal login flow runs, including YouTube Music's own main/brand account switcher. |  |

</details>

<!-- PATCHES_END -->

### 🔧 How it works

| Piece | Detail |
|---|---|
| Manifest | Adds microG-RE's `SPOOFED_PACKAGE_NAME/SIGNATURE` metadata so it presents the app to Google as YouTube Music, `<queries>` for microG, and the account picker activity. |
| Login hook | Redirects the login screen's `WebView.loadUrl(<Google sign-in URL>)` call to the extension. |
| Extension | Shows microG's picker, asks microG for a `weblogin:` token (microG returns a sign-in URL), loads it in the WebView, falls back to the original page on failure. The URL is a one-time credential and is never logged. |
| Brand accounts | Makes `YouTube.booleanValue(JsonObject, String)` return no value for the key `hasChannel`, so the app's existing `?: true` default applies. |
| Automatic re-login | When ArchiveTune opens login recovery for a song, asks microG for a sign-in for the remembered account without any screen. A hook in `PlaybackAuthState.normalized()` remembers the current identity (`dataSyncId`) and, during a re-login only, swaps the main account back to the brand account of the same Google account. |
| Disable forced updates | Sets `isMandatory` to false in the constructor of `AppUpdateRelease`, the only place the app stores it. Every forced-update screen, and the app's sticky "update required" lock, depends on that flag. `isUpdateAvailable` is untouched. |
| Disable gatekeeper | Finds the network interceptor by its "Connection blocked by ArchiveTune Remote" message and overwrites the result of its `connectionBlocked.get()` check with false, so it always lets requests through. The `GATEKEEPER_ENABLED` switch itself is a build-time constant and does not exist in the compiled app. |
| Always show playlist shuffle | Right after `YouTube.playlist()` builds the page's `PlaylistItem`, the extension checks it. If it has no shuffle option and is not a mix (`RD...`), it fills one in for the same playlist with YouTube Music's standard shuffle parameters. Other lists in the app are not touched. |
| Boost perceived shuffle speed | Remembers the songs of the last three playlists the app loaded (`PlaylistPage`'s constructor) and fills in `YouTubePlaylistShuffleQueue.preloadItem`, which ArchiveTune leaves empty. The app already plays a queue's `preloadItem` at once and adds the rest behind it. The extension applies "Hide explicit" and "Hide video songs" to that song. |
| Show status messages | Makes `StatusMessages.isEnabled()` in the extension return true. All the messages are Android toasts sent from there, so nothing in ArchiveTune is changed. |
| Keep playback token cookies | Reads the `Set-Cookie` headers of each response in `BotGuardHttp.outcomeOf` (youtube.com cookies only) and, right where `BotGuardHttp.fetch` sets its fixed `SOCS=CAE=` cookie for youtube.com requests, appends the kept ones to that value. In memory only; expired and deleted cookies are dropped. |
| Custom app name | Sets the `android:label` of the app and of every launcher entry that used the app's label (ArchiveTune has one per selectable icon) to the chosen name. Manifest only, so it works on any version; the `app_name` string used inside the app is untouched. |

Fingerprints match by names and string literals only. ArchiveTune's release builds are optimized by R8 (lambdas merged
into switch classes, methods moved into unrelated classes, most of OkHttp stripped), so nothing depends on lambda
class names or on OkHttp.

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

timtkdb's ArchiveTune microG Patches are licensed under the [GNU General Public License v3.0](LICENSE)
