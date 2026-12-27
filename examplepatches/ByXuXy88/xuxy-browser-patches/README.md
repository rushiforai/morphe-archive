# XuXy Browser Patches

Independent, opt-in patches compatible with Morphe for **Firefox for Android 161.0.1**. This is a patch bundle, not a browser or an APK. Not affiliated with or endorsed by Mozilla or Morphe.

## Add the source

In Morphe Manager, go to **Sources → +** and add `https://github.com/ByXuXy88/xuxy-browser-patches`. In **Expert mode**, choose the patches you want. Nothing is selected by default. Some settings appear only after patching the app and then opening its preferences.

Use Mozilla's original [161.0.1 archive APK](https://archive.mozilla.org/pub/fenix/releases/161.0.1/android/): ARM64 (2016199482) or x86_64 (2016199486). Other builds and versions are not verified. Do not uninstall a daily browser to get around a signing mismatch.

## Available patches

| Patch | What it does |
|---|---|
| Organize home shortcuts | Add folders and reorder your custom shortcuts. |
| Opera-style bottom navigation | Configure the bottom controls for websites and the homepage separately. |
| Top address bar with bottom controls | Move the address bar to the top without moving the bottom buttons. Requires the bottom-navigation patch. |
| Enable native OLED theme | Adds **Darkest** in **Settings → Customize**. Folders, the toolbar editor, and Quit are OLED-aware. Use the plain homepage wallpaper for a black background; some Android dialogs keep their original theme. Websites are not recolored. |
| Always show Quit | Adds a Quit panel with selectable data categories. Nothing is deleted until you confirm. |
| Hide built-in Firefox VPN | Hides the built-in VPN in menus and settings. Turn it off first; Android VPNs are unaffected. |
| Custom app name | Customize the on-device app label without changing the app ID or release channel. |
| Disable telemetry | Disables telemetry and crash report uploads. |
| Enable about:config | Exposes advanced browser preferences. |
| Hide promotional prompts | Hides supported rating, browser, and other in-app prompts. |
| Hide sponsored content | Hides sponsored shortcuts, stories, and suggestions. |
| Unlock secret settings | Exposes Firefox's debug settings. |

Mozilla logos and the private Doge artwork are not part of this public bundle. Firefox is a trademark of Mozilla. See [LICENSE](LICENSE), [NOTICE](NOTICE), and [D0NJ-NOTICE](D0NJ-NOTICE) for attribution and licensing.

## Credits

The Firefox privacy and settings patches, their bytecode helpers, and related build scaffolding draw on [Heval-Morphe-Patches](https://github.com/heval99/Heval-Morphe-Patches) by **heval99 and contributors** ([v3.3.0](https://github.com/heval99/Heval-Morphe-Patches/tree/v3.3.0), GPL-3.0). Their original work is gratefully acknowledged. Specific source files, modifications and upstream provenance are listed in [NOTICE](NOTICE) and in source headers. Existing d0nj and other third-party credits are retained.

## Build

`scripts/build-local.sh` builds the MPP from the included source. It uses JDK 21, Morphe Desktop 2.6.3, the Kotlin 2.3.20 compiler/stdlib, the Android platform and build tools, and Eclipse ECJ; the script lists the required environment variables. The bundle does not download the browser or contain any signing keys.
