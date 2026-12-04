# yologurt patches

Morphe patches for Android apps because their devs refuse to make them not suck.

## Vivaldi patches

| Patch | What it does |
|---|---|
| Hide menu items | Choose which of the 17 billion items Vivaldi has packed into their menu. Why we need a patch to do this beats the fuck out of me. |
| Move Panels button to menu | Removes the Panels button from the address bar and adds it to the main menu instead (where it can also be hidden). |
| Hide Notes and Translate panels | Removes the Notes and Translate panels and their buttons from Panels, and centers the remaining buttons. |
| Compact new tab button | Narrows the new tab (+) button padding in the address bar from 52 dp to 40 dp. The width can be adjusted at the time of patching. |
| Open in current tab stack | Brings back the old "Open in new tab stack" link long press option, which opens the link in a new tab in the current stack (or makes a new stack with the current tab) instead of inexplicably asking which stack to use and then not fucking working correctly anyway. |
| Disable Direct Match | Turns off the sponsored Direct Match suggestions in the address bar, and keeps them off. |
| Hide Vivaldia Games by default | Turns off "Show Vivaldia Game In Menu" by default. You can still reenable it in settings if you're weird. |
| Hide default browser card | Never shows the card in Settings asking to set Vivaldi as the default browser. |
| Add DuckDuckGo No AI search | Adds noai.duckduckgo.com as "DuckDuckNo" (nickname "n") with an option to set as default search. |
| Disable default bookmarks | Blocks the bookmark and speed dial spam entries Vivaldi adds on first install. Bookmarks you already have are not changed or deleted on updates. |

Tested with Vivaldi **8.3.4192.96** (arm64-v8a). Other versions may not patch, as Vivaldi's code is obfuscated and changes with every update. Fuck them for not being FOSS.

## eBay patches

| Patch | What it does |
|---|---|
| Hide eBay Live on Home | Removes the eBay Live pill under the search bar and the Live carousels and banners from Home, without leaving a gap. |
| Hide Home promotions | Removes eBay's promo cards from Home, and the pills you choose under the search bar (Holiday Gifting by default). |
| Hide Selling tab promotions | Removes the promotion and suggestion sections you choose from the Selling tab, without leaving gaps. |
| Open to Selling tab | Opens the app on the Selling tab instead of Home when started from the launcher. Back goes to Home. |

Made for eBay **6.244.0.1** (APKM bundle). Open to Selling tab is off by default.

## RS File Manager patches

| Patch | What it does |
|---|---|
| Hide file actions | Choose which actions show in the bar and More menu when files are selected. |
| Hide sidebar items | Choose which sections and entries show in the slide out menu. |
| Skip splash screen | Opens straight to your files instead of the splash screen and its ad. |
| Remove RS Downloader from Open with | Stops RS Downloader from showing up when you open web links to images, videos or APKs in other apps. |
| Disable analytics | Turns off Firebase, AppMetrica, TikTok and ByteDance tracking, and removes access to your advertising ID. |
| Disable rate us dialog | Stops the rate us dialog from popping up on its own. Rate us in Settings still works. |

Made for RS File Manager **2.3.2** (APKM bundle). Add to playing, Share via browser, Play and Web Search are hidden by default, and so is RS Downloader in the sidebar.

## How to use

Add as a patch source with its URL: `https://gitlab.com/yologurt/patches`

Or just in case they DMCA me, you can download `patches-vX.Y.Z.mpp` from the [releases](https://gitlab.com/yologurt/patches/-/releases) and add it to Morphe Manager as a patch bundle from storage.

## Building

The CI builds the bundle on every change to the patches, and makes a release for tags like `v1.0.0`. It needs the `GITHUB_ACTOR` and `GITHUB_TOKEN` CI/CD variables, see [.gitlab-ci.yml](.gitlab-ci.yml).

To build locally, add `gpr.user` and `gpr.key` (a GitHub token with `read:packages`) to `~/.gradle/gradle.properties` and run `./gradlew buildAndroid`. The bundle is written to `patches/build/libs/`.

## License

GPLv3, see [LICENSE](LICENSE). These patches are not made by or affiliated with the Morphe project, Vivaldi, eBay or RS File Manager.

## Note to Devs

If you're reading this and are about to DMCA me, consider adding these features to your fucking app so it wouldn't need to be patched in the first godamn place.