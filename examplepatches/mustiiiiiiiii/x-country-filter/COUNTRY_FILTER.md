# Country filter for the X (Twitter) Android app

This fork of [Piko](https://github.com/crimera/piko) adds a filter that hides posts in the **official X Android app** based on the country or region X shows under "About this account" -> "Account based in". It works like the "hide countries" feature of the [X-Posed](https://github.com/xaitax/x-account-location-device) browser extension, but inside the app.

It works in the home feed and in comment sections. Once installed, it runs entirely on the phone (no PC needed).

## How it works

1. **Hook:** Piko already passes every timeline entry through `TimelineEntry.checkEntry(...)` before X displays it. The filter returns `null` for entries whose author is blocked, so X never shows them.
2. **Author detection:** the filter reads the tweet ID from the parsed timeline item and looks the tweet up in X's per-request tweet store (`com.twitter.model.timeline.urt.q`, `ThreadLocal`), then reads the author's screen name.
3. **Country lookup (fast):** before X parses a server response, the filter collects all screen names in it and asks the X-Posed community cache (`x-posed-cache.xaitax.workers.dev/lookup`, up to 100 accounts per request). Most accounts are answered instantly.
4. **Country lookup (fallback):** accounts unknown to the community cache are looked up through X's own `AboutAccountQuery` (limited by X to about 50 lookups per 15 minutes per account).
5. **Cache:** every result is stored permanently on the phone.
6. **Comment threads:** X draws comment threads from a list of tweet IDs, so hidden IDs are also removed from those lists. If the first post of a thread is blocked, the whole thread is hidden.

Changed files compared to upstream Piko:

| File | Change |
|---|---|
| `extensions/twitter/src/main/java/app/morphe/extension/twitter/patches/CountryFilter.java` | the filter (new file) |
| `extensions/twitter/src/main/java/app/morphe/extension/twitter/patches/TimelineEntry.java` | calls `CountryFilter.shouldHide(...)` in both `checkEntry` methods |
| `extensions/twitter/src/main/java/app/morphe/extension/twitter/patches/loggers/ResponseLogger.java` | calls `CountryFilter.prefetch(...)` before each server response is parsed |

**Version:** built and tested against **X 12.19.1-release.0**. The obfuscated class names (`q`, `r4`, `core.b`, ...) change with X updates, so other versions will most likely not work without adjustments.

---

## Setup (Windows PC + Android phone)

### 1. Install tools

| Tool | Notes |
|---|---|
| **JDK 17** (Temurin) | needed to build Piko |
| **JDK/JRE 21 or newer** | needed to run Morphe (JDK 25 also works) |
| **Git** | |
| **Android Studio** | run the setup wizard once ("Standard"), it installs the Android SDK; the emulator is not needed |
| **Android platform-tools** (`adb`) | |
| **Morphe Desktop/CLI** jar | from [morphe.software](https://morphe.software), saved e.g. as `C:\piko\morphe.jar` |

Find your JDK 17 folder (the installer may use a per-user location):

~~~powershell
Get-ChildItem "C:\Program Files","$env:LOCALAPPDATA\Programs" -Directory -Recurse -Depth 2 -Filter "jdk-17*" -ErrorAction SilentlyContinue | Select FullName
~~~

### 2. Prepare the phone

1. Settings -> About phone -> tap **Build number** 7 times.
2. Settings -> System -> Developer options -> enable **USB debugging**.
3. Connect via USB, choose "File transfer", allow USB debugging on the phone.
4. Check: `adb devices` must list your phone as `device`.

### 3. GitHub token for the build

Piko's build downloads packages from GitHub Packages.

1. Create a classic token at `github.com/settings/tokens/new` with **only** `read:packages`.
2. Create `%USERPROFILE%\.gradle\gradle.properties` (no `.txt` extension):

~~~
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_TOKEN
org.gradle.jvmargs=-Xmx4g -XX:MaxMetaspaceSize=1g
~~~

Never share this token or commit this file.

### 4. Clone and build

~~~powershell
cd C:\piko
git clone https://github.com/mustiiiiiiiii/piko.git
cd piko
Set-Content -Path .\local.properties -Value "sdk.dir=C:\\Users\\YOUR_USER\\AppData\\Local\\Android\\Sdk"
$env:JAVA_HOME = "PATH_TO_YOUR_JDK_17"
.\gradlew buildAndroid
~~~

Use `buildAndroid`, not `build` (the plain `build` task also runs lint and fails on the Instagram module).

Result: `patches\build\libs\patches-<version>.mpp`

### 5. Get the X app

Download **X 12.19.1-release.0** as an **APKM bundle** (e.g. from APKMirror) and save it as `C:\piko\x.apkm`. Do not modify or unsplit it.

### 6. Patch and install

~~~powershell
cd C:\piko
& "PATH_TO_JAVA_21_OR_NEWER\bin\java.exe" -jar C:\piko\morphe.jar patch --patches C:\piko\piko\patches\build\libs\patches-<version>.mpp C:\piko\x.apkm
adb uninstall com.twitter.android
adb install "C:\piko\X\X-12.19.1-release.0-patches-<version>.apk"
~~~

The original X app must be uninstalled first (different signature). Log in to the patched app. Later updates of the patched app can use `adb install -r` and keep the login.

### 7. Configure the filter

Copy `country_filter.example.json` to `C:\piko\country_filter.json` (outside the repository) and edit it.

| Key | Meaning |
|---|---|
| `blocked` | list of countries or regions to hide, spelled exactly as X shows them under "Account based in" (e.g. a country name, or regions such as `South Asia`, `Africa`, `Europe`) |
| `strict` | `true`: in the home feed, posts from accounts that are not checked yet stay hidden until checked |
| `strict_everywhere` | `true`: same as `strict`, but also in comments and on other timelines |
| `bearer`, `auth_token`, `ct0` | optional, only for the fallback lookup through X (see below). Without them, accounts missing from the community cache are never checked (and stay hidden if strict mode is on). |
| `query_id` | ID of X's `AboutAccountQuery`; only change it if X changes it |

**Fallback credentials (optional):** in a desktop browser logged in to x.com:

- `bearer`: DevTools (F12) -> Network -> filter `AboutAccount` -> open any profile's "About this account" -> request headers -> value of `authorization` (starts with `Bearer `).
- `auth_token` and `ct0`: DevTools -> Application -> Cookies -> `https://x.com` -> values of the cookies `auth_token` and `ct0` (`ct0` is usually about 160 characters long and different from `auth_token`).

These values give full access to your X account. Keep them private and never commit `country_filter.json`. They expire, for example when you log out in the browser. The filter then logs `HTTP 401/403`; copy fresh values.

Upload the config to the phone:

~~~powershell
adb shell mkdir -p /sdcard/Android/data/com.twitter.android/files
adb push C:\piko\country_filter.json /sdcard/Android/data/com.twitter.android/files/
adb shell am force-stop com.twitter.android
~~~

### 8. Check that it works

~~~powershell
adb logcat -c
adb logcat -s PikoCountry
~~~

Open X, refresh the feed, open some comments. Expected log lines:

~~~
loaded: 9 blocked, 0 cached, lookups on, strict on
prefetch: 88 names, 55 unknown, community hits 51
hide @someaccount (SomeCountry)
thread: removed 1 hidden ids, whole thread hidden
~~~

---

## Everyday use

- After installation, the filter runs inside the app on the phone; the PC is not needed.
- **Change the country list:** edit `country_filter.json`, then run the three `adb` commands from step 7 again. No rebuild needed.
- **Do not update or reinstall X from the Play Store**, or the filter is gone (Piko already blocks the in-app update prompt).

## Limitations

- Accounts that are neither in the community cache nor checked yet are shown (or hidden, with strict mode) until their lookup finishes.
- Quoted posts (the embedded box inside a post) are not checked yet.
- Notifications, people search, follower lists and DMs are not filtered.
- Country labels come from X and can be inaccurate (VPNs, region-only labels).
- Tied to X 12.19.1-release.0.

## Credits and fair use

- [Piko](https://github.com/crimera/piko) by crimera and contributors (GPLv3) - the patch framework this is built on.
- [Morphe](https://morphe.software) - the patcher.
- [X-Posed](https://github.com/xaitax/x-account-location-device) by Alexander Hagenah (MIT) - the community cache this filter reads from.

The community cache is a free service run by the X-Posed author, see its [privacy policy](https://github.com/xaitax/x-account-location-device/blob/main/PRIVACY.md). This filter only reads from it, sends only public usernames, batches requests (up to 100 accounts) and limits itself to 25 requests per minute. Please keep it that way and consider supporting the X-Posed project.

This is an unofficial modification of the X app. Use at your own risk; modified clients may violate X's terms of service.