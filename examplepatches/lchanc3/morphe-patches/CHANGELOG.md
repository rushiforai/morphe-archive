# [1.9.1](https://github.com/lchanc3/morphe-patches/compare/v1.9.0...v1.9.1) (2026-12-04)

### 修正

* **JPTT:** Support JPTT 3.9.9


# [1.9.0](https://github.com/lchanc3/morphe-patches/compare/v1.8.0...v1.9.0) (2026-12-01)

### 新功能

* **JPTT:** Add Disable Facebook tracking

### 修正

* **JPTT:** Stop taking a photo to upload from crashing
* **JPTT:** Support JPTT 3.9.8, and only the latest release

### 其他

* Remove Play GIFs, JPTT 3.9.8 plays GIFs itself


# [1.8.0](https://github.com/lchanc3/morphe-patches/compare/v1.7.0...v1.8.0) (2026-11-14)

### 新功能

* **DMM VR動画プレイヤー:** Add Hand tracking

### 修正

* **JPTT:** Support JPTT 3.9.6

### 其他

* Support older JPTT releases on a best-effort basis


# [1.7.0](https://github.com/lchanc3/morphe-patches/compare/v1.6.0...v1.7.0) (2026-10-25)

### 新功能

* **JPTT:** Support JPTT 3.9.4


# [1.6.0](https://github.com/lchanc3/morphe-patches/compare/v1.5.0...v1.6.0) (2026-10-23)

### 新功能

* **Local Dream:** Support 3.0.0-alpha.6

### 其他

* Support only the latest JPTT release


# [1.5.0](https://github.com/lchanc3/morphe-patches/compare/v1.4.0...v1.5.0) (2026-10-23)

### 新功能

* **JPTT:** Add Sharper images


# [1.4.0](https://github.com/lchanc3/morphe-patches/compare/v1.3.1...v1.4.0) (2026-10-18)

### 新功能

* **JPTT:** Support JPTT 3.9.2
* **JPTT:** Add Stop on bot detection

### 修正

* **JPTT:** Make Stop on login ban work on JPTT 3.9.2

### 其他

* Point JPTT users at 3.9.2 for PTT's new interface


# [1.3.1](https://github.com/lchanc3/morphe-patches/compare/v1.3.0...v1.3.1) (2026-09-27)

### 修正

* **Local Dream:** Keep Batch upscale running with the screen off


# [1.3.0](https://github.com/lchanc3/morphe-patches/compare/v1.2.9...v1.3.0) (2026-09-26)

### 新功能

* **JPTT:** Keep an article's images in memory, with a 64MB disk cache behind it
* **JPTT:** Add Local Dream with Batch upscale

### 修正

* **JPTT:** Play GIFs up to 64MB


# [1.2.9](https://github.com/lchanc3/morphe-patches/compare/v1.2.8...v1.2.9) (2026-09-26)

### 新功能

* **JPTT:** Add Stop on login ban
* **JPTT:** Wait until you leave an article to reconnect
* **JPTT:** Add Play GIFs


# [1.2.8](https://github.com/lchanc3/morphe-patches/compare/v1.2.7...v1.2.8) (2026-09-25)

### 新功能

* **JPTT:** Add Search history actions

### 修正

* **JPTT:** Name the settings tab Morphe and shorten what it says

### 其他

* Rewrite the README, guide and CONTRIBUTING

# [1.2.7](https://github.com/lchanc3/morphe-patches/compare/v1.2.6...v1.2.7) (2026-09-21)

* **JPTT:** **Preload article images** no longer takes the article view down on 3.8.5. It wrote to v0 at the top of two methods, and R8 compiles one of them with no local registers at all there, so v0 was the parameter holding `this`. The work moved into a method of its own, and the patches that still borrow a register now check there is one first.
* **JPTT:** New patch **Remove ads**: no ad is requested anywhere, rather than requested and hidden. It covers the shared banner factory, the ad rows inside articles and the digest lists, the app's own fallback ad and the TAMedia banner it reaches for when it thinks AdMob is blocked, and the two ad SDKs it starts at launch.
* **JPTT:** New patch **Patch settings**: a tab of its own in JPTT's settings. It is built out of what R8 left of the app's own copy of androidx.preference, which is less than the library has: the screen is attached to the hierarchy by hand, and each number opens a dialog of its own rather than an EditTextPreference, which is reopened by a key these preferences cannot be given. Every option these patches used to bake in at build time -- image cache size, preload limit and concurrency, both recent search counts -- is now editable there, with what was chosen in Morphe Manager as its default. It also exports every setting the app has to a JSON file and reads one back, which survives the reinstall a new signature forces. Accounts and passwords are in a different preferences file and are not touched.
* **JPTT:** New patch **Reconnect on return**: coming back to the app reconnects straight away. The countdown JPTT shows grows to eight seconds, and `onStop()` cancels it without clearing it, so returning could leave you watching a countdown that was not running. This runs what tapping the disconnected banner already ran.
* **JPTT:** New patch **Fix image links**: an imgur album or `.mp4`, an imgur address without the `i.` subdomain and a `meee.com.tw` page now show the picture instead of a broken preview or the host's own banner. It rewrites only the URL the preview and the full size viewer load; the article text keeps the link that was posted.
* **JPTT:** JPTT 3.8.5 is now a declared target, and **Disable Play license check** works on it again. PairIP moved: 3.8.5 wraps the check in `LicenseClient.checkLicense()` and calls it from `Application.attachBaseContext()` as well as from the content provider, so stopping the provider is no longer enough -- the check still ran and put its dialog up mid-session. The patch now stops `LicenseClient.initializeLicenseCheck()`, where every route meets, and silences what a failed check does besides: the dialog, the paywall, the shutdown and the repeated re-check.
* **JPTT:** **Fix article list loading** stays on for 3.8.5. The app fixed one of the escape sequences PTT added, not the parser: a final byte it has no case for still eats the screen, and PTT's `ESC[6n` on 9/27 is one. The patch description and the README note now say what the patch actually covers.

# [1.2.6](https://github.com/lchanc3/morphe-patches/compare/v1.2.5...v1.2.6) (2026-09-20)

* **JPTT:** Every patch description is shorter and stops naming internals. **Fix photo upload in cloned installs** is now **Fix photo upload in clones**, so check that one is still selected when you repatch; the other six keep their names.
* **JPTT:** The per-app gotchas that no patch description covers moved into the app's own section of the patches list in the README, written by hand in `.github/notes/<app>.md` and pulled in when the list is generated.

# [1.2.5](https://github.com/lchanc3/morphe-patches/compare/v1.2.4...v1.2.5) (2026-09-20)

* **JPTT:** The bundle is no longer JPTT only. It shows up in Morphe Manager as `lchanc3` rather than `JPTT Patches`, and patches now live under `app.lchanc3.patches.<app>` with their extensions under `app.lchanc3.extension.<app>`, so a second app is a folder beside JPTT's instead of a rename. No patch behaves differently.

# [1.2.4](https://github.com/lchanc3/morphe-patches/compare/v1.2.3...v1.2.4) (2026-09-20)

* **JPTT:** Add **Wrap recent searches**: the 最近看板搜尋 / 最近搜尋 keywords in the article search dialog are laid out over as many lines as they need instead of one line you scroll sideways through. `dialog_search.xml` puts each list in a `HorizontalScrollView`, which is bearable for the five and fifteen keywords JPTT shows and not for the counts **More recent searches** allows. A list longer than a quarter of the screen scrolls within its own strip, so a long history cannot push the dialog's buttons off the bottom.

# [1.2.3](https://github.com/lchanc3/morphe-patches/compare/v1.2.2...v1.2.3) (2026-09-20)

* **JPTT:** Add **Fix article list loading**: PTT now brackets its screen repaints with the synchronized output sequences `ESC[?2026h` / `ESC[?2026l`. JPTT's terminal emulator has no case for the `h` and `l` final bytes, so it keeps appending to its 32 character escape buffer, swallowing the screen content that follows and printing fragments of the sequence as visible text. Entering a board never got past the wait for 請按任意鍵繼續 and the article list sat at 載入中 until it gave up with 載入失敗. This filters the sequences the emulator cannot parse out of the stream before they reach it.
* **JPTT:** **Preload article images**: implement `onProgressUpdate` on the Fresco subscriber. `BaseDataSubscriber` in the APK has no implementation to inherit — R8 dropped the empty override because the one subclass it kept declares its own — so the first progress report from a download threw `AbstractMethodError` on Fresco's network thread, where none of this extension's `catch` blocks can see it, and the app died on opening any article with images. Also handle `onCancellation`, so a cancelled fetch releases its worker immediately instead of after the 90 s timeout.

# [1.2.2](https://github.com/lchanc3/morphe-patches/compare/v1.2.1...v1.2.2) (2026-09-19)

* **JPTT:** **Preload article images**: download several images in parallel again, with a bounded pool instead of the whole article at once. 1.2.1 over-corrected to one at a time, which made preloading pointlessly slow. New `concurrency` option, default 4.

# [1.2.1](https://github.com/lchanc3/morphe-patches/compare/v1.2.0...v1.2.1) (2026-09-19)

* **JPTT:** **Preload article images**: fetch one image at a time on a background thread instead of submitting the whole article at once, which crashed the app on image heavy articles. Failures, including OutOfMemoryError, now drop that one image instead of taking the app down.

# [1.2.0](https://github.com/lchanc3/morphe-patches/compare/v1.1.0...v1.2.0) (2026-09-19)

* **JPTT:** Add **Disable Play license check**: PairIP's license check fails on any re-signed build and closes the app on launch.

# [1.1.0](https://github.com/lchanc3/morphe-patches/compare/v1.0.3...v1.1.0) (2026-09-19)

* **JPTT:** Add **Fix photo upload in cloned installs**: derives JPTT's FileProvider authority from the running package, so `上傳圖片 → 拍照` keeps working when the "Clone app" patch renames the package.
* **JPTT:** Fix `created_at` in `patches-bundle.json` so Morphe Manager can parse it.

# [1.0.3](https://github.com/lchanc3/morphe-patches/compare/v1.0.2...v1.0.3) (2026-09-19)

* **JPTT:** Publish `patches-list.json` so other tooling can read the patch list.

# 1.0.2 (2026-09-19)

* **JPTT:** Shrink the extension from 2.2 MB to 6 KB by keeping only `app.jptt.**`, instead of merging a second copy of the Kotlin stdlib into the APK.

### 1.0.0（沒有發在 GitHub 上）

* **JPTT:** **Preload article images** — download an article's images up front instead of waiting for each one to be scrolled into view.
* **JPTT:** **Increase image cache size** — raise Fresco's 40 MB disk cache so images are not evicted and re-downloaded when scrolling back.
* **JPTT:** **More recent searches** — show more recent search keywords in the article search dialog.
