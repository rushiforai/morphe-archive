![HushMessenger. Keep the conversation. Cut the friction.](assets/readme-hero.png)

<p align="center">
  <a href="https://github.com/SysAdminDoc/HushMessenger/releases/tag/v0.35.0"><img src="https://img.shields.io/badge/version-0.35.0-0084FF" alt="Version 0.35.0"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="License GPL-3.0"></a>
  <img src="https://img.shields.io/badge/platform-Android%209%2B%20arm64%20%7C%20armv7-3DDC84" alt="Platform Android 9 or newer, arm64 and armv7">
  <img src="https://img.shields.io/badge/Messenger-591.1.0.72.94-0084FF" alt="Messenger 591.1.0.72.94">
</p>

<p align="center">
  <a href="https://ko-fi.com/X8K126YVER">
    <img height="42" src="https://storage.ko-fi.com/cdn/kofi2.png?v=3" alt="Buy me a coffee on Ko-fi" />
  </a>
</p>

<p align="center">
  <sub><em>If HushMessenger makes Messenger better for you, a coffee helps me keep testing patches and maintaining them as Messenger changes.</em></sub>
</p>

# HushMessenger

HushMessenger is a set of [Morphe](https://morphe.software) patches for Facebook Messenger. You bring the Messenger APK, Morphe patches it on your phone, and you get a Messenger with a settings screen full of switches that stock Messenger doesn't have. Hide the ads, the suggested people, the stories row and Meta AI. Stop sending read receipts and typing indicators. Watch stories without showing up in the viewer list. Keep a log of messages so an unsend can't take them back. Send photos at their real quality, use your own font, let Material You color the app, and more.

Every switch starts off, so a freshly patched Messenger behaves like stock until you turn something on. The current release has 145 patches. What changed in each version is in the [changelog](CHANGELOG.md).

**[Add HushMessenger to Morphe Manager](https://morphe.software/add-source?github=SysAdminDoc%2FHushMessenger)**

> [!IMPORTANT]
> Keep your signing key. A patched update only installs over your copy when it's signed with the same key, and with the same key your sign-in and chats survive each update. See [Morphe's backup and keystore guide](https://github.com/MorpheApp/morphe-manager/blob/main/docs/backup-and-keystore.md).

## Install

1. **Get the APK.** The current release, v0.34.0, patches Messenger 591.1.0.72.94. Download it from [APKMirror's 591.1.0.72.94 page](https://www.apkmirror.com/apk/facebook-2/messenger/facebook-messenger-591-1-0-72-94-release/). Every APK on that page works, and [Supported Messenger builds](#supported-messenger-builds) lists them. Take an APK, not one of the three bundles. Most phones want an arm64-v8a one, and a 32-bit phone wants armeabi-v7a.
2. **Add the source.** Open the link above on your phone with Morphe Manager (2.12.0 or newer) installed. Or in Manager open **Sources**, tap **+**, choose **Remote** and enter `github.com/SysAdminDoc/HushMessenger`. The card should show **145 patches** and **Signed by `4d8d c2b3 fbcd 3ab6`**, which is this project's key. If it shows an older version, tap its refresh button.
3. **Patch Messenger.** The default selection includes every switch. Six patches start unselected because they change the app itself with no switch to undo them (see [Patches without a switch](#patches-without-a-switch)). To add one, turn on **Settings > Advanced > Expert mode** in Manager and use **Choose patches**.
4. **Keep one source.** Don't add the remote source and a local copy together, and don't mix in Messenger patches from other sources.

Prefer a local source? Download [`patches-0.35.0.mpp`](https://github.com/SysAdminDoc/HushMessenger/releases/tag/v0.35.0) and add it through **Sources > + > Local**. It won't update itself. The `.mpp` file is a patch bundle, not a Messenger APK. Morphe Desktop 2.8.0 or newer can load the same source too.

There are Hush patch sources for other apps too: [Hushfacebook](https://github.com/SysAdminDoc/HushFacebook) for Facebook, [HushGram](https://github.com/SysAdminDoc/HushGram) for Instagram, [HushPine](https://github.com/SysAdminDoc/HushPine) for PineDrama, [HushPinterest](https://github.com/SysAdminDoc/HushPinterest) for Pinterest, [HushTelegram](https://github.com/SysAdminDoc/HushTelegram) for Telegram, [HushThreads](https://github.com/SysAdminDoc/HushThreads) for Threads, [Hushfeed](https://github.com/SysAdminDoc/HushFeed) for TikTok and [HushTumblr](https://github.com/SysAdminDoc/HushTumblr) for Tumblr. Each one is a separate source in Manager, so add only the ones for apps you patch.

## Settings

Long-press Messenger's icon on your home screen and tap **Patch controls**. The **HushMessenger** row in Messenger's Menu tab opens the same screen, and so does a long press on the Messenger logo at the top of Chats or the **HushMessenger settings** icon in your app drawer. **Quick access** under App can turn any of those ways in off, as long as one stays on.

The main page lists the categories in groups (Privacy, Content, Media and storage, Look, App). Tap one to open its page, which shows its name in the bar and has tabs across the top to hop to the others. The magnifier at the end of the bar opens **Search settings**, which finds a switch on any page by its name or by what it does, and **Show all settings as a list** puts every page on one long list if you'd rather scroll. **Show categories as a grid** turns the groups into tiles. Tap the **?** after a switch's name to read what it does. The ones that change how Messenger looks show an Off and On picture there too. A switch Meta can see says so in red under its name, and **See them** on the notice at the top of the main page lists them all. The whole note about your account is at the end of **About HushMessenger**.

When a change needs a restart, a green **Tap to apply changes** button shows at the bottom of settings. **Pause all changes**, the first row under App, turns everything off at once without forgetting your choices. If Messenger crashes three times near startup, safe mode pauses the controls until you open settings and tap **Resume**.

**Report a problem** at the bottom of the main page opens a GitHub issue with your versions, phone model and the switches that are on already filled in, marking any switch that hasn't done anything yet or stopped with an error. Issues are public, so look it over before you send it. **Copy choices** and **Paste choices** next to it move your setup to another install as text, and **Your choices** under App saves it to a file and restores it. **Lock these settings** puts a PIN or password on this screen. **Check for updates**, under About HushMessenger, is off by default.

These screenshots come from the code on this page, so they can be a step ahead of the release you have installed.

<p>
  <img src="assets/settings-dark.png" width="200" alt="Controls tab in the dark theme, under the HushMessenger header, with search and the Inbox section open">
  <img src="assets/settings-app-dark.png" width="200" alt="App tab in the dark theme, with the restart button and the Quick access section open">
</p>
<p>
  <img src="assets/settings-light.png" width="200" alt="Controls tab in the light theme, under the HushMessenger header, with search and the Inbox section open">
  <img src="assets/settings-app-light.png" width="200" alt="App tab in the light theme, with the restart button and the Quick access section open">
</p>

### Patches without a switch

These are always in the default selection:

- **Install beside Meta apps** lets a patched Messenger install next to a stock or patched Facebook. If you patch [Hushfacebook](https://github.com/SysAdminDoc/Hushfacebook) too, sign both with the same key.
- **Restore screens on re-signed builds** keeps a re-signed Messenger from opening to a blank screen. It also opens Threads links and Instagram video links in a Threads or Instagram you patched yourself.
- **Keep chat pop-ups** stops Messenger from turning off its own message pop-ups for good.
- **Fix videos in chat heads** draws chat head videos inside the chat, where some phones showed a black box.
- **Keep a renamed copy working** keeps a copy another patch renamed from sitting on its loading screen.

These start unselected:

- **Clone install under another package name** installs a second Messenger beside the first (`com.facebook.orca.hush` by default). Push notifications may not reach the copy, and Root Mount can't use it.
- **Spoof package version** gives Messenger a very high version code so the Play Store stops offering updates. Keep it selected with the same number every time you patch, since Android won't install a lower code over a higher one.
- **Custom new-message sound** plays a sound file you pick at patch time (.ogg, .mp3, .m4a or .wav, 1 MB or less).
- **Custom chat sounds** does the same for the sounds as you send a message, once it has gone through, and for a new message while Messenger is open. Pick a file for any of the three.
- **Custom launcher icon** makes the home screen icon white on black or black on white, or a square .png or .jpg of your own (10 MB or less; one over 1 MB goes in shrunk to 512 by 512).
- **GmsCore support** is only for phones that run [MicroG](https://github.com/MorpheApp/MicroG-RE) instead of Google Play services. Leave it out on a phone with Play services, or Messenger gets no notifications. Its `MicroG` option says which one you have: Morphe MicroG (`app.morphe.android.gms`, 8.0 and newer, what the MicroG link gives now and the option's starting choice) or microG-RE (`app.revanced.android.gms`, 7 and older). Still on microG-RE? Pick it before you patch. Morphe MicroG installs beside microG-RE instead of updating it, so patch again if you move to it.

## Help

### If something doesn't work

- **Can't find the settings.** Long-press Messenger's home screen icon and tap **Patch controls**, or long-press the Messenger logo at the top of Chats. If no way in shows up at all, refresh the source and patch again.
- **Switches do nothing.** The settings live inside the patched Messenger, and refreshing a source only downloads patches. Patch and install again, then tap **Restart Messenger** if settings asks for it.
- **The source shows an old version or misses a patch.** Refresh it and check that it shows the [latest release](https://github.com/SysAdminDoc/HushMessenger/releases/latest). A local source needs the new `.mpp` added by hand.
- **The card says "Key changed".** This project's key is `4d8d c2b3 fbcd 3ab6`. A different one means the bundle came from somewhere else, like a fork or a mirror, so don't tap Trust. Remove that source and add `github.com/SysAdminDoc/HushMessenger` again. If this key ever has to change, the release notes will say so first.
- **APK rejected.** Use an unmodified Messenger build from [Supported Messenger builds](#supported-messenger-builds). When the log says "This Messenger build (version code N) isn't supported yet", that's the whole problem, even if Manager names another patch above it.
- **Android won't install over stock Messenger.** A re-signed APK can't replace Meta's signed copy. Back up first, since switching means uninstalling. Later updates of your patched copy need the same key.
- **`signatures do not match` even though you uninstalled Messenger.** Messenger is probably still installed somewhere else on the phone, like Samsung's Secure Folder, a work profile or a second user. Look there first. **Clone install under another package name** gets around it without touching that copy.
- **`INSTALL_FAILED_DUPLICATE_PERMISSION`.** Another app, usually a Facebook patched with a different key, owns a permission Messenger declares too. Leave Messenger installed and patch with the same key as that app.
- **`INSTALL_FAILED_VERSION_DOWNGRADE ... older than current 2147483647`.** Another patch set raised Messenger's version code to Android's maximum. Don't uninstall or clear data to get past it. Patch with **Spoof package version** selected at that number and the same signing key.
- **`INSTALL_FAILED_VERSION_DOWNGRADE: Downgrade detected on app uninstalled with DELETE_KEEP_DATA`.** A Messenger was uninstalled with its data kept (or Android archived it), and Android won't put a lower version or another key over it. Select **Clone install under another package name** to install next to it. If you don't need what that copy kept, uninstall it in Settings > Apps or with `adb uninstall com.facebook.orca` first.
- **Root Mount crashes when chat heads or other screens open.** The patched build has to match the Messenger Android already has, down to the version code. Settings warns about it under the name and says which build Android has, so patch that exact one.
- **Messages or calls stop popping up.** Check that `Quiet incoming calls` is off and **Allow chat bubbles** is on Stock. A reinstall resets Android's notification permissions, and Xiaomi, Redmi and POCO phones also want **Floating notifications** on for each Messenger category. **Report a problem** at the bottom of settings lists any notification channel that still can't pop up.
- **Every chat and call notifies twice.** The second one comes from the Facebook app. In [Hushfacebook](https://github.com/SysAdminDoc/Hushfacebook) turn on **Leave calls and chats to Messenger**, or with regular Facebook turn off its chat and call notifications in Android's settings.
- **Restoring chats ends in an error.** The Google Drive restore only works in Meta's own signed Messenger. Use your PIN or a one-time code from another device you're signed in on.
- **Login gets past the password, then loops on a browser check.** Turn on **Skip passkey sign-in** under Privacy (a long press on Messenger's home screen icon gets you there without signing in), and Facebook asks you to approve the login from another device instead. Turn it back off once you're in.
- **Install blocked on a Galaxy phone.** Samsung's Auto Blocker only lets apps in from Galaxy Store and Google Play. Turn it off in **Settings > Security and privacy > Auto Blocker**, install, then turn it back on.

## Supported Messenger builds

| Field | Value |
| --- | --- |
| Package | `com.facebook.orca` |
| Version | `591.1.0.72.94` |
| Version codes, arm64-v8a | `348119480`, `348119483`, `348119484`, `348119485`, `348119500`, `348119501`, `348119513`, `348119515`, `348119517`, `348119518`, `348119550`, `348119552`, `348119553`, `348119570`, `348119571`, `348119572`, `348119575` |
| Version codes, armeabi-v7a | `348119478`, `348119494`, `348119511`, `348119547`, `348119568`, `348119580` |
| Icons for every screen density (nodpi) | `348119480`, `348119513`, `348119570` and armeabi-v7a `348119580` |
| Icons for one screen density | 120-160 dpi `348119550`, `348119571`. 213-240 dpi `348119515`, `348119572`. 280-320 dpi `348119483`, `348119552`. 360-480 dpi `348119484`, `348119500`, `348119517`, `348119553` and the other armeabi-v7a builds. 560-640 dpi `348119485`, `348119501`, `348119518`, `348119575` |
| Minimum Android version | Android 9 (API 28) |
| APKMirror download | [591.1.0.72.94](https://www.apkmirror.com/apk/facebook-2/messenger/facebook-messenger-591-1-0-72-94-release/) |

That's every APK build APKMirror lists for 591 (its three bundle uploads aren't covered). The patch checks the version code before it changes anything and stops on a build that isn't listed. Older Messenger versions need the release that targeted them, and the [changelog](CHANGELOG.md) names each one.

SHA-256 of the stock APKs the checks ran against:

```text
348119478  2bfb79376dfdef33c8eab45a941fe6ac2f8fb84e16d068d04ad3959e8ca3078f
348119480  2e31dfb595c0dae6e653c0a32147b4d3e16a82faf7c2d50ba170d05eb1d53929
348119483  1afd0fadb386c09e21bb33eb4526bfd785970333f07e67e2d1d77d93bc2a417f
348119484  956de1042c6df986bcaa2bee71aa16e9d91f6ba4a5b4a01bda4c750dbd1d0da2
348119485  76b983f4845adb0a0c54162dd1c75d7f6410867595549482b2b5afa3af8bebc2
348119494  165dd1ea468d35b2c8be1b5ed3608666747ff0ef88d78311abd8be42f7c22604
348119500  c86fbb8f11d259b5236fa6d823a28c922e5f185431f1bb251375fb883155b84f
348119501  15c987a749814a9f5fe97b86d8f6c850b7c433df3d0d44bc8a60f257063c5652
348119511  f9a799d2b3c342664411cdcbbbf2ced2eb8f3215b4ce724177695cf6519be520
348119513  92a076635ac335d8cae80bd5b0978db45f54c9142bb483b63aaf390a091b2750
348119515  d0ebd1317f98d53b084679ab4be72675911eb1c7d9361a3270731fb75557b2b3
348119517  2dabb5d4120c626b4d902673021f26d5df44d7c35d6aa78469d2eccc28240e1e
348119518  117897a8320cbd5787891da6ab0e73c775fa556a9b920884f94960ede23ba43b
348119547  457082e28adf206cbe6b8ff7ad0213bde662f5e8d4d71db6958da1af53cc98da
348119550  d162d69052ef81afb4244f6b8ee5dc3bf29e177211b16f4f7a90ee95e8dcd411
348119552  61a96b916294f7e76c24ad6601e433414221ed32dbf97346bcb1f2c029ea5495
348119553  c21eb23db5b6255c529d07fe2b74fabc5ac6ff6ebc9f57b4d228636b1055936d
348119568  c3dda8c1347cc1d313b1ba8240f5aff4d37a3c5ea956b1047cbc376596e431dc
348119570  ce722ffdf8ace71e8587ef870b570ff1a0e003a09b715f5bad81dca0d56c591d
348119571  b67b270ab292348391d07c7ef76898defa981136bc583d509cdda32ba8b64d89
348119572  fbdec00c37dbc15e51d06211c8acadd1aa86cd351a3cc8774cf2dc64840be391
348119575  4eb2c359fd6ef797a48f9c99d500f44a9921b8ec009933e505777133c7b4a57e
348119580  a278bde29a77da6a3f7e209dd2d65fc86f9389281faf88ef1dc83197d1937925
```

On Windows, compare your file with `Get-FileHash -Algorithm SHA256 .\messenger.apk`. Meta sometimes publishes different APKs under one version name.

## Verify a download

The [v0.35.0 release](https://github.com/SysAdminDoc/HushMessenger/releases/tag/v0.35.0) ships `SHA256SUMS.txt` beside the bundle. Compare its `.mpp` hash with your download.

```text
ba150e3e8c72654436d7152af527e9eb7f93898445a0288d7ee99af8925fc235  patches-0.35.0.mpp
```

`SHA256SUMS.txt.sig` is an SSH signature made with the project's release key. Its fingerprint is `SHA256:Z+UfHy7IUbtgNRO/wHkIr68+u4I+SIKPY9avfx/VAPU` and its public half is in [`scripts/release_signers`](scripts/release_signers). Morphe doesn't check this one, so that's up to you. Download the three files from the same tag and run this (OpenSSH 8.1 or newer, which Windows 10 and later include). In PowerShell, wrap it in `cmd /c "..."`.

```text
ssh-keygen -Y verify -f release_signers -I SysAdminDoc -n hushmessenger-release -s SHA256SUMS.txt.sig < SHA256SUMS.txt
```

An untouched file prints `Good "hushmessenger-release" signature for SysAdminDoc`. The private key lives only on my PC and never on GitHub, so a good signature still means something if the GitHub account is ever taken over.

The `.mpp` also carries its own signature, which Morphe Manager checks before it loads the bundle. Manager remembers the key the first time it sees this source and refuses a later bundle signed with another key. The public half is in [`morphe-signing.pub`](morphe-signing.pub), and any Python 3.8 or newer can check a download by hand from a copy of this repository:

```text
python scripts/bundle_signature.py verify --public morphe-signing.pub path/to/the-bundle.mpp
```

Before you install a patched APK, `scripts/check_install.py` compares its signer with what's on the phone and catches a version downgrade without changing anything. It needs Python 3.11 or newer, JDK 21, Android Build Tools and an authorized ADB connection. Exit `0` means the certificate, downgrade and native-library checks passed.

```powershell
python scripts/check_install.py --apk .\messenger-signed.apk --stock-apk .\messenger-stock.apk --serial YOUR_PHONE_SERIAL --build-tools "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.1.0" --java "$env:JAVA_HOME\bin\java.exe"
```

## Build from source

You need JDK 21 and Android SDK 36, with `ANDROID_HOME` set to your SDK directory. You don't need a GitHub token. The Morphe Gradle plugin, the patcher and everything else the build pulls in come from public repositories (the Gradle Plugin Portal, Maven Central, Google and JitPack).

```powershell
.\gradlew.bat :patches:clean :extensions:messenger:clean :patches:test :patches:check :extensions:messenger:testDebugUnitTest :extensions:messenger:lintRelease :patches:buildAndroid --no-daemon
python -m unittest discover -s scripts/tests -v
```

The bundle lands in `patches/build/libs/`, and clean builds from the same source give the same checksum. `:patches:check` wants the exact stock APK of every supported build in a folder named by `HUSH_NATIVE_FIXTURES`, each file named with its version code after the last dash, like `messenger-591.1-348119500.apk`. `:patches:test` runs without them and skips the tests that replay on those APKs.

Where things live:

- `patches/src/main/kotlin/app/hushmessenger/patches/` holds the Morphe patches. `MessengerTarget.kt` names the supported builds, `controls/` holds the switches and their hook discovery, and `coexist/` and `misc/` hold the package-level patches.
- `extensions/messenger/` is the Java code that runs inside Messenger: the settings screen (`SettingsActivity.java`), its text and translations, and the helpers behind each switch.
- `scripts/profiles/` has one recorded hook profile per stock APK, written by `scripts/CompatReport.java` from a real patch run. Don't edit them by hand.
- `scripts/release/release.ps1 -Version X -Summary <file>` cuts a release in one go and picks up where it stopped when you run it again.

To add a control, `scripts/new_control.py` stubs it in every file it has to reach. Find its hook in the stock APK with `:patches:inspectDex -PapkPath=<apk> -Ptarget=<query>` (queries like `class:LX/Foo;`, `method:LX/Foo;->A01`, `callers:` and `strings:<text>`).

Translations are welcome. A language is one tab-separated file in `extensions/messenger/src/main/l10n/`, an id and its text on each line, registered with one line in `SettingsTranslations.java`. The build writes the Java table from it, and `SettingsTranslationTest` fails the build when a text is missing or a placeholder changed.

## Credits

HushMessenger starts from the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template). Messenger hook definitions come from [De-Vanced](https://github.com/RookieEnough/De-Vanced), including its ReVanced contributions, and [Doom's patches](https://github.com/rushiranpise/morphe-patches), which also supplied the clone install's backup fix. The typed ad filter follows [Messenger Cleaner](https://github.com/N01-r0/messenger-cleaner-lsposed), with its MIT notice retained. The bubble eligibility anchor came from [ChatHeadEnabler](https://github.com/NeonOrbit/ChatHeadEnabler), and the emoji drawer anchor from ReVanced patches merge request !6833. The analytics upload services follow [MessengerEx](https://github.com/C10udburst/MessengerEx), with its MIT notice retained. The idea of keeping a message log from the notification follows [Messenger-Z](https://github.com/hyowonbernabe/Messenger-Z), with its own code written here. The permission approach is adapted from [Hushfacebook's shared-permission patch](https://github.com/SysAdminDoc/Hushfacebook/blob/15b8e9ed9315464a3e2d1a821b4e26ad47bbc28c/patches/src/main/kotlin/app/morphe/patches/facebook/coexist/SharedPermissions.kt). The [research snapshot](https://github.com/SysAdminDoc/HushMessenger/blob/015654380957d775f95b9f1c7871e91452d6216a/RESEARCH.md) compares Messenger patches across other projects, and [Hushfeed](https://github.com/SysAdminDoc/hushfeed) is another Hush patch project.

GmsCore support comes from [Morphe's patches](https://github.com/MorpheApp/morphe-patches) by way of HushPinterest. Source is under [GPL-3.0](LICENSE), and [NOTICE](NOTICE) has the details, Morphe's own notice included. The app carries the same file under **App > Source and licenses**, so it's readable offline. HushMessenger is independent of Meta and Morphe.
