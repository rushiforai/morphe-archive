# AGENTS.md

Guidance for AI agents working in this repo. Humans: see [DEVELOPMENT.md](DEVELOPMENT.md).

## What this is

A [Morphe](https://morphe.software) patch bundle for **Amazon India, Flipkart, Myntra, and Meesho** (`quantavil/shopping-morphe-patches`, branch `main`). Features: ratings sort (*Most / Top / Best rated*), *4★+* filter, *Hide ads*, remembered per-query search filters with *Filters · N* (`FilterMemory` / `FilterPanel`), cross-page *Ranked* sheet, *Price History* button (on Ranked rows and product pages), and *Block analytics*.

It also patches **Price History** (`in.pricehistory.app`), which gets no sort feature: only *Block analytics and tracking* (plus the Google ad SDK) and *Bypass Play license check*. Price History's "Exit Price History?" dialog is Dart code in a Flutter app and is intentionally not patched.

## Layout

| Path | What |
|---|---|
| `patches/src/main/kotlin/app/template/patches/<app>/sortbyratingscount/` | Thin patches: fingerprints and hooks handing data to the extension. |
| `patches/src/main/kotlin/app/template/patches/shared/` | `BlockAnalyticsPatch`, `BypassLicenseCheckPatch`, `InstallAlongsidePatch`, `StringResultHook`, `Constants.kt`. |
| `extensions/extension/src/main/java/.../extension/` | Plain-Java extension: sorting, remembered filters (`FilterMemory`, `FilterPanel`), overlay, Ranked sheet, price history, `AmazonSortScript`. |
| `extensions/extension/src/test/java/` | JVM unit tests. |
| `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md`, `gradle.properties` | Release-workflow outputs. Do not hand-edit. |

## Rules

- **Logic in extension, patches thin.** Keep ordering, parsing, and detection in plain Java so JVM unit tests cover them.
- **No extension resources.** Build every view in code (`SortOverlay`, `RankedPanel`, `TrendIcon`). Draw vector shapes, never emoji.
- **Amazon JS text block (`AmazonSortScript.JS`):** double every JS backslash (`\\/`) in the Java literal. `AmazonSortScriptTest` writes `extensions/extension/build/amazon-sort.compiled.js` for `node --check`.
- **`Diag.ENABLED` must be `false` when committing.** `RankingModesTest.diagnosticsAreOffInShippedBuilds` enforces this.
- **Never guess traffic shapes.** Capture real responses with `Diag`, add a unit-test fixture from the capture, and document device verification honestly.
- **Non-sort apps (Price History) are R8-obfuscated.** Fingerprint on stable surface: Google/AndroidX class names, framework calls, or the app's own un-renamed packages, and say which in a comment. Every app-specific hook is optional (`methodOrNull`); a hook whose method is found but whose body no longer matches must throw, never skip silently. Cut prompts as narrowly as possible (skip the branch or the hand-off call) and keep the state the app writes, rather than stubbing a whole method. `Opcode.name` is the smali name (`invoke-virtual`), not the enum constant.
- **Stock `.xapk` for these apps:** zip the pulled splits plus a `manifest.json`; verify every patch prints `Applied:` and that each hook logs `cut …` for the right app, then install and watch `logcat -b crash`. A patched copy is re-signed, so Play-only checks (pairip licence, Maps keys, FCM, Google sign-in) fail in it; `Install alongside original` therefore cannot carry push or sign-in.
- **Product-page & listing detection:**
  - `Myntra`: layout request (`pagenameWithContext: pdp…`, ignoring `/v3/layout/lazy/…`).
  - `Flipkart`: page URI (`/<slug>/p/itm…?pid=`); cleared on `/search` or ATLAS grid responses.
  - `Meesho`: widget PDP (`"metadata":{"product_id":N,"previous_screen"…}`) or single-product payload (`products[0].product.id`); `for_you` home and `recently_viewed` / `similar_products` recommendations must not trigger `SortState.noteListing()` or pollute `RankedStore`.
  - `Amazon`: `location.pathname` (`/dp/<ASIN>` or `/gp/product/<ASIN>`).
  - Do not clear product mode in `SortState.noteListing()`; Back and non-PDP navigation/activity changes clear it (`SortOverlay.watchWindow` / `handleResumed`).
- **Price History:** shares bare link via `ACTION_SEND` to `in.pricehistory.app` (`myntra.com/<id>`, `flipkart.com/<slug>/p/itm…?pid=<PID>`, `meesho.com/s/p/<base36>`, `amazon.in/dp/<ASIN>`), falling back to clipboard + `pricehistoryapp.com`.
- **Commits:** Conventional Commits (`feat:`, `fix:`, `perf:`, `bump:`, `chore:`, `docs:`). No `Co-Authored-By` and no AI-attribution lines.

## Build, test, and patch

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
export ANDROID_HOME=~/Android/Sdk GITHUB_ACTOR=$(gh api user -q .login) GITHUB_TOKEN=$(gh auth token)
./gradlew :extensions:extension:testDebugUnitTest
node --check extensions/extension/build/amazon-sort.compiled.js
./gradlew patches:build
```

Patch from a scratch dir with a stock `.xapk` and `~/test.p12` (`Install alongside original` is optional and `default = false`):

```bash
java -jar ~/.local/opt/morphe/morphe-desktop-2.6.3-all.jar patch -p <patches.mpp> \
  -e "Sort by number of ratings" -e "Block analytics and tracking" --exclusive \
  --keystore ~/test.p12 --keystore-password changeit --keystore-entry-alias test \
  --keystore-entry-password changeit -t ./tmp-<app> -o <app>.apk <app>.xapk
adb install -r <app>.apk
```

Every patch must print `Applied:`. Never bypass a device lock screen; ask the user to unlock if locked.

## Release

1. Tests, `node --check`, and `patches:build` green; `Diag.ENABLED` is `false`; device verification complete; committed and pushed to `main`.
2. `gh workflow run release.yml --ref main`, watch until green, then `git pull --rebase origin main`.
3. Update `README.md` Supported apps and `shared/Constants.kt` whenever a target app version changes.
