# MobiOffice analysis

## Supported build
- Package: `com.mobisystems.office`, version `17.0.61953` (version code `61953`), Android 10 / API 29+, target SDK 37.
- Verified original: APKCube APKS `MobiOffice-Word-Sheets-PDF_17.0.61953_apkcube.apks` (SHA-256 `ec01788af285b4c78cdfe263c7667f2cfaafe1d53b8b8cfed65dd47217d1a5f7`), containing `base.apk` (SHA-256 `f7c4c2c923e214fcc661ab4f4cc1c63051d8b88cd2c34f2ee6970070212509cc`) plus the ARM64, language and density splits.
- Verified universal original: APKMirror APKM `com.mobisystems.office_17.0.61953-61953_4arch_6dpi_24lang_7088508f65ac9c5b35b7d0b5600c0406_apkmirror.com.apkm` (SHA-256 `764a0922c8202972a41c9d83108617baadf32786a3775102d39631ca80895f1d`), containing `base.apk` (SHA-256 `0c9b585d172b3ff942eed5b4f38d6cf798c3d0bf24a44003fe8b66481a2e983e`) plus ARM64, ARMv7, x86, x86_64, language and density splits. It has the same version code and eight identical DEX files, but its manifest needs Android 12L / API 32+.
- The APKCube archive has only ARM64 native libraries. The patch changes only DEX code and leaves every native library untouched, so all four ABIs are declared. ARMv7, x86 and x86_64 have not been tested on a device or emulator.
- All eight base DEX files (`classes.dex` through `classes8.dex`) are verified by exact SHA-256 before any edit; the hashes are in `MobiOfficeBuild.dexSha256`. `classes.dex`, `classes6.dex` and `classes7.dex` contain the edited classes before patching.

## Root cause
MobiOffice 17.0 is R8-obfuscated in the license layer. The renamed `SerialNumber2` class is `Lyve`: its `g` boolean is the premium state and its `x` field is the renamed `PricingPlan` class `dad`. `LicenseLevel` keeps its name but its enum constants are `a` (free), `b` (pro) and `c` (premium). `SerialNumber2Office` still exposes the premium checks, and `GoPremium` still runs the purchase and trial checks.

Comparing the reference mod `MobiOffice-Premium-v16.5.60515_build_60515-Mod_v2.apk` with the APKPure 16.5 original showed how the reference unlocks premium: it inserts `const/4 dest, true` after every `iget-boolean SerialNumber2.g` read (112 reads in 16.5), normalizes the license level and pricing plan to premium, hides the trial state and disables the Go Premium purchase checks. The reference also contains unrelated ad, analytics and anti-tamper changes (`PinkiePie`, `com/google/Application`, disabled trackers); those are intentionally not part of this patch.

## Patches
- **Unlock premium** — unlocks MobiOffice Premium and removes paywall restrictions. Selected by default: yes.
  - Inserts `const/4 dest, 1` after every read of `Lyve.g` (110 reads in 67 classes in this build), so all premium checks see the premium state regardless of the stored license.
  - `LicenseLevel.<init>` stores `2` as `_oldLicenseType` and `LicenseLevel.d()` returns `2`.
  - `LicenseLevel.a(String)` is left unchanged. `Lyve.U()` reads the internal `testActivation` setting through it. If it returned premium for a missing setting, `Lyve.V()` would set a `TEST` license, show a "Test premium set" toast and skip the stored license on every load. The reference mod does change this parser, but also inverts the check in `SerialNumber2.X()` (now `Lyve.V()`) to avoid that.
  - `dad.j(LicenseLevel, Map)` returns the premium constant, and `dad.e(String)` returns `"yes"`. The map getter is used by premium feature checks, the font-pack availability check, a diagnostic report (`b1`) and the license response handler (`uve`), which therefore sets premium after every response it handles.
  - `SerialNumber2Office.isLicenseLevelPremium()` returns true; `Lyve.x()` (trial state) returns false.
  - `GoPremium.a.shouldCheckIfPurchased()` returns false and `GoPremium.startAddOnsIfPremiumAndFinish()` returns immediately.

## Validation
- Verified: `MOBIOFFICE_TEST_ARCHIVE=/absolute/path/to/MobiOffice-Word-Sheets-PDF_17.0.61953_apkcube.apks ./gradlew build generatePatchesList --no-daemon` checks all eight DEX hashes, finds all 110 flag reads in 67 classes, applies the edits and verifies every forced read and the replaced method bodies. Synthetic tests cover malformed targets, rejected inputs, already patched inputs and preservation of unrelated methods. The same tests pass with the universal APKM. Morphe Desktop applied the patch to both originals, rebuilt and signed the APKs, and kept all four ABIs of the universal one; 69 classes changed (67 flag-reading classes plus `LicenseLevel` and `dad`), and the edited methods in the rebuilt DEX were inspected.
- Not verified: installation, startup, Premium status/labels, paywall disappearance, PDF/font/add-on features and persistence on a device or emulator are pending. No device test has been run. Other ABIs have not been tested.

## Testing an update
```sh
MOBIOFFICE_TEST_ARCHIVE=/absolute/path/to/original.apks ./gradlew test --rerun-tasks
```

After an update, locate `com.mobisystems.registration2.SerialNumber2Office`, the `LicenseLevel` enum and the `PremiumFeatures` enum; the R8-renamed license state class is the type of the static instance used by `SerialNumber2Office.isLicenseLevelPremium` (currently `Lyve`), and its pricing-plan type is `dad`. Recheck the number of premium boolean reads, the enum constant fields, the pricing-plan map getter callers, the trial method and the two Go Premium checks before changing the pinned hashes and tests.
