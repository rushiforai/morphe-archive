# K-Nection Patches

Unofficial patches for Yahoo Mail on Android, for use with [Morphe](https://github.com/MorpheApp).
Not made or supported by Yahoo, Google or the Morphe project.

This project contains patch code only. It does not include Yahoo Mail, original or patched. You supply your own copy.

## Add the patches

Click the button below, or add this link as a source in Morphe Manager: https://github.com/KNection/k-nection-patches

<a href="https://morphe.software/add-source?github=KNection/k-nection-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/KNection/k-nection-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Yahoo Mail**](PATCHES.md#yahoo-mail-comyahoomobileclientandroidmail) | 4 | `26.49.3` | [`com.yahoo.mobile.client.android.mail`](https://play.google.com/store/apps/details?id=com.yahoo.mobile.client.android.mail) |
<!-- PATCHES_END -->

| Patch | On by default | What it does |
|---|---|---|
| **Hide ads** | Yes | Stops ads in the inbox, including the ones that look like emails, ads in mail search, and Yahoo's gift guides banner. |
| **Help with sign-in** | Yes | Shows how to allow Yahoo's sign-in link, opens the right settings screen, then continues the sign-in. |
| **Fix notifications (experimental)** | No | Registers for new mail notifications with Yahoo's original signature. See [Notifications](#notifications). |
| **Find ad code (debug)** | No | Changes nothing. Logs where the app loads ads, to help update *Hide ads* for a new version. |

*Hide ads* does not touch Yahoo Mail's paid ad-free subscription.

## Which Yahoo Mail file to use

Use version 26.49.3 from one of these:

| File | Works on |
|---|---|
| **APKS** from [APKCube](https://apkcube.com/yahoo-mail-your-email-inbox/com.yahoo.mobile.client.android.mail/download?version=26.49.3) | Android 10 and newer, 64-bit ARM (most phones) |
| **BUNDLE** marked **Android 12L+** from [APKMirror](https://www.apkmirror.com/apk/yahoo/yahoo-mail/) | Android 12L and newer |

On 64-bit ARM phones, Morphe Manager's download button should open APKCube. On that page:

1. Tap **Download APKS**. Ignore any other download button, because those are ads.
2. If a full-screen ad opens, close it with its **X**, then tap **Download APKS** again if you need to.
3. Press and hold **Hold to verify** until the ring fills.

**Don't use the plain APK for Android 7.0+.** It has the same version number, but it only shows Yahoo's mobile website.
The ads are part of that web page, so *Hide ads* can't remove them and stops with an error.
## Before you install

- **You have to uninstall the original Yahoo Mail first**, because a patched app has a different signature.
  You then sign in again.
- **On Android 12 and newer, you have to allow Yahoo's sign-in link** the first time you sign in. *Help with sign-in*
  shows you how when you tap sign in. Android does not let an app turn this on by itself.
- **Notifications for new mail will probably not work** unless you turn on an extra patch. See
  [Notifications](#notifications). Mail still arrives when you open the app.
- **Don't update from the Play Store.** Patch the new version yourself instead.
- **Keep the signing key that Morphe uses.** Without it, a newer patched version can't install over the old one.
- Changing the app may break Yahoo's terms. Use it at your own risk.

### If sign-in gets stuck in the browser

Android doesn't let a patched app open Yahoo's sign-in link until you allow it. You need to do this once after each
fresh install, but not after an update. *Help with sign-in* takes you there. To do it yourself:

1. Open Android's **Settings > Apps > Yahoo Mail**.
2. Open **Set as default** (or **Open by default**), then the list of supported web addresses.
3. Turn on `api.login.yahoo.com`.
4. Go back to Yahoo Mail and sign in again.

The same thing from a computer:

```
adb shell pm set-app-links-user-selection --user 0 --package com.yahoo.mobile.client.android.mail true api.login.yahoo.com
```

### Notifications

Google checks an app's signature when it registers for notifications, and refuses a patched app. The patch
**Fix notifications (experimental)** sends the fingerprint of Yahoo's original signature in that one request instead.

It is off by default, because it tells Google something that is not true about the app. This may break Google's or
Yahoo's terms, and it can stop working at any time. To use it, turn it on in Morphe Manager before you patch.

## What has been tested

Yahoo Mail **26.49.3** on one Android 13 phone:

- The app opens, signs in and shows mail.
- The inbox had no ads, no gift guides banner and no empty gaps.
- With *Fix notifications* turned on, a test email gave a notification.
- Not tested: mail search, opened messages, and the Offers and Shopping tabs.

Yahoo publishes several builds of each version. The APKS file from APKCube was tested on the phone, downloaded and
patched with Morphe Manager. The bundle from APKMirror has not been tested.

Other versions may work, but have not been tried. If part of the patch can't find its target, it logs a warning and
leaves that code alone.

## How Hide ads works

Yahoo Mail's own code is obfuscated and changes with every release, so the patch finds it by text that isn't.

| What | Found by | What the patch does |
|---|---|---|
| Yahoo's ad SDK (Google Ad Manager and Taboola) | `Ad fetch process fail for ` | Goes straight to the SDK's own "ad failed to load" code. No request is sent. |
| Inbox ads that look like emails | `request type is not supported in TaboolaApiClient` | Fails with a network error just before the request is sent. The app already handles that error. |
| Ads in mail search | `SearchAdWrapper(searchAds=` | Gives the app an empty list. The app still asks Yahoo for these ads. |
| Gift guides banner | The field `WISHLIST_GIFT_GUIDES_BANNER_DISMISSED` | Tells the app the banner was already dismissed. |
| Google and other ad SDKs | Package and method names, such as `loadAd` | Returns straight away. |

**More ad packages** (option `extraAdPackages`) is a comma separated list of extra packages to treat as ad code,
such as `com.example.ads`.

## Building

You need JDK 17 or newer and the Android SDK, with `ANDROID_HOME` set.

```
./gradlew buildAndroid
```

The result is `patches/build/libs/patches-*.mpp`. To check it against a Yahoo Mail version with
[Morphe Desktop](https://github.com/MorpheApp/morphe-desktop):

```
java -jar morphe-desktop-all.jar patch -p patches-1.0.0.mpp --exclusive -e "Find ad code (debug)" -o test.apk yahoo-mail.apks
```

## License

K-Nection Patches is licensed under the [GNU General Public License v3.0](LICENSE).
It is built from the `morphe-patches-template` project. See [NOTICE](NOTICE).
