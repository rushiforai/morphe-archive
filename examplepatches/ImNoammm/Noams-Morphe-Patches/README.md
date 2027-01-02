<h1 align="center">Noam's Morphe Patches</h1>

<p align="center">
  My patches for the apps I use, in one source for Morphe.
</p>

<p align="center">
  <a href="https://github.com/ImNoammm/Noams-Morphe-Patches/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/ImNoammm/Noams-Morphe-Patches?label=release"></a>
  <img alt="Morphe patches" src="https://img.shields.io/badge/Morphe-patches-3DDC84?logo=android&logoColor=white">
  <a href="LICENSE"><img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-lightgrey"></a>
</p>

<p align="center">
  <a href="https://www.buymeacoffee.com/Noamm"><img alt="Buy Me A Coffee" src="https://www.buymeacoffee.com/assets/img/custom_images/orange_img.png"></a>
</p>


These are the patches I make for apps I use, all in one [Morphe](https://morphe.software) source. Add it to
Morphe Manager once and you can patch any app here right on your phone. When I add patches for another app,
they show up in the same source.


## [Open this link to add this repo to Morphe](https://morphe.software/add-source?github=ImNoammm/Noams-Morphe-Patches&name=Noam%27s%20Morphe%20Patches)

## What's in it

Right now it has patches for these apps:

- Chess.com 4.10.40: arrows and marked squares in every game, like on the website. Your own board colors, an accent
  color that can follow your wallpaper, pure black backgrounds and the website's Arcade animations. Pick what Home and
  the bottom bar show and play time controls under a minute. Game Review asks who reviews each game: chess.com,
  Lichess with your Lichess account, or Stockfish 19 right on your phone, offline and with no daily limit. The
  Stockfish and Lichess reviews are still in beta. Stockfish also shows its best moves on finished games and the
  analysis boards. Lichess's puzzles play offline in chess.com's own puzzle screen: a mix, one theme, your weak spots,
  the ones you missed, or a streak of ever harder ones. After a solved puzzle the next one can come by itself. Google
  sign-in goes through MicroG, since Google refuses patched apps. Every bot can be played, Play Coach has no daily
  limit and content the app itself keeps for Premium opens up. No ads, ad tracker, rating prompts or Premium upsells,
  and a clone option installs it next to the real app. You turn it all on and off under More, Noam's Patches.
- Block Blast 11.2.5: Classic trays are dealt by the iOS version's own game code, which runs inside the app, and
  you get the iOS version's color, block, menu and animation themes and its extra effects. No ads, no revive
  offer, no impossible trays, a quicker game over and an optional fake best score that keeps your real one
  underneath. Most of it lives in the Mod settings row of the game's settings.
- Gboard 18.5.4 (arm64, Android 12L and up; 18.8.4 as an experimental version): cut off from Google. It has no
  internet permission and never talks to Play services or other Google apps. It still types like the original: the
  settings Google's servers send that one are built in, so there's an Undo button after autocorrect and emojis that
  fit the whole sentence. Its switches for sharing usage statistics with Google start off, and it collects nothing
  for them. Voice typing runs on the phone with Whisper and the translate panel uses on-device models and can detect
  the language you type in. If you'd rather, the mic can switch you over to Google's offline voice typing (Speech
  Services by Google), the FUTO Voice Input app or any other voice keyboard, once you turn on their keyboard in
  Android's settings. GIFs come back from sources you pick (GIPHY and KLIPY with your own free key, nekos.best,
  Wikimedia Commons and Openverse) through a small helper app, the only part that goes online, and your own stickers
  and GIFs can go next to them with no internet at all. The helper can also get a few things from Google, each off
  until you turn it on: the dictionaries of every language but English, for word suggestions, autocorrect and emoji
  search (Chinese, Japanese and Korean don't type properly without them), with a bigger one for American English and
  the models of Smart Compose, Grammar check and those sentence emojis, which run on the phone; the handwriting
  models for writing with a stylus in text fields; Emoji Kitchen with its page for mixing two emojis; and Gboard's
  landscape and gradient themes. A switch keeps Gboard in incognito mode everywhere, with its clipboard still
  working. The clipboard can also keep items longer than Gboard's 1 hour, up to forever, show more than its 5 latest
  copies, put pinned items first and be cleared in one tap. The language key can work right after typing, where
  Gboard ignores it for a moment, a swipe on the space bar can change the language instead of moving the cursor, and
  each app can keep its own language. A calculator can answer a sum when you type = after it. There are switches for
  a lot of small things too: quotes or brackets that go around the text you selected, volume keys that move the
  cursor, toolbar buttons like copy, paste and incognito, a swipe down that closes the keyboard, a black dark mode
  and a row of your favorite emojis in every app. Emojis newer than your phone come with the keyboard, the original
  gets them from Play services. The font on its keys, Google Sans, comes with it too, and you can use a font file of
  your own instead. Everything the keyboard keeps can be backed up to one file and restored. Right-to-left languages
  only change the letters on the keys. The space bar's row can be made shorter, so the keyboard takes less of the
  screen. It installs next to the normal Gboard and its switches are under No-Google in Gboard's settings, where a
  search finds any setting, Gboard's own too.
- Geocaching 10.26.0: Premium-only features work on a Basic account, each as its own switch: map filters,
  statistics from your own finds, log templates, lists, experimental features and sorting your finds and hides,
  and the upgrade badges are gone. Caches the app locks behind Premium open too: they load from geocaching.com the
  way c:geo does, so they show what the website shows your account. You can't log those, though: geocaching.com
  only takes logs on Premium caches from Premium accounts, and the app tells you so. Map search comes from
  geocaching.com as well, and the caches you see on the map or open stay on the phone for offline use. Your
  lists can be saved as GPX files for a GPS unit or c:geo, and there's a switch for features Groundspeak hasn't opened to
  everyone yet. There's a
  map that needs no Google key, with free street, satellite, terrain and hybrid layers, it comes back faster when
  you switch tabs, and you get a native description viewer, photo downloads and one sign-in for the app and the
  website. If map search stops finding caches, sign in to geocaching.com again from the map's menu.

- Bump 2.141.0 (arm64, Android 12L and up): amo's friend map. It works without root: Google only sends its map to an app
  signed by amo, so you get a free one from OpenStreetMap instead, in Bump's own colors, light, dark and satellite, with
  names in your language. With root, pick Root mount mode in Morphe Manager. That puts it over the Bump from the Play
  Store and keeps Google's map. Ghost mode is a button on the map: while it's on, friends don't see that you're online,
  in a chat or typing, and your location keeps updating. Hold it to turn it off. You can hide that you looked at a
  friend's profile or spot and that you're on a call, show a battery level you pick, hold a spot on the map to be seen
  there, and share your location only while Bump is open. Friends' stickers can show in the corner instead of over the
  whole screen, and you can send many at once. Songs friends share can show without connecting Spotify, Hebrew and
  Arabic read the right way in chat, and Bump Club's look can be unlocked on your phone only. No ad for Bump Club, no
  analytics or trackers, and Bump doesn't lock you out to make you update. You turn most of it on under Noam's Patches,
  in Bump's settings or by holding Bump's icon on your home screen.

There's also one patch for any app: Disable Play Store updates keeps the Play Store from updating the patched app. It's
off by default, and going back to the normal app afterwards means uninstalling first. It doesn't work for root mounts.

## Getting it

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. On your phone, open
   [this link](https://morphe.software/add-source?github=ImNoammm/Noams-Morphe-Patches&name=Noam%27s%20Morphe%20Patches)
   to add the source, or add `https://github.com/ImNoammm/Noams-Morphe-Patches` under Patch sources yourself.
3. Pick the app and the patches you want, and patch it.

Each app needs the version listed above, and you have to start from the stock app: patching a copy you already
patched doesn't work, so if Manager picks your installed patched app, choose the original APK instead. Morphe
Manager signs what it patches with its own key, so if the app is already installed with a different signature,
like the Play Store version, uninstall it first.

Chess.com's Stockfish analysis patch downloads the official Stockfish 19 (80 MB) from Stockfish's GitHub while Manager
patches, so patching chess.com with it needs internet.

After you install Gboard, tap its app icon: it takes you to turn the keyboard on and then to choose it, one step at a
time. Its voice and translation models download in No-Google settings. Other languages' dictionaries (with the models
of Smart Compose and Grammar check), the handwriting models for a stylus and Gboard's extra themes download from
Google once you turn on their switches there (a button on that page restarts Gboard when a change needs it). Downloads
and GIFs go through the helper app, which the keyboard installs or updates for you when it needs it (Android asks you
to confirm).

To use another app instead of Whisper, like Google voice typing (Speech Services by Google), [FUTO Voice
Input](https://voiceinput.futo.tech/) or [Marmalade STT](https://github.com/maxwhipw/marmalade-stt-android), turn on
its keyboard in Android's keyboard settings and pick it as the voice typing Engine in No-Google settings. Each
language can have its own. The mic key then opens it where the keyboard was, and closing it brings Gboard back. Until
its keyboard is on, the mic keeps using Whisper. They are separate apps, most with their own internet access, and
nothing of theirs comes with the patches.

## Building it

```sh
./gradlew buildAndroid
```

The bundle ends up in `patches/build/libs/`. You need JDK 17 or newer, the Android SDK, and a GitHub token with
`read:packages`, because Morphe's Gradle plugin lives on GitHub Packages. Put the token in
`~/.gradle/gradle.properties` as `gpr.user` (your GitHub name) and `gpr.key`.

Gboard's helper app is built with `gboard/gifproxy/build.sh` (needs the Android SDK and a JDK) and signed with
`gboard/gifproxy/build.sh sign`, with your keystore in `KEYSTORE` and a Morphe Desktop jar in `MORPHE`. Its native
libraries are built with `gboard/native/build.sh <folder>`, which needs cmake, make and the Android NDK (r28c, its
path in `ANDROID_NDK_HOME`). It downloads whisper.cpp, llama.cpp and slimt into that folder, at the versions listed in
[gboard/THIRD_PARTY_NOTICES.txt](gboard/THIRD_PARTY_NOTICES.txt), and puts the libraries into
`gboard/native/out/arm64-v8a`. Copy the results to `patches/src/main/resources/nogoogle-native/arm64-v8a/` and
`patches/src/main/resources/nogoogle-helper/gif-helper.apk` before you build the bundle. Without them it still builds,
but Offline voice typing, Offline translation and GIF providers can't be applied.

The list of Emoji Kitchen mixes comes from `gboard/emojikitchen/make.py`, the font with the newest emojis from
`gboard/emojifont/make.py` and the one for the keys from `gboard/keyfont/make.py`. They all say where they get it.

## Credits

- Built on [Morphe](https://github.com/MorpheApp)'s patcher and patches template.
- Disable Play Store updates is ported from [Morphe's own patches](https://github.com/MorpheApp/morphe-patches) (GPL-3.0),
  which got it from ReVanced.
- The Gboard trackpad, Quick Insert, emoji size, toolbar and clipboard patches are ported from
  [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) (GPL-3.0).
- Which emojis mix in Emoji Kitchen comes from the list behind [emoji.supply](https://emoji.supply/kitchen) by
  Nicholas Jitkoff ([MIT](gboard/emojikitchen/emoji-supply-LICENSE.txt)). The pictures are Google's and load from
  Google, they aren't in this repo.
- The pictures of the newest emojis are from Google's [Noto Emoji](https://github.com/googlefonts/noto-emoji) font
  ([OFL 1.1](gboard/emojifont/LICENSE.txt)).
- The font on Gboard's keys is [Google Sans](https://github.com/googlefonts/googlesans)
  ([OFL 1.1](gboard/keyfont/LICENSE.txt)).
- Gboard's voice typing runs [whisper.cpp](https://github.com/ggml-org/whisper.cpp) and its translation runs
  [llama.cpp](https://github.com/ggml-org/llama.cpp) (both MIT) and [slimt](https://github.com/DavidVentura/slimt)
  (GPL-2.0), the version David Ventura keeps up for
  [Offline Translator](https://github.com/DavidVentura/offline-translator). Their versions and licenses, and those of
  the libraries they use, are in [gboard/THIRD_PARTY_NOTICES.txt](gboard/THIRD_PARTY_NOTICES.txt). The models
  (Whisper, Tencent Hy-MT and Firefox Translations) are downloaded on the phone, not shipped here.
- Geocaching's map search and cache pages read geocaching.com the way [c:geo](https://github.com/cgeo/cgeo) does,
  and some of its page patterns come from c:geo (Apache-2.0). Its map layers come from OpenStreetMap, OpenTopoMap
  and Esri.
- Bump's map without root comes from [OpenFreeMap](https://openfreemap.org), with data from
  [OpenStreetMap](https://www.openstreetmap.org/copyright), and its satellite photos come from Esri.
- Parts of the chess.com Stockfish analysis, Game Review, Lichess puzzles, bot and Play Coach patches and the clone
  option come from [PrathxmOp/Prathxm-Patches](https://github.com/PrathxmOp/Prathxm-Patches) (GPL-3.0).
- chess.com's Stockfish analysis runs [Stockfish](https://github.com/official-stockfish/Stockfish) 19 (GPL-3.0),
  the official arm64 build, which isn't in this repo or the bundle. Its Lichess puzzles come from the
  [Lichess puzzle database](https://database.lichess.org/#puzzles) and its opening names from
  [lichess-org/chess-openings](https://github.com/lichess-org/chess-openings), both CC0.
- Block Blast is Hungry Studio's game. The iOS generation patch runs code from its iOS version.

## License

GPL-3.0. See [LICENSE](LICENSE).
