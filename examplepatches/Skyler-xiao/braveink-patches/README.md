# BraveInk

Brave for E-Ink. BraveInk is a set of patches for [Morphe](https://morphe.software/) that adapts the official Brave APK
for Android. It is made for black-and-white E-Ink, but an E-Ink screen is not required. The patched app is called **Brave E-Ink**, uses the package ID
`com.brave.browser.eink` and is installed next to the normal Brave.

This repository contains only the patches, no Brave APK. BraveInk is not affiliated with Brave Software, Bigme or the Morphe project.

> BraveInk has been tested on a single device, a Bigme HiBreak (Android 11). Use at your own Risk. This is a Vibecoded project: I organized, planned and tested it myself on my own hardware. If you don't like that, don't use it!

## Screenshots
Taken on a Bigme HiBreak with a German system language.

| Web page with contrast | Brave menu | E-Ink settings | Brave Search homepage |
|---|---|---|---|
| <img src="docs/screenshots/contrast.png" width="200" alt="Wikipedia article with contrast mode"> | <img src="docs/screenshots/menu.png" width="200" alt="Brave menu with lines and the E-Ink entry"> | <img src="docs/screenshots/eink-settings.png" width="200" alt="E-Ink settings page"> | <img src="docs/screenshots/homepage.png" width="200" alt="Brave Search as homepage"> |

## Features
- No animations, no smooth scrolling, reduced motion
- Black, white and grey colours, also for the app icon and the Brave lion
- Page contrast: greyscale, darker pale text, dark pages shown light
- Pages hold still: GIFs, CSS animations and autoplay videos do not move on their own
- Page scrolling with the volume keys; hold **volume up** to switch the contrast mode on or off
- Frame around the address bar; menus, dialogs and settings with lines and borders instead of shadows
- New tabs open your homepage; Brave Search (`search.brave.com`) is the homepage until you set your own
- The E-Ink menu is in English and can be switched to German
- Rewards, Wallet, News, VPN, Talk, Leo, Playlist, usage statistics, usage ping and Web Discovery can each be switched off
- An **E-Ink** entry in the Brave menu to switch the built-in patches on and off
- Fixes the missing bottom toolbar after rotating the screen

There are 28 patches in total. All of them can be selected one by one and are enabled by default.
Patches starting with **E-Ink:** change display and operation for E-Ink, **Debloat:** switches off a Brave service,
and the rest (package ID, name and icon, homepage, rotation fix) is general.

### Colour E-Ink and other screens
Colour E-Ink benefits from part of the patches: no animations, still pages, page scrolling with the volume keys, frames
instead of shadows and the switches for Brave services work independently of colour. To keep colours:
- Web pages are greyscale, including images, while the contrast mode is on. Hold **volume up** to see them in colour.
- The interface of the app is black, white and grey. Deselect the greyscale patch when patching to keep Brave's colours.

This has not been tested on colour E-Ink hardware.

## Requirements
- Android device with an arm64 processor (x86_64 works too, with `BraveMonox64.apk`)
- [Morphe Manager](https://morphe.software/)
- `BraveMonoarm64.apk` from the [Brave releases](https://github.com/brave/brave-browser/releases); tested with **1.102.72** (1.101.67: see [Tested](#tested))

## Installation
1. Download `BraveMonoarm64.apk`.
2. Add this repository as a patch source in Morphe Manager: [add to Morphe](https://morphe.software/add-source?github=Skyler-xiao/braveink-patches)
   or enter `https://github.com/Skyler-xiao/braveink-patches`.
3. Select the APK, patch it and install the result.

Back up Morphe's signing key. Without it, a later version cannot be installed as an update of the app.

To remove BraveInk, uninstall **Brave E-Ink**.

## Usage
| Action | Result |
|---|---|
| Menu (⋮) > **E-Ink** | Switch patches on or off; some apply at once, others after the restart button |
| Volume down / up | One page down / up; can be swapped or switched off in the E-Ink menu |
| Hold volume up | Contrast mode on or off |
| Menu (⋮) > **E-Ink** > Language | English (default) or German |
| Brave settings > Homepage | Sets your own page for new tabs and the home button, instead of Brave Search |

For larger text, use Brave settings > Accessibility > Text scaling.

## Tested
| Where | What |
|---|---|
| Bigme HiBreak (Android 11, arm64), Brave 1.102.72 | All features; the volume key switches (swap, hold, off) measured one by one; 1.1.0: English and German menu, homepage |
| Waydroid (Android 13, x86_64), Brave 1.102.72 | Start, contrast mode on and off on a colour screen, page scrolling, volume with page scrolling on and off, E-Ink menu |
| Waydroid, fresh install | Brave Search on first start, home button and new tab; switch off; own homepage takes priority; English and German menu |
| Morphe Manager 2.12.0 in Waydroid | Adding this repository as a source, patching with the 27 patches of 1.0.0, installing and starting |
| Brave 1.101.67 (arm64) | All 28 patches of 1.1.0 apply; not run with it |

## Known limitations
- While page scrolling is switched on, the volume keys do not change the volume in this app.
- Brave on Android has no support for browser extensions, and BraveInk does not add it.
- Do not force stop the app. On the HiBreak, about every second start after a force stop hangs; the unpatched Brave does the same.
- With the contrast mode on, web pages are greyscale. Small icons on dark pages stay inverted, and background images from stylesheets are not detected.
- Darkening turns blue links black. Links in running text are underlined; buttons, menus and standalone links are not.
- Switching off Brave services uses Brave's enterprise policies, so the menu shows "Managed browser".
- A new Brave version can break single patches; the patcher names the ones that fail.

## Contributing
Contributions are welcome. For bug reports, please open an issue with the Brave version, your device and the patcher log.
For larger changes, please open an issue first.

A new patch that should appear in the E-Ink menu needs `dependsOn(menuEntry("id"))`, a check of `EinkConfig.on("id")`
in the Java code and a line in `list()` in `EinkSettingsActivity.java`, with the text in English and German.

## Building
Requires Java 21, the Android SDK and a GitHub token with `read:packages` for the Morphe Gradle plugin
(set as `GITHUB_ACTOR` and `GITHUB_TOKEN`).
```
./gradlew buildAndroid
```
The patches are written to `patches/build/libs/patches-*.mpp`.

## Credits
- [Morphe](https://morphe.software/): patcher and [patches template](https://github.com/MorpheApp/morphe-patches-template) (GPL-3.0)
- [Brave](https://github.com/brave/brave-browser) (MPL-2.0)

## License
GNU General Public License v3, with the additional terms in `NOTICE`. See `LICENSE`.
