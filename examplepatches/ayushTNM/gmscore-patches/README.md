# microG Patches

Morphe patches that turn the official microG Services app into the companion for Morphe YouTube and YouTube Music. You
sign in once in microG, and both apps use that account. microG gets its own package name, so it sits next to Google
Play services without touching it.

This is an unofficial project. It is not made or supported by microG, Morphe, Google or ReVanced.

**Status: beta, tested on one phone, with microG 0.3.18 and 0.3.19.** Sign-in and playback work there in YouTube and
YouTube Music, and both apps register for push notifications. Please
[report](https://github.com/ayushTNM/gmscore-patches/issues) what doesn't.

## The patches

| Patch | What it does |
|---|---|
| **microG companion** | On by default, and needed for the Morphe apps. Gives microG its own package name, connects it to the Morphe apps, handles push notifications and adds support for recent Android versions. |
| **Accounts in YouTube and YouTube Music** | On by default. Lets the two apps use the accounts in microG. Without it they can't sign in. Does nothing if **microG companion** is off. |
| **Sign-in page theme** | On by default. Gives the sign-in screen the look of the rest of microG, with dark mode, and shows Google's blue pattern behind the status bar. If dark mode doesn't work well on Google's page on your phone, turn on its option **Ask Google for its dark page**. |
| **Huawei sign-in** | Off by default. For Huawei phones on which Google refuses the sign-in, see [below](#huawei). |

## What you need

- Morphe Manager on Android 8.0 or later.
- The official microG file, from the table below. Other versions and the `-user` and `-hw` files don't work.
- The same signing key for microG, YouTube and YouTube Music. Patch all three in the same Morphe Manager and this is
  taken care of. microG refuses to share accounts with an app that has another key.

| microG | File | SHA-256 |
|---|---|---|
| [0.3.19](https://github.com/microg/GmsCore/releases/tag/v0.3.19.252432), recommended | `com.google.android.gms-252432038.apk` | `9538d04e2a9dec0d4bc6bf1fdc6f10fa1d538633b5c2bef828f4225ab3fe2390` |
| [0.3.18](https://github.com/microg/GmsCore/releases/tag/v0.3.18.252432) | `com.google.android.gms-252432036.apk` | `1094fa60ace2367ac52bd08d1bd4f33fa8144ba930e355121b28234b8ebbf382` |

Use 0.3.18 only if 0.3.19 gives you trouble. microG fixed several security problems in 0.3.19, mostly checks on which
app is calling, and the patches don't add those fixes to 0.3.18. You can install a patched 0.3.19 over a patched
0.3.18 if both are signed with the same key.

The patches check the version and signer that the file claims, but Morphe gives them no way to check the file itself, so
compare the SHA-256 yourself.

## Install

1. Uninstall any other microG for the Morphe or ReVanced apps, such as MicroG-RE. It uses the same package name, so the
   two can't be installed together. This removes the accounts stored in it.
2. In Morphe Manager, open **Sources**, tap **+** and add `github.com/ayushTNM/gmscore-patches`. Leave "Pre-release
   patches" off.
3. Pick the official microG APK file and patch it. Don't choose an app that is already installed.
4. Install the result, open it and add your Google account under **Accounts**.
5. Open Morphe YouTube or YouTube Music and choose the account.

### Huawei

Google may refuse to sign in on a Huawei phone with "There was a problem communicating with Google servers". Turn on
**Huawei sign-in** when you patch microG. Use the same official file as everyone else, not microG's `-hw` file.

Already installed? You can change the same two settings yourself in microG → **Accounts**, before you add the account:
turn **Authenticate with device registration** off and **Strip device name for authentication** on.

We haven't tested this on a Huawei phone yet.

### Notifications after switching from another microG

Open microG → **Cloud Messaging**. YouTube and YouTube Music should be in the list. If one is missing, it still holds
a registration from your old microG. It renews that within a week, or you can clear that app's data to fix it now.
Clearing data also removes its downloads and settings.

### Asking before an app registers

With microG's setting to confirm new apps on, microG asks before an app may register for notifications. Android may
block that question, and the app then never shows up in **Cloud Messaging**. To fix it, open **Self-check** in microG,
allow it to display over other apps, then force stop the app and open it again.

### Without the Morphe apps

If you use microG itself, as a replacement for Google Play services, turn off **microG companion**. The
accounts patch then skips itself. The other patches work on the official app, which keeps its own package name.

- The patched app has your signing key, so Android won't install it over microG with the official key. Uninstall that
  one first, which removes its accounts. If microG came with your ROM, that may not be possible.
- Some ROMs let only microG with its official key pass for Google Play services. A patched one won't work there.

We haven't tested this on a phone yet.

## What doesn't work

- Casting. microG tells the apps that Cast is unavailable.
- Other microG versions. A new one works only after a patch release adds it.
- The Location History and location sharing screens. They close as soon as they open.
- Adding an account from microG's "Sign in with Google" screens for other apps. Add it in microG first.
- Some links in the Google account screens, because the patches block links that could start other parts of microG.

Two things haven't been confirmed. Registration for notifications works, but we haven't yet recorded a notification
that arrived through it. Exposure Notifications (the COVID tracing feature, off by default) may fail to start in the
background on Android 14 and later.

**Self-check** in microG reports a failed signature check. That is expected: your own key signed the app.

## Privacy

Your account stays in Android's account storage, as with any microG. The accounts patch opens it to two apps: those that
declare themselves as the original YouTube or YouTube Music and carry the same signing key as microG. microG's own rules
for other apps still apply. A genuine Google app with account permission can ask for the list of accounts, and so can
an app to which you grant microG's "extended access" permission.

Anyone who can sign with your Manager key can make an app that passes this check, so don't share that key.
The [design notes](docs/design.md) describe the exact rules and their limits.

## Building and design

- [Maintaining](docs/maintaining.md): build, check and move to a new microG version.
- [Design](docs/design.md): what the patches change and why.
- [Decisions](docs/adr) and [glossary](GLOSSARY.md).

## License

GPLv3, see [LICENSE](LICENSE). The project started from the Morphe patches template; [NOTICE](NOTICE) has its naming
terms. microG Services has its own license, Apache-2.0. This repository contains no APKs.
