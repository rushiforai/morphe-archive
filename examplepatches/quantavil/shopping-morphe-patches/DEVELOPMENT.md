# Development guide

Workflow from editing code to verifying a patched APK on a phone and cutting a release.

## Layout

| Path | Purpose |
|---|---|
| `extensions/extension/src/main/java/…/extension/` | Plain-Java extension injected into the apps: `SortByRatingsHelper`, `ListingSorter`, `MeeshoListing`, `MyntraListing`, `*SortMenu`, `Ranker`, `RankedStore`, `SortState`, `ProductPage`, `PriceHistory`, `SortOverlay`, `RankedPanel`, `OverlayTheme`, `ImageLoader`, `TrendIcon`, `Diag`, `AmazonSortScript`. |
| `patches/src/main/kotlin/…/<app>/sortbyratingscount/` | Per-app `Fingerprints.kt` and `SortByRatingsCountPatch.kt`. |
| `patches/src/main/kotlin/…/shared/` | `Constants.kt`, `StringResultHook.kt`, `InstallAlongsidePatch.kt`, `BlockAnalyticsPatch.kt`. |
| `extensions/extension/src/test/java/…` | JVM unit tests (real `org.json`, no device required). |
| `patches-bundle.json`, `patches-list.json`, `CHANGELOG.md`, `gradle.properties` | Maintained by the release workflow. Do not hand-edit. |

Put logic in the extension (plain Java, unit-testable) and keep Kotlin patches thin.

## Setup

Requires JDK 17+ (use JDK 17 locally if JDK 27 breaks Android jlink; CI uses Temurin 21), Android SDK (`ANDROID_HOME=~/Android/Sdk`), `adb`, `gh` (`read:packages` scope), `node`, Morphe CLI (`~/.local/opt/morphe/morphe-desktop-2.6.3-all.jar`), and a throwaway keystore:

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
export ANDROID_HOME=~/Android/Sdk
export GITHUB_ACTOR=$(gh api user -q .login)
export GITHUB_TOKEN=$(gh auth token)

# One-time throwaway keystore
keytool -genkeypair -storetype PKCS12 -keystore ~/test.p12 -storepass changeit -keypass changeit \
  -alias test -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Test"
```

Keep stock APKs and decompiled output on disk rather than `/tmp`, which can fill up and truncate command output.

## Build, test, and patch loop

```bash
# 1. Unit tests + Amazon JS syntax check
./gradlew :extensions:extension:testDebugUnitTest
node --check extensions/extension/build/amazon-sort.compiled.js

# 2. Build patch bundle (patches/build/libs/patches-<version>.mpp)
./gradlew patches:build

# 3. Patch an .xapk (from a scratch dir outside the repo)
rm -f patched.apk
java -jar ~/.local/opt/morphe/morphe-desktop-2.6.3-all.jar patch \
  -p /path/to/patches-<version>.mpp \
  -e "Sort by number of ratings" -e "Install alongside original" --exclusive \
  --keystore ~/test.p12 --keystore-password changeit \
  --keystore-entry-alias test --keystore-entry-password changeit \
  -t ./tmp-app -o patched.apk target.xapk

# 4. Install alongside the original app
adb install -r patched.apk
```

Confirm every selected patch prints `Applied:` in the Morphe CLI output. If a method has many registers (`>= 16`), use `/range` invoke instructions (`invoke-static/range {p1 .. p1}, …`).

To build an `.xapk` from splits pulled off a phone (`adb shell pm path <pkg>`):

```python
import zipfile, json
files = [('base', 'base.apk'), ('config.arm64_v8a', 'split_config.arm64_v8a.apk'), ('config.xhdpi', 'split_config.xhdpi.apk')]
manifest = {"xapk_version": 2, "package_name": "com.myntra.android", "name": "Myntra",
            "version_code": "80110602", "version_name": "4.2611.16",
            "split_apks": [{"file": f, "id": i} for i, f in files]}
with zipfile.ZipFile('target.xapk', 'w', zipfile.ZIP_STORED) as z:
    z.writestr('manifest.json', json.dumps(manifest))
    for _, f in files: z.write(f)
```

## Verify on device

```bash
adb logcat -c
adb shell monkey -p <pkg>.morphe -c android.intent.category.LAUNCHER 1
adb exec-out screencap -p > shot.png
adb logcat -d -v time | grep -E 'MorpheSort|FATAL EXCEPTION'
```

Verify per change:
1. App launches with no `FATAL EXCEPTION`.
2. Listing screen shows the floating button; cycling *Most / Top / Best rated*, *4★+*, *Hide ads*, and opening *Ranked list* all work.
3. The app's native Sort menu shows *Most rated* / *Top rated* and applies them.
4. Product pages switch the button to the trend line, tapping opens Price History, long-press opens the sort menu, and Back restores the sort button.

Per-app notes:
- **Flipkart:** open search directly with `adb shell am start -a android.intent.action.VIEW -d "https://www.flipkart.com/search?q=wireless+earbuds" com.flipkart.android.morphe`. Filters page is cached; run `adb shell pm clear com.flipkart.android.morphe` if menu edits don't appear.
- **Myntra / Meesho:** dismiss startup prompts, then search from the search bar (on Meesho, tap a search suggestion).
- **Amazon India:** launch `in.amazon.mShop.android.shopping.morphe` and search from the search box (`https://` deep links go to the stock app).

## Debugging and REA

- **Capture real JSON:** temporarily set `Diag.ENABLED = true` in `Diag.java`, rebuild/patch/install, reproduce in the app, and pull `/sdcard/Android/data/<pkg>/files/morphe-dump/`. Always revert `Diag.ENABLED = false` before running tests or committing.
- **Decompile / inspect:** use `jadx -j 3 --no-res -d out base.apk` (`JAVA_OPTS=-Xmx3g`) or REA (`rea inspect-android-class` / `rea inspect-android-method` / `rea capture-adb-screen` / `rea read-adb-logcat`). Note that Flipkart and Myntra UI code lives in a Hermes JS bundle (`assets/index.android.bundle`), so inspect the JSON crossing the native bridge instead.

## Release

1. Commit with Conventional Commits (`feat:` → minor, `fix:` / `perf:` / `bump:` → patch, `docs:` / `chore:` / `test:` → no release). **Do not** add `Co-Authored-By` or AI-attribution lines.
2. Pre-flight: `Diag.ENABLED == false`, unit tests + `node --check` + `patches:build` pass, device checks passed, `git status` clean, pushed to `main`.
3. Trigger and verify the release:
   ```bash
   gh workflow run release.yml --ref main
   gh run watch $(gh run list --workflow release.yml --limit 1 --json databaseId -q '.[0].databaseId') --exit-status
   git pull --rebase origin main
   gh release view --json tagName,assets -q '.tagName, (.assets[].name)'
   ```
4. Smoke-test the downloaded `.mpp` from the GitHub release on a stock `.xapk`.

## Troubleshooting

| Symptom | Cause / fix |
|---|---|
| `app.morphe.patches` not found | Missing `GITHUB_ACTOR`, `GITHUB_TOKEN`, or `read:packages` scope. |
| `Collection is empty` from `addInstructions` | Invalid smali or register >= 16; use `/range` invoke form. |
| Patch prints `FAILED:` or older APK runs | Delete stale output APK before patching; update `Fingerprints.kt` if target changed. |
| Stale Sort menu or cached response on device | `adb shell pm clear <pkg>.morphe`. |
| `adb` hangs or drops mid-install | `adb wait-for-device` and wrap adb commands with `timeout`. |
| `/tmp` full / truncated output | Move `.xapk` and decompiled outputs to disk. |
