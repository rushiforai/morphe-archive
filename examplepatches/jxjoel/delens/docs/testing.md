# Testing

## Automated checks

Use the JDK and SDK in README.md. The default test targets do not submit
images to providers. First-time dependency resolution needs the network.

```sh
./gradlew clean :patches:generatePatchesList :patches:test :extensions:extension:testDebugUnitTest
python3 tools/check-bundle.py
```

Test the real local bundle using your own **unmodified** APK outside the
repository. Compare the digest first. Keep the testing environment private.

```sh
export LENS_APK="/absolute/path/to/original-lens.apk"
sha256sum "$LENS_APK"
"$ANDROID_HOME/build-tools/37.0.0/apksigner" verify --print-certs "$LENS_APK"
./gradlew :patches:smoke
python3 tools/check-output.py
```

The smoke task imports the .mpp through Morphe's JVM loader, checks the
bundle, enables validation, applies 27 selections including each patch alone and writes unsigned APKs
under patches/build/smoke/. The Python check inspects binary XML, launcher,
permissions, classes, the first injected instruction and ZIP integrity. Use
`./gradlew :patches:clean` to clear generated files after testing. Never
upload that directory or distribute those files.

For reproducibility, run the following in a checkout without a signing key.

```sh
./gradlew clean :patches:generatePatchesList --no-build-cache
cp patches/build/libs/*.mpp build-first.mpp
./gradlew clean :patches:generatePatchesList --no-build-cache
cmp build-first.mpp patches/build/libs/*.mpp
sha256sum patches/build/libs/*.mpp
```

The release timestamp is pinned for this version. The build normalizes the
class index date before Android DEX generation and any signing. Rebuild
comparison covers one toolchain and environment. It does not guarantee the
same digest on every JDK and OS.

## Optional live Yandex probe

This sends a 384×384 synthetic color grid to Yandex, then requests the result
URL once. It uses the production Java Upload, Choice and Providers classes on
the JVM. It cannot verify Android behavior, cookies, TLS configuration on your
phone or the accuracy of suggested results. No real photo is read. Run only
when such a submission is appropriate for the network and service.

```sh
export ANDROID_JAR="$ANDROID_HOME/platforms/android-37.0/android.jar"
export JSON_JAR="$(find "${GRADLE_USER_HOME:-$HOME/.gradle}/caches/modules-2" -name json-20260719.jar -print -quit)"
tools/live-yandex.sh --send-generated-grid
```

## Package and provider checklist

1. Patch the original APK with the defaults. Confirm **DeLens** and
   `app.lensenhanced.delens` in the output. Try installing with Lens present
   and on a device where Lens was already removed for user 0 only. Confirm
   both icons launch independently when Lens is present. Try another unique
   ID with the option edited. Each should have its own settings.
2. Repatch with only **Change package name** unticked. Check the original
   Lens label and `com.google.ar.lens`. Install on a device with no
   conflicting package or update a same-key patched build. A per-user removal
   of a Google-signed system package is insufficient.
3. On each install, check that a fresh launch selects Google Lens. With
   Strict privacy mode on, capture or share a local image, crop it and check
   no transfer before Search. Tap Search with Google Lens. Confirm only
   the crop reaches the Google app. With no compatible receiver, expect an
   error and no fallback.
4. Choose Yandex Images under Settings → Default destination, relaunch,
   crop and tap Search once. Confirm a single upload, Custom Tab results
   and the same image and crop on return. Check a saved provider survives
   a same-ID, same-key update.

## Manual release gate

Record OS, ABI, original and candidate digests, patch selections, app versions
and pass/fail results. Use an authorized test phone and disposable fixtures.
Run on stock Android and GrapheneOS with no Google software, then with
sandboxed Play Services and with the Google app. Include a signed-out device.
Keep another stock device for baseline comparison if re-signing conflicts.

- [ ] Import the local file into Desktop. Inspect fifteen experimental
  entries, defaults and dependency resolution. Apply to the exact original.
  Also test Android Manager import if the version exposes local import.
  Test a mismatched build and confirm rejection. Do not force compatibility.
- [ ] Install with a local key on a clean arm64 test device. Check cold start,
  resume, rotation, backgrounding, screen lock and restoration after process
  death. No operation should resume an upload or open native Lens by itself.
- [ ] Start PCAPdroid or an equivalent authorized, package-aware capture
  before first launch. Track the Lens UID, any Google and browser UIDs, DNS
  and timing separately. Establish an idle baseline, then test each phase.
  Capture only test data. Use a permitted debugging proxy only where trusted
  normally. Do not disable certificate checks. Record any uninspectable TLS,
  QUIC, encrypted DNS, shared-IP or caching gaps as **unknown**.
- [ ] Exercise MAIN, JPEG and PNG SEND, local screenshot, picker, rejected
  file URI, missing grant, large or malformed file, camera denied, capture
  and cancellation. Keep camera preview open before capture. Strict mode must
  not start Google components or originate pre-consent traffic. Use a trusted
  local document provider to separate picker behavior.
- [ ] Start with Local camera and check light on and off, round shutter,
  preview proportions and return from Downloads. Include a grid and a circle
  at the edges. Compare all four corners in preview and capture in portrait
  and landscape. Check for rotation, stretching, color and field of view.
- [ ] Aim at a QR code and a linear barcode, then pick saved copies of both.
  Confirm chips appear offline and no action runs automatically. Opening the
  chip must be local. Check the explicit Open link action separately.
- [ ] Share a local JPEG or PNG and check that review opens directly.
  Move and resize the crop, change engines, open the gear and verify that
  no upload starts. The switcher should include only patched engines. Tap
  **Search with Yandex** twice quickly. Check for the loading indicator,
  one upload and one results tab without a ready prompt or browser picker.
- [ ] Compare strict Yandex builds with **Allow screenshots** off and on.
  Try a screenshot of review and its settings dialog. The first build
  should protect both windows. The second should allow both where Android
  permits capture. Check the camera screen if that patch is installed.
- [ ] Send a chart with a distinct border, EXIF GPS, device tags and thumbnail.
  Crop off the border. Verify selection, orientation, output dimensions and
  quality. Inspect the actual request body when possible. Confirm JPEG
  sanitation, no border leakage, no original URI and a single chosen provider.
  A hostname trace alone cannot prove what encrypted bytes contained.
- [ ] Test Ask, persistent defaults, override, cleared preferences, unavailable
  providers, no browser and revoked network access. Exercise disconnect,
  timeout, malformed response, 401/403/429, redirection and interruption.
  Confirm errors never open Google, retry or transmit to another provider.
- [ ] With Brave installed and another browser set as default, confirm that
  Brave opens the result. Without Brave, check the default browser. Inspect
  the dark toolbar, close icon, sheet resizing, full-height fallback and
  transitions. Close and verify the image and crop. Repeat after rotation.
- [ ] Interrupt a search before the server replies. Verify that Retry is
  explicit. If launch fails after upload, check that Retry reuses the link.
  Confirm Yandex/Bing results match the fixture. Record additional browser
  requests separately. For TinEye verify no image or identifier
  leaves the selector. Avoid manually submitting an unsanitized file.
- [ ] Verify QR and barcode decoding, compact and black themes, no storage
  permission, no account prompt, no location access and no image history.
  Check Clear image, Google crop URI expiry and app cache in an authorized
  development test. Offline only must expose no online action or INTERNET.
- [ ] Enable Google Lens and strict mode. Select Google Lens, capture, crop
  and tap Search. Confirm the Google app receives just the crop. Also check
  missing receiver handling. Verify the telemetry-only patch retains original
  routing. Compare traffic against baseline. Do not infer all telemetry is
  gone from removal of manifest entries.
- [ ] Record reproducible findings in STATUS.md before widening compatibility.
  Block promotion on premature transfer, unexpected requests or unverified
  high-risk privacy claims. Delete test captures securely after review.

## Appearance checks for dev.5

1. Keep the dev.4 selections and signing key. Check camera framing, torch,
   gallery, launcher, Android sharing and local code chips in both orientations.
2. With a crop selected, change System, Light, Dark and AMOLED and switch
   accents. Confirm the image, crop and provider stay selected and nothing
   is sent. Relaunch and check the saved appearance. Check the Android
   light/dark switch in System mode and Dynamic colour on supported devices.
3. Check legibility in settings, on the code chip, in dialogs and while
   searching. Try large fonts, small displays and disabled system animations.
4. With test data, verify one Yandex upload after Search, the dark Custom Tab
   and return to the same crop. Check Google app handoff if enabled and
   screenshot policy with the original selections.
