# Research log

## Target evidence

The supplied single arm64 APK is com.google.ar.lens 1.18.250731009, version code
250731009, minimum SDK 23, target 36. SHA-256 of the input is
`0d98603a14745ea2c58d9e216d52ad3a5586fe70877b71c43ad518ac90b6aeac`.
Build Tools 36 apksigner verified the signing certificate with SHA-256
`debacca80bc71aa7df5f0ffb769f36207ea0ae36180197b61d2667e9b98b4b8e`.

* aapt dump xmltree shows MAIN/LAUNCHER and SEND for image/jpeg and image/png on
  com.google.vr.apps.ornament.app.lens.LensLauncherActivity. It is exported,
  noHistory and excluded from Recents. A separate Ornament MainActivity has
  MAIN without LAUNCHER. Neither a camera permission nor a location permission
  is requested. A camera hardware feature alone confers no capture permission.
* dexdump -d shows the launcher directly extends Activity. onCreate(Bundle)
  calls super, checks device state and app version, then on one path examines SEND,
  image/ and STREAM and starts an asynchronous task. A static URI helper decodes
  and transforms bitmaps. onResume() can initialize LensApi, resume it, read
  STREAM and check post-capture or ordinary availability. onPause() can call
  LensApi.onPause(). Redirecting only a final button or only onResume is too late.
  The SDK has LensImage, BinderBitmap, pending-intent paths, google://lens,
  googleapp://lens and references to com.google.android.googlequicksearchbox
  and its GsaPublicContentProvider. This is a launcher with real preprocessing.
* Network, boot, wake, GServices and advertising ID permissions, the custom
  OemStickersApplication, measurement receiver/services, Primes LifeboatReceiver
  and Phenotype components imply potential background activity. Static presence
  does not prove collection or characterize packet contents.
* The other input, com.google.android.googlequicksearchbox 17.66.12.ve.arm64
  (301820578, min API 30, arm64-v8a/armeabi-v7a), exceeded the 32 MiB attachment
  transfer limit. Its DEX and splits were unavailable. The evidence supports
  delegation of native camera/search/results to the Google side. Exact ownership
  of frames, processing, transmission and rendering, standalone fallback, account
  and Play Services requirements remain unverified. No hook is claimed there.
  Changing shared Google app networking could affect unrelated search, voice
  or Discover. Native Lens needs a compatible implementation outside this APK.
  Re-signing changes identity and may break app-to-app trust and API access.
* ADB listed no devices. No emulator or /dev/kvm was present. These findings
  are static unless explicitly labelled as a network or host test.

## Framework

Inspected the supplied MorpheApp snapshots and upstream plugin source. The
[latest stable release](https://github.com/MorpheApp/morphe-patcher/releases/tag/v2.9.2)
matched patcher f6c415d and Maven Central's stable version during this audit.
Newer development coordinates are not selected. The documentation b3bc424
points to the patcher guides. The template, patches 99002f1 (including Jam's
manifest integration), and [plugin 2.3.1](https://github.com/MorpheApp/morphe-patches-gradle-plugin/tree/v2.3.1)
establish these contracts.

* Kotlin patch { } has named selectable entries, anonymous dependencies,
  Compatibility, AppTarget and optional categories. Use resourceXml for binary
  manifest edits. Match the actual class, types, calls and strings in order.
  The patcher can validate uniqueness. Never identify an obfuscated helper by
  its short name alone.
* The plugin compiles an Android extension to DEX (.mpe), embedded by
  extendWith. buildAndroid adds Android DEX to the JVM .mpp and supports
  optional bundle signing. Desktop 5a8a848 includes a local .mpp picker.
  Manager f0426d5 and template metadata distinguish patch sources, patch
  lists and release information. A feed needs real URLs and version metadata.
  We ship a local bundle and source, with no fictitious hosted feed.
* See THIRD_PARTY_NOTICES.md for licensing. The original package must be obtained
  independently. No target code was copied into this repository.

## CircleToSearch audit

The upload was too large to transfer. Retrieved [AKS-Labs/CircleToSearch
e78ef73028bcd4f9a53abe74df87c832fcde1beb](https://github.com/AKS-Labs/CircleToSearch/tree/e78ef73028bcd4f9a53abe74df87c832fcde1beb)
from GitHub, matching the supplied revision. Source review covered the
following feature paths, not a runtime certification of this application.

| Source below app/src/main/java/com/akslabs/circletosearch | Findings and reuse decision |
|---|---|
| data/SearchEngine.kt, utils/UIPreferences.kt | Ordered and preloaded engines, including chat engines. Persist stable choices only. No preloading or parallel tabs. |
| utils/ImageSearchUploader.kt | Scales to 1600 px, JPEG 90, base64, generates same-origin HTML. Yandex decodes bytes and posts a JPEG Blob, then combines cbir_id and sizes.orig.path. Bing posts multipart cbir=sbi and imageBin. Google Lens posts encoded_image and dimensions. TinEye expects query_hash from form data. Reuse the first two wire formats with a restrictive native transport. These are website contracts. |
| ui/CircleToSearchScreen.kt, WebViewActivity.kt | Upload-page generation and loadDataWithBaseURL in the screen. JavaScript, DOM storage, file access, third-party cookies and diagnostics including cookie logging in image-search code warrant exclusion. The separate privacy web search uses different settings. No injected browser code, result scraping, cookie forwarding or diagnostic URLs here. |
| ui/components/GoogleLensHelper.kt | Grants temporary URI reads with ClipData and tries multiple packages and a chooser. Avoid package fallback and logging. Keep the native launcher private. |
| utils/ImageUtils.kt, StorageUtils.kt, CameraCaptureContract.kt | Bounds-first sampling, orientation correction, rectangle crops, thumbnail fallback, PNG cache files and explicit deletion. Reuse bounded scaling and cropping ideas. Do not share cache paths, delete unrelated caches or pass original files to providers. |
| CircleToSearchAccessibilityService.kt, OverlayActivity.kt, utils/InstantOcr.kt | Screenshot and scan state are coordinated with the overlay, including language changes. Avoid accessibility and screen recording permissions. Accept screenshots through the ordinary share or picker route. |
| utils/QrScanner.kt | ZXing core 3.5.4 with RGBLuminanceSource, multi-format, inversion and multiple regions. Reuse a single-code local pass without logging, link launches or Wi-Fi actions. |
| OCR-translation | Native translator-rs, UniFFI/JNA, MNN/PP-OCR, Bergamot, model catalogue, download and language assets, ABI-specific builds. This is a separate native/model supply chain. Accuracy depends on language and script, downloads cost storage, CPU and RAM are significant. Require model licence review, offline tests, opt-in verified model downloads and supported ABIs before integration. No mandatory Google OCR runtime. |

## Provider checks

[Official Yandex image help](https://yandex.com/support/images/en/loaded-image.md)
describes image upload. A direct HTTPS test from the build machine sent a
locally generated 384×384 color grid without source metadata. The response was
HTTP 200 with cbir_id and an HTTPS avatars.mds.yandex.net original path. The
constructed result URL returned 200 and the Yandex Images title. No user
photos or APK bytes were used. This does not prove accuracy, stable API
access, regional availability or how a device browser handles navigation.

[Bing Visual Search](https://www.bing.com/visualsearch) resolved to Microsoft's
product page. GET of the form target redirected to Bing Images. That alone
does not verify POST or anonymous access. [TinEye terms](https://tineye.com/terms)
restrict automated searching and unapproved applications, and commercial
access requires their API. Omit automated submission. Google support returned
a rate limit during this check. Retain the installed native route, without
assuming a public Google Lens upload API.

## Implementation follow-up

A second Yandex check used the project's Java uploader directly on the JVM
with the synthetic chart. The ID/path checks and result HTTP 200 passed.
A separate synthetic multipart POST to Bing's form route returned 302 and
a relative /images/search link with view, insightsToken, FORM, vsimg and iss.
The Bing adapter requires that search path and token on the exact HTTPS
www.bing.com origin. Neither probe validated device rendering. The TinEye
direct adapter was deliberately omitted after inspecting the website terms.
