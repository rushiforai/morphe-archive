# morphe-patches

Custom [Morphe](https://morphe.software) patch sources. Consumable by Morphe Manager as a
third-party patch source.

## Add this source

In Morphe Manager → Sources → Add source, paste:

```
https://morphe.software/add-source?github=ryan-c-official/morphe-patches&name=Ryan%27s%20Patches
```

The manager fetches `patches-bundle.json` from `main`, follows `download_url` to the release
asset, verifies it against `public_key`, and installs it.

## Patches

### GitHub (`com.github.android`)

| Patch | What it does |
|---|---|
| Translate READMEs | Translates the app's markdown pages (READMEs, issue and pull request bodies, comments, releases) into the device language whenever the page is in another language; the source language is detected locally when its script identifies it (Chinese/Japanese/Korean/Arabic/Hebrew/Hindi/Thai/Greek) or by the engine otherwise. Google Translate needs no key and tries three Google hosts; OpenAI or Gemini keys are set from the in-page 文A panel (with target language, model and an OpenAI-compatible base URL). A "Translate READMEs" switch is added to the app's Settings screen; on by default. |

### Google Flow (`com.google.android.apps.labs.whisk`)

| Patch | What it does |
|---|---|
| Disable Firebase Analytics | Stubs the single dispatcher that all 28 Firebase Analytics event paths funnel through. Kills event uploads to app-measurement.com, user ID tracking, and Visual Elements interaction forwarding. |
| Disable Primes telemetry | Stubs ClearcutMetricSnapshotTransmitter's upload method. Kills all Primes/Clearcut performance telemetry (network timing, memory, battery, jank, crash traces) under log source LABS_WHISK_ANDROID_PRIMES. |
| Disable CUI timers | Stubs the CUI channel handler. Prevents 51 user-flow timers (generation, sign-in, downloads, Google One purchases) from firing and blocks Google One intervention triggers. |
| Remove Google One upsells | Stubs GoogleOneFlowActivity.onCreate to immediately finish(). Prevents subscription/upgrade/storage-purchase UI from ever rendering — every launch behaves as an instant user-cancel. |
| Disable Google One API | Stubs the Google One Pigeon API handler (flutter_googleone channel). All 9 methods return null. Complementary to the upsells patch. |
| Remove Workspace upsell | Stubs WsRouterActivity.onCreate to finish(). Prevents the Google Workspace business signup/upgrade flow from rendering. |
| Disable push notifications | Stubs the Google Notifications Platform (Chime/GNP) push messaging plugin. No device registration, no inbox fetch, no local notification creation. |
| Disable HATS surveys | Stubs the Google HATS survey plugin. No surveys are ever presented or requested. |
| Remove Google Play surveys | Stubs SurveyActivity.onCreate to finish(). Prevents the Google Play in-app survey overlay from rendering. |
| Disable crash reporting | Stubs the crash_info plugin. Crash report URLs return null, debug crash methods are no-ops. |
| Disable feedback channel | Stubs the feedback plugin. Feedback log/screenshot calls return null. |

### Google Photos (`com.google.android.apps.photos`)

| Patch | What it does |
|---|---|
| Fix set wallpaper crash | Guards the media viewer's set-wallpaper launch. When the cropper activity is not resolvable on the installed build, the intent is re-resolved without the explicit component so the platform's own set-as handler takes it; when nothing can handle it, the launch is skipped instead of throwing `ActivityNotFoundException` and killing the process. |

### Wispr Flow (`com.wispr.flowapp`)

| Patch | What it does |
|---|---|
| Voice input method | Registers Wispr Flow as a system Voice Input method (Settings → Voice input). A keyboard mic press opens the usual dictation bubble; text is inserted via Wispr's accessibility service. Implementation is an extension service that speaks the platform's `IRecognitionService` binder directly and bridges to FlowService — no app bytecode modified. |
| Disable license check | Removes the PairIP licence check (`com.pairip.application.Application.attachBaseContext` → `LicenseClient.checkLicense`) that otherwise calls `System.exit(0)` when the Play Store is missing. Lets the app run on de-Googled devices / emulators without Play services. |

### Perplexity (`ai.perplexity.app.android`)

| Patch | What it does |
|---|---|
| Raise uploaded image quality | Keeps uploaded images at full resolution (8192 px cap instead of 1080/512/1024) and JPEG quality 100 instead of 80/85. |
| Hide Computer mode chip | Removes the Computer button from the search input bar. Remaining mode chips reflow into its place. |

## Repo layout

```
patches/
  patch-bundle.properties              version + required patcher version
  src/main/kotlin/.../github/          GitHub patches
  src/main/kotlin/.../perplexity/      Perplexity patches
  src/main/kotlin/.../whisk/           Google Flow patches
  src/main/kotlin/.../wisprflow/       Wispr Flow patches
extensions/
  extension/src/main/java/.../wisprflow/  FlowVoiceInputService (extension dex; raw IRecognitionService binder)
scripts/
  SignBundle.java                      Ed25519 signer, mirrors PatchBundleSignature
  WriteBundleJson.java                 writes patches-bundle.json
  make-bundle-json.sh                  wrapper for the above
build.sh                               compile -> dex -> sign -> .mpp
patches-bundle.json                    what the manager reads from main
morphe-signing.pub                     Ed25519 public key the manager pins
CHANGELOG.md
```

## Building

```
./build.sh                              # -> build/morphe-patches-<version>.mpp
scripts/make-bundle-json.sh             # -> patches-bundle.json
```

Requirements (all under `/opt/data/home/.apkmod` on this sandbox):

| tool | path |
|---|---|
| Kotlin 2.5.0 | `lib/kotlin/kotlinc/bin/kotlinc` |
| JDK 17 (class file 61) | `jdk` |
| d8 9.6.0 | `lib/r8.jar` |
| patcher API + BouncyCastle | `lib/morphe-desktop-all.jar` |
| signing key (never committed) | `keystore/morphe-patches.pem` |

## What makes a bundle loadable

Morphe Manager loads patches from **dex**, not class files:

- `classes.dex` must exist and be non-empty, or the manager rejects the bundle with
  `Patch bundle is missing dex entries` before it can list anything.
- `META-INF/morphe/patch-classes` lists one `*PatchKt` FQCN per line after
  `version=1` / `max-class-file-version=61`.
- Class files must be Java 17 (`61`). The manager's own classes are `65` and run on JDK 21,
  but bundles compiled above 61 are rejected.
- The manifest needs `Patcher-Version`; a bundle declaring a newer patcher than the manager
  ships is refused rather than silently mispatching.
- The signature is Ed25519 over the whole archive, appended as a zip comment, verified by
  `PatchBundleSignature`. Unsigned bundles install only while a source has no pinned key —
  the first signed bundle pins it permanently.

## Signing key

The private key lives at `/opt/data/home/.apkmod/keystore/morphe-patches.pem` (mode 0600) and is
never committed. `morphe-signing.pub` holds the public half — rotating it requires users to
re-trust the source.