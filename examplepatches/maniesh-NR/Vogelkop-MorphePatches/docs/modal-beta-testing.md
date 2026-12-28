# Opera Beta 105.1.5290.91889 and Morphe Manager 2.12.0

## Workaround for released bundles

Use the full original APKM. In Manager Expert mode turn off **Strip unused native libraries**. After **Proceed anyway**, check the actual patch list. Deselect **Ignore browser boot failures** and **Hide broken installation dialog**, including in restored selections. Leave **Startup diagnostics** enabled. These steps preserve the engine and allow Opera to report boot errors. They cannot add ARMv7 support to a 64-bit-only phone.

## Packaging checks on Modal

The network-isolated Java 25 sandbox used the original 47-APK archive, the host JAR extracted from Manager and the Android frameworks packaged in the same Manager APK. The SHA-256 pins for the archive, host and engine are in the test scripts. The simulated device listed ARM64 first and ARMv7 second. These checks end at the unsigned output.

| Selection | v1.5.0 | v1.6.0 | v1.6.1 |
| --- | --- | --- | --- |
| Each reported option separately | 4 passed | 4 passed | 4 passed |
| Four together | 4/4 | 4/4 | 4/4 |
| Thirteen without the four | 13/13 | 13/13 | 13/13 |
| All seventeen | 17/17 | 17/17 | 17/17 |
| Four with stripping enabled | Engine missing | Engine missing | Engine missing |

With stripping off, all 21 positive runs retained the stock ARMv7 engine and passed ZIP CRC validation. The three negative controls each produced a successful Manager event and an unusable output. The ARM64 folder contains placeholder libraries. Keep **Strip unused native libraries** off. This setting is off by default in Manager 2.12.0.

Manager reports standard output as warnings. All four selected patches completed. The four warnings came from two live score messages, one VPN Pro message and one local appearance message. Ad blocking emitted none. With the two recompiled JVM classes in a development bundle, the same four messages appeared at INFO level and the four-option run had no warnings. This change preserves patch exceptions. The development bundle is for host tests only.

## Release defaults matter

The 17-patch comparison deliberately holds patch names constant. It excludes two old startup hooks. A separate local replay with the same Manager host, stripping off and the default names from each tagged catalog gave different results.

| Bundle | Its own defaults | Defaults plus the four | Startup hooks selected by default |
| --- | --- | --- | --- |
| v1.5.0 | Failed (9 requested) | Failed (13 requested) | Hide broken installation dialog and Ignore browser boot failures |
| v1.6.0 | 8 passed | 12 passed | Hide broken installation dialog |
| v1.6.1 | 7 passed | 11 passed | Neither |

On v1.5.0, Ignore browser boot failures expected two failure announcements in MainLibraryBoot and found three. The failure reproduced without selecting any of the four optional features. This could explain a patching failure with defaults enabled. It does not identify the cause on a phone without its logs. These are catalog results. The Android dialog can override the target restrictions.

## Expert mode and saved selections

The Android app confirmed the v1.5.0 default failure with libraries kept. Its error screen identified Ignore browser boot failures, with two expected calls and three found. On v1.6.0 the Android app offered **9 of 19 selected** after **Proceed anyway** on the experimental version dialog. Searching for “boot” showed **Ignore browser boot failures, Enabled**. The catalog only lists eight eligible defaults. Manager 2.12.0 passes `allowIncompatible` for this dialog in `PatchFlow.kt`. In `PatchBundleInfo.kt`, `patchSequence(true)` includes other versions.

Replaying all nine defaults plus the four reported options through the Manager host failed on that same boot patch on v1.6.0 and v1.6.1. The version metadata alone is insufficient. The development code now reads the actual package and version before resolving either startup fingerprint. On Beta 105 each old patch logs that it is preserving stock behavior and returns before editing bytecode. The checks for supported builds are unchanged.

The development bundle was compiled from the branch Kotlin sources with Kotlin 2.3.20, Manager's host classes and D8, using the repository extensions. It is an unsigned test input. On isolated Modal the host passed 13 positive cases with no warnings. For the seven common defaults and again with the four options added, forcing both old startup patches produced identical per-file DEX SHA-256 values to leaving both off. Both skip messages were required. The stripping control rejected the missing engine. The 75 Python tests and eight Java DOM assertions also passed.

## Analytics failure found in the Android app

With the nine preselected entries and the four optional patches, the first development build failed at **Disable analytics & tracking**. The Android log reported `No matching instructions found` for the constructor of `Lyok;`. The failure occurred in `findInstructionIndicesReversedOrThrow` at the call from `DisableAnalyticsPatch.kt`. This was a separate failure from the boot patch. It did not reproduce in the host run, even with two processors and a 1,198 MiB Java heap.

The second development build (dev2) used the substring index to locate classes, then checked live instructions. Android Manager signed all 13 selections with no warnings. Both startup guards ran. Its 157,477,551-byte export passed v2 signature and packaging checks. However, the Android log counted only **33** rewritten endpoints versus **88** on the host. Six of the ten DEX hashes differed. This build is unsuitable for release.

The third development build (dev3) scans string instructions directly in classes with strings. It only materializes mutable classes containing a candidate, validates the current literal with the existing address rules and preserves normal and jumbo string opcodes. The host test on this exact stock archive requires 88 rewrites. All ten host DEX hashes matched the original successful host run with 13 selections.

In the Android 10 VM, Manager 2.12.0 imported dev3 and processed all 47 modules with stripping off. Manager displayed 13/13 and signed the 157.58 MB output in a run lasting 3 minutes 55 seconds. The log confirmed the four optional features completed, all 88 analytics endpoints were rewritten, and both legacy startup requests left the stock behavior intact. This is a packaging result. The Android VM cannot run the ARMv7 browser engine.

### Independent Android export check

A second fresh Android 10 VM on Modal repeated the dev3 run with the same full input, both default startup requests and the four optional features. Manager reported 13/13, 88 endpoint rewrites and no warnings. The system file picker saved a 157,575,855-byte APK. The following checks ran inside the isolated sandbox.

| Check | Result |
| --- | --- |
| Android apksig, minimum checked API 29 | Verified with APK Signature Scheme v2 |
| All ten DEX entries, compared individually with the 13-selection JVM host output | All SHA-256 values matched |
| Stock ARMv7 engine | SHA-256 matched, uncompressed, 16 KiB aligned |
| Package, version, ABI flags, required splits and ZIP integrity | Passed |
| Native launch, page rendering and restart | Blocked by the device ABI |

The signing key used by Manager was local to the disposable test installation. No release key was needed. The test exported no private binary from Modal.

## Check a Manager export before installing

Run with Python 3.11+ from the repository root. The optional device arguments are read from the intended test device.

    python3 tools/check_beta_startup.py /path/to/export.apk --device \
        "$(adb shell getprop ro.product.cpu.abi)" \
        "$(adb shell getprop ro.product.cpu.abilist32)" \
        "$(adb shell getprop ro.build.version.sdk)"

This checks the package, version code, stock manifest flags, engine digest, compression and 16 KiB ZIP alignment. A passing result cannot establish signature validity, successful engine loading or working browsing.

For the host regression with Java 25, run the following once per release.

    bash tools/test-beta-manager.sh /path/to/manager.apk /path/to/stock.apkm /path/to/bundle.mpp /path/to/patches-list.json

Use the matching catalog. Omitting it skips the two catalog-specific cases. The current gate also requires no warnings, checks forced startup selections and compares DEX digests. Historical releases should fail the new gate. For a single historical selection use `tools/test_beta_manager.py` with `--manager`, `--apkm`, `--bundle` and the desired patch names. The single-run tool prints warnings separately from errors.

## Android validation

On Android 10 x86_64 in Modal, the official Manager application imported v1.5.0 and recognized the original APKM as build 1910506306. Simple mode recommended Beta 104. Expert mode displayed separate architecture and experimental version warnings. The progress report confirmed that libraries were kept. With only Disable live scores by default, Enable ad blocking on first use, Hide VPN Pro banners and Local appearance without daily check-ins selected, Manager reported 4/4 and signed a 157,055,604-byte APK in 3 minutes 33 seconds. The Android report listed four warnings. A copy exported through the system file picker inside the sandbox passed engine SHA-256, ZIP integrity, 16 KiB alignment and stock manifest checks. No browser startup pass is implied.

In a fresh Android 10 Modal VM, Manager imported v1.6.0 and reported 47 modules, the same 98,789,107-byte input and libraries kept. With only the four reported patches selected it displayed 4/4, 100% and signed the APK. The four progress warnings matched v1.5.0. The exported APK was also 157,055,604 bytes. It passed the same packaging checks and Android apksig verified its v2 signature with minimum checked API 29. The verification covers the Manager test signature, separate from repository release signing.

| Four-option export comparison | SHA-256 comparison between v1.5.0 and v1.6.0 |
| --- | --- |
| classes.dex through classes9.dex | All nine matched individually |
| AndroidManifest.xml and resources.arsc | Both matched |
| lib/armeabi-v7a/libopera.so | Matched both exports and stock |

These checks compare individual payloads. They do not establish whole-file identity or test the user's phone. No exported APK or test keystore was added to the repository.

The stock app requests 32-bit ARM. The 18 checked Android 10 through 16 default and Google APIs ARM64 emulator images had empty 32-bit ABI lists. An additional 36 Google images across Play Store, tablet, desktop, TV, Wear and automotive also had empty 32-bit ABI lists. Modal did not offer nested virtualization for the workspace. Do not report a successful browser launch from an x86 emulator or from a foreground process alone.

On compatible hardware, use an isolated test profile. Launch stock first, finish onboarding, render a known page, force-stop the app, reopen and render another page. Repeat with the Manager export. Keep diagnostic logs private. If the splash persists, compare the first engine error, the installed ABI and the startup diagnostics before changing browser boot behavior.

### Recheck on a dedicated device

For each installation, unlock the test device and complete onboarding. Run the following with an explicit adb serial. The command force-stops Beta twice and opens two local tabs. It does not install anything or clear browser data.

    python3 tools/beta_browse.py DEVICE_SERIAL

The probe checks the ABI and installed version, starts the launcher, then opens a loopback page over adb reverse. Each run requires a new callback after two animation frames on a visible document with a laid-out heading. The main process must remain the same and foreground during each attempt. The server listens only on localhost. No external site, URLs from browser history or account details are needed. The probe does not check the pixels, Internet connectivity or onboarding. The Modal x86 device was rejected at the ABI check. Native execution remains pending.
