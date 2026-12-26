# Updating app support

A request such as “bump Flame to 1.16.0” means validating an exact new app build and updating its patch profile. The app version comes from the original APK. The patch bundle version is managed by the release workflow.

## Start here

1. **Find the original.** Use the supplied APK, XAPK or APKM. If no path was given, check local downloads and any archive path in the app’s analysis. Keep the original outside the repository and extract only what you need into a temporary directory.
2. **Verify the build before editing.** Use `unzip -Z1` to list an XAPK or APKM, and check its base APK and relevant splits. Read the base APK’s binary manifest with an APK manifest reader such as `aapt2 dump badging base.apk`. Record the package, exact version name, version code and minimum SDK. Check the actual `lib/<abi>/` entries across the base and splits. A version name can cover multiple builds and ABI variants. If the requested build or required ABI is missing, identify the exact archive or split needed before doing build-specific analysis.
3. **Open the current implementation and test.** Start with the files below and the most recent bump in Git history. Look in ignored `.work/` for any existing disassembly or analysis tools. Extract and hash the inputs the current patch consumes. Reuse edits for byte-identical inputs after verifying the output. For changed inputs, locate the previous targets by symbol or behavior first and rederive offsets, instructions and expected output hashes.
4. **Update the profile and test together.** Keep compatibility metadata, runtime checks, edits and fixture assertions in sync. Follow the app’s existing approach to retaining older builds. Preserve exact input checks, and keep edits scoped to the app’s package. Then run [validation](#validate-the-bump) and update the app’s analysis record.

Paths in the table are relative to the app’s package under `patches/src/main/kotlin/io/github/wunderwungiel/patches/`. The integration tests live under the matching test packages.

| App | Files to start with | Analysis |
| --- | --- | --- |
| Flame | `flame/UnlockPremiumPatch.kt` (`FlameBuild` and `PremiumEdits`), `flame/SigningCompatibility.kt`, `FlamePatchTest.kt` | [Flame analysis](flame-analysis.md) |
| StepsApp | `stepsapp/StepsAppRelease.kt`, `stepsapp/StepsAppBuild.kt`, `stepsapp/StepsAppSymbols.kt`, `StepsAppPatchTest.kt` | [StepsApp analysis](stepsapp-analysis.md) |
| eduVULCAN | `eduvulcan/EduVulcanBuild.kt`, `eduvulcan/PremiumEdits.kt`, `eduvulcan/MessageEdits.kt`, `eduvulcan/WebMessagesPatch.kt`, `eduvulcan/RefreshEdits.kt`, `eduvulcan/SchoolRefreshEdits.kt`, `eduvulcan/PullToRefreshPatch.kt`, `eduvulcan/BridgeEdits.kt`, `eduvulcan/StartupEdits.kt`, tests in `eduvulcan/` | [eduVULCAN analysis](eduvulcan-analysis.md) |
| Fruit Ninja Classic | `fruitninja/FruitNinjaBuild.kt`, `fruitninja/FixHighRefreshRatePatch.kt`, `FruitNinjaPatchTest.kt` | [Fruit Ninja analysis](fruitninja-analysis.md) |
| Niagara Launcher | `niagara/NiagaraBuild.kt`, `niagara/TouchLockoutEdits.kt`, `niagara/ReturnSpringEdits.kt`, `niagara/FixTouchDelayPatch.kt`, `niagara/CloseToIconEdits.kt`, `niagara/CloseToIconPatch.kt`, `niagara/PremiumEdits.kt`, `niagara/UnlockPremiumPatch.kt`, `NiagaraPatchTest.kt` | [Niagara analysis](niagara-analysis.md) |
| MobiOffice | `mobioffice/MobiOfficeBuild.kt`, `mobioffice/PremiumEdits.kt`, `mobioffice/OriginalDexCheck.kt`, `mobioffice/UnlockPremiumPatch.kt`, `MobiOfficePatchTest.kt` | [MobiOffice analysis](mobioffice-analysis.md) |

## Which ABIs to support

- **Patches that leave native libraries alone** support every ABI in the verified original. If ABIs ship as separate builds, check each build's version code and the hashes of every file the patches read or edit before listing it.
- **Patches that edit or replace native libraries** support ARM64 first. Add ARMv7 where it is worth the separate analysis, and x86 or x86_64 only on request. Each ABI needs its own verified edits and hashes.
- Declare the covered ABIs of a native patch with `availability(arm64Only)` or `availability(armOnly)`, so Manager does not offer it for others.
- Never leave an unpatched library for another ABI in the output of a native patch. Delete the directories from `NativeLibraries.otherAbiDirectories`, so a universal or merged archive still works and the result installs only where the patch applies.
- State in the README and the app's analysis which ABIs have not been tested on a device.

## Worked example — Flame 1.16.0

Start with the APKPure download. The following commands inspect its base APK and native split without modifying the original.

```bash
archive="$HOME/Downloads/Habit+Tracker+-+Flame_1.16.0_APKPure.xapk"
work="$(mktemp -d)"
unzip -Z1 "$archive"
unzip -p "$archive" manifest.json | python3 -m json.tool
unzip -p "$archive" com.aura.streaktracker.apk > "$work/base.apk"
unzip -p "$archive" config.armeabi_v7a.apk > "$work/abi.apk"
unzip -Z1 "$work/abi.apk" | awk -F/ '/^lib\/[^/]+\/.*\.so$/ { print $2 }' | sort -u
unzip -p "$work/base.apk" assets/index.android.bundle > "$work/index.android.bundle"
file "$work/index.android.bundle"
```

The base manifest identifies `com.aura.streaktracker` 1.16.0, version code `99`, minSdk `32` and targetSdk `36`. The archive contains only `armeabi-v7a` native libraries. The existing 1.15.2 profile targets `arm64-v8a`, so the next input for an ARM64 bump is a complete **Flame 1.16.0 ARM64 original**. Read that original’s manifest and hash its files independently. Its build code and file contents may differ from this download.

The supplied base contains Hermes bytecode **v99**, up from **v96** in 1.15.2. Once the intended original is available, check its bytecode version and use a disassembler that supports that format, such as a matching version of `hbc-disassembler`.

1. **Hermes asset.** Disassemble the new `assets/index.android.bundle`. Use the previous profile and disassembly to find each edited function by behavior and callers, including shared bodies and their aliases. Check opcode encodings, function boundaries and control flow on the new build. Recheck both stored boolean states and preserve the original hook and async refresh behavior.
2. **Startup DEX.** Locate the signing compatibility target by its class, method descriptor and callers across the new DEX files. Confirm the file and code-item offset and capture the exact original bytes. If it moved to another DEX, update the path in the patch and test.
3. **Profile and fixtures.** Update `FlameBuild`, `PremiumEdits` and `SigningCompatibility` with the verified metadata, exact edits and original hashes. Independently generate and inspect the expected outputs, including the Hermes SHA-1 footer and DEX SHA-1 signature and Adler-32 checksum, before pinning output SHA-256 values. Preserve instruction boundaries and unrelated bytes. Update `FlamePatchTest` metadata and selector offsets, along with any assumptions about the bytecode format. Verify the patch still validates both files before writing either one.

## StepsApp, eduVULCAN, Fruit Ninja Classic, Niagara Launcher and MobiOffice

- **StepsApp** — update the release profile and matching `AppTarget` from the exact complete original, including the ARM64 and ARMv7 splits. Compare all consumed DEX files, the startup asset and the native libraries against the previous profile. Revalidate the recovered lifecycle DEX, restoration bindings, callback mappings, Premium symbols and replacement native library. Update `StepsAppSymbols` and the real-archive fixtures where targets moved. Exercise both restoration and Premium through the default patch selection.
- **eduVULCAN** — update the metadata and all hashes in `EduVulcanBuild`, then rederive the native patterns in `PremiumEdits`, `MessageEdits`, `RefreshEdits` and `SchoolRefreshEdits` from the [native edit map](eduvulcan-analysis.md#native-edit-map) and the byte ranges in their tests. Keep the three patches independent: verify all eight native hashes and ELF sizes across all patch orders. [Rebuild the refresh hooks](eduvulcan-analysis.md#rebuild-the-refresh-hooks) and compare the linked bytes with `RefreshEdits` and `SchoolRefreshEdits`. Recheck the DEX targets of `StartupEdits` and `BridgeEdits`, the Messages paths found by `MessageCoverageTest`, and the tables that `AppAccounts` and `AppMessages` read.
- **Fruit Ninja Classic** — verify the package, version and build code in `FruitNinjaBuild`, and disassemble `libmortargame.so` from both the ARM64 and ARMv7 APKs to rederive the two constants in `RefreshRateEdits`. Update the patterns, original bytes, replacements, the original/output hashes of each ABI and `FruitNinjaPatchTest`, and run the tests once with each APK. Keep the fallback equal to the threshold × 0.94 and confirm the constants remain read only by that function.
- **Niagara Launcher** — verify that `HomeActivity.onNewIntent` still receives the Home intent, that `HomeActivity` and `LockScreenService` still have the other methods hooked in `TouchLockoutEdits`, and that the manifest declares neither a conflicting activity nor `WRITE_SECURE_SETTINGS` nor a Shizuku provider. `CloseToIconEdits.checkIconSearch` must still accept `CloseAppAnimationView`, and its `onGlobalLayout` must still run the icon search. Find the renamed spring class, field and cancel method in `ReturnSpringEdits` again, starting from the Home handling in `HomeActivity`, and check that `setOverscroll(int)` is still called only while the list scrolls. Recheck the JWT account parser and three-boolean flags target in `PremiumEdits` (the class and method names are R8-renamed). Update `NiagaraBuild`, including the exact DEX hash. Recheck the touch timing and app launches during the closing animation on a Samsung phone, and that apps still close towards their icon, because One UI updates can also break these patches.
- **MobiOffice** — update all eight DEX hashes in `MobiOfficeBuild`, locate the R8-renamed license state (`Lyve`) and pricing-plan (`dad`) classes from `SerialNumber2Office` and `LicenseLevel`, and recheck every premium flag read plus the license level, pricing plan, trial and Go Premium checks in `PremiumEdits` and `MobiOfficePatchTest`. Compare the DEX files of the ARM64 and universal downloads before declaring every ABI. Keep `LicenseLevel.a(String)` returning null for null, so that the test activation check (`Lyve.U()`) stays off.

## Patches backed by the native engine

Use this route only for patches using `shared/native/`.

- Disassemble the exact new library. Verify each target and its callers, register usage, object layout and return convention. Preserve initialization and async behavior. Each signature must match exactly once. Mask only understood variable bits and keep exact expected bytes for each edit.
- For `NativeReplacement.BranchLink`, verify the call site and callee against the ELF executable segments. The current encoder assumes executable file offsets equal virtual addresses. Adapt the mapping if the ELF layout differs. ARM64 is the only implemented native library lookup.
- Add a `NativeBuild` with version, code, ABI, minSdk, original SHA-256, independently verified output SHA-256 and exact edits. Keep existing validated native profiles newest first. When patches share a library, group exact input and output hashes in `compatibleInputs` for identical edits. Use separate profiles when prior patches change the required edits, such as ELF sizes. Validate all patch orders.
- The current compatibility model permits one code per ABI per version. Extend the representation before advertising two codes for the same version and ABI. Multiple input hashes for a single target require separately validated profiles.

## Validate the bump

With JDK 27, run the matching command from the repository root against the original. Use a complete archive when the patch consumes split resources or libraries. The fixture reader accepts APK, XAPK and APKM inputs.

```bash
FLAME_TEST_ARCHIVE=/absolute/path/to/validated-arm64-flame.xapk ./gradlew build generatePatchesList --no-daemon
STEPSAPP_TEST_ARCHIVE=/absolute/path/to/stepsapp.xapk ./gradlew build generatePatchesList --no-daemon
EDUVULCAN_TEST_ARCHIVE=/absolute/path/to/validated-eduVULCAN.xapk ./gradlew build generatePatchesList --no-daemon
FRUITNINJA_TEST_ARCHIVE=/absolute/path/to/validated-fruitninja.apk ./gradlew build generatePatchesList --no-daemon
NIAGARA_TEST_ARCHIVE=/absolute/path/to/niagara.apk ./gradlew build generatePatchesList --no-daemon
MOBIOFFICE_TEST_ARCHIVE=/absolute/path/to/mobioffice.apks ./gradlew build generatePatchesList --no-daemon
```

1. **Check the test results and catalog.** Confirm the app’s external-archive tests ran, including rejected inputs and exact output checks where applicable. Review the generated `patches-list.json` for the expected version, code, ABI and SDK. Reuse the normal bundle under `patches/build/libs/`.
2. **Run Morphe Desktop on the complete original.** Use `./scripts/setup-tools.sh` to verify the pinned Desktop JAR. Set `bundle` to the freshly built `.mpp`, `archive` to the verified original, and `work` to a temporary directory. For example, run Flame’s patch with these arguments.

   ```bash
   java -jar .cache/morphe/morphe-desktop.jar patch \
     -p "$bundle" --exclusive -e "Unlock premium" \
     -t "$work/desktop" -r "$work/result.json" -o "$work/patched.apk" "$archive"
   ```

   Check the patch result and the rebuilt APK’s edited entries. Verify the APK signature and native library packaging if applicable. Use the existing private signing key for a device upgrade and keep signing material out of Git.
3. **Check device behavior and record the results.** Verify installation, startup and each existing patch behavior when a device is available. For Flame, check onboarding, the Pro label, themes and Premium persistence. Add the source and build metadata, hashes, host checks, device checks and pending items to the app’s analysis. Mark device checks pending if they were unavailable.

If committing a version bump, use `bump(<app>): support <version>`, for example `bump(flame): support 1.16.2`. Let Gradle and the [release workflow](releases.md) generate catalogs and release metadata. Publishing is a separate manual action.
