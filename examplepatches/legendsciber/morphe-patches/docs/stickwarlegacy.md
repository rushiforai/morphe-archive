# Stick War: Legacy — Remove Google Play Requirement

Complete technical documentation for the `stickwarlegacy` patch in this repository.

## Target

| Field | Value |
| --- | --- |
| Patch name | `Stick War: Legacy Remove Google Play Requirement` |
| Default enabled | Yes |
| App | Stick War: Legacy (`com.maxgames.stickwarlegacy`) |
| Supported version | `2026.1.3480` (version code `2026004480`) |
| APK / XAPK constraint | ARM64 (`arm64-v8a`) XAPK/merged APK containing the original native libraries |
| App min / target SDK | 32 / 36 |
| Compatibility constants | `patches/src/main/kotlin/app/stickwarlegacy/patches/shared/Constants.kt` |

The patch removes the PairIP startup, signature and Google Play license gates so a re-signed sideloaded APK launches without Google Play services. It preserves the Unity player, IL2CPP, Play Asset Delivery service, Discord integration and other manifest components. It does **not** unlock in-app purchases, remove ads or modify billing behavior.

## Repository layout

The extension follows the same layout convention as `okish-morphe-patches`: extension source lives under `extensions/<name>` with its own `build.gradle.kts` and manifest, while the shared R8 rules live at `extensions/proguard-rules.pro`.

```text
patches/src/main/kotlin/app/stickwarlegacy/
  patches/shared/Constants.kt
  patches/license/Fingerprints.kt
  patches/license/RemoveGooglePlayRequirementPatch.kt
  patches/license/ManifestTransformer.kt
  patches/license/PairIpFieldData.kt
  patches/license/NativeLibraryPatcher.kt
patches/src/main/resources/stickwarlegacy/native_patches.bin

extensions/proguard-rules.pro
extensions/stickwarlegacy/
  build.gradle.kts
  src/main/AndroidManifest.xml
  src/main/java/app/morphe/extension/stickwarlegacy/PairIpBridge.java
  src/main/java/androidx/test/core/app/InstrumentationActivityInvoker$*$c20200603*.java   (9 files)
  src/main/java/com/discord/socialsdk/AuthenticationActivity$c20200603*.java               (2 files)
  src/main/java/com/google/android/gms/nearby/exposurenotification/WakeUpService$c20200603*.java  (1 file)
  src/main/java/com/google/android/play/core/assetpacks/AssetPackExtractionService$c20200603*.java (2 files)
  src/main/java/com/unity3d/player/UnityPlayerActivity$c20200603*.java                     (6 files)
  stubs/                                                                                   (7 compile-only type stubs)

docs/stickwarlegacy.md
```

### Patch execution flow

1. `stickWarRemoveGooglePlayRequirementPatch` is a `bytecodePatch` with `dependsOn(removePlayLicenseManifestEntriesPatch)` and `extendWith("extensions/stickwarlegacy.mpe")`.
2. The dependency is a `resourcePatch` that validates the package version code, transforms `AndroidManifest.xml` and repairs the three native libraries.
3. The extension module is auto-discovered by the Morphe settings plugin under `extensions/`, compiled to `extensions/stickwarlegacy.mpe` and bundled into the `.mpp` as a resource with the same path. `extendWith` loads that precompiled DEX and merges its classes into the patch context.
4. The bytecode patch then adjusts PairIP classes and field data, as described below.

## PairIP changes

Stick War: Legacy `2026.1.3480` is wrapped with Google Play's PairIP protection.

| PairIP element | Normal behavior | Patch action |
| --- | --- | --- |
| `AndroidManifest.xml` | Declares `com.pairip.application.Application`, `com.android.vending.CHECK_LICENSE` and `com.pairip.licensecheck.LicenseActivity` | `ManifestTransformer` removes the license permission and license activity after validating the package and application class. |
| `com.pairip.StartupLauncher.launch()` | Runs the encrypted startup VM program `CBttRjd99bKd7P3L`; called from static initializers before `Application.attachBaseContext()` | First instruction replaced with `return-void`. |
| `com.pairip.VMRunner.<clinit>()` | Loads `libpairipcore.so`, which performs native signature/integrity checks and crashes a repacked APK | First instruction replaced with `return-void` so `libpairipcore.so` is not loaded. |
| `com.pairip.VMRunner.invoke(String, Object[])` | Executes the requested encrypted VM bytecode asset | Replaced with a stub returning `null`. |
| `com.pairip.application.Application.attachBaseContext()` | Calls `VMRunner.setContext`, `SignatureCheck.verifyIntegrity`, `LicenseClient.checkLicense`, then the real `Application.attachBaseContext` | Call order is validated; the signature-check and license-check calls are replaced with `nop`; `setContext` and the real wrapper call remain. |
| Encrypted static `String` fields | Decrypted into 32 holder classes by the PairIP startup program | 1532 field values from `PAIRIP_STRING_FIELDS` are encoded directly into the holder classes by `restorePairIpFields()`. |
| Reflected lifecycle `Method` fields | Populated by PairIP startup so instrumented methods can invoke moved callback bodies | 20 fields in 4 holder classes are restored from `PAIRIP_METHOD_FIELDS` using `Class.getDeclaredMethod` during `Application.<clinit>`. |
| PairIP-hardened native libraries | Encrypted `DT_INIT` decrypts protected regions, restores removed `JUMP_SLOT` relocations and validates the Play signature | `NativeLibraryPatcher` applies offline byte patches, rebuilds relocation/symbol tables and neutralizes `DT_INIT`. |

### Field restoration details

`PairIpFieldData.kt` is generated from the runtime snapshot of PairIP-populated fields:

- `PAIRIP_STRING_FIELDS: Map<String, Map<String, String>>` — 32 holder class descriptors, 1532 `String` fields. During patching each field's initial value is replaced with `ImmutableStringEncodedValue`.
- `PairIpMethodField(holderClass, fieldName, targetClass, targetMethod, parameterDescriptors)` — 20 entries across 4 static `Method` holder classes. `restorePairIpFields()` injects a private static method `restorePairIpFields()` into `Lcom/pairip/application/Application;` and inserts a call to it at index 0 of the existing `Application.<clinit>`.

For each method field the generated smali resolves the target class with `const-class`, builds its parameter `Class[]`, calls `getDeclaredMethod` and stores the result in the holder's `static java.lang.reflect.Method` field. The restored fields are needed by the app's PairIP-instrumented lifecycle methods (which otherwise invoke `Method.invoke` on null).

### Recreated PairIP callback extension

The PairIP startup asset `assets/CBttRjd99bKd7P3L` contains an embedded DEX (at file offset `0x1239c`, 13036 bytes) with 20 synthetic callback holder classes. Normally the startup VM loads them. Because the startup program is disabled, they are recreated as ordinary Java sources in `extensions/stickwarlegacy` under their original package and class names. The descriptors are resolved by `getDeclaredMethod` in the restored `Method` fields, so the exact class names, static method names, parameter types and return types must be preserved.

Groups and target methods:

- `androidx.test.core.app.InstrumentationActivityInvoker$BootstrapActivity$c2020060317/18/19` — `onCreate`, `onDestroy`, `onResume`
- `androidx.test.core.app.InstrumentationActivityInvoker$EmptyActivity$c2020060317/18/19` — `onCreate`, `onDestroy`, `onResume`
- `androidx.test.core.app.InstrumentationActivityInvoker$EmptyFloatingActivity$c2020060317/18/19` — `onCreate`, `onDestroy`, `onResume`
- `com.discord.socialsdk.AuthenticationActivity$c2020060317/18` — `onCreate`, `onResume`
- `com.google.android.gms.nearby.exposurenotification.WakeUpService$c2020060317` — `onBind`
- `com.google.android.play.core.assetpacks.AssetPackExtractionService$c2020060317/18` — `onBind`, `onCreate`
- `com.unity3d.player.UnityPlayerActivity$c2020060317` through `c2020060322` — `onCreate`, `onDestroy`, `onPause`, `onResume`, `onStart`, `onStop`

Each class extends the same framework base (`Activity` or `Service`) as the original PairIP holder and exposes the same `public static` / `public static final` method descriptors. Extra constructors added by `javac` are harmless because the application only resolves the named static methods.

#### `PairIpBridge`

The recreated bodies must call synthetic helper methods and read/write fields on application classes that are not on the extension's compile classpath (and some helpers live in the APK's unnamed package). `PairIpBridge` handles this at runtime:

- `callStatic(...)` / `callStaticThrowing(...)` — resolves a declared static method by name and compatible argument types, unwraps `InvocationTargetException` and rethrows the original target exception (preserving `ActivityNotFoundException` and `IntentSender.SendIntentException` catch paths).
- `newInstance(...)` — matches and invokes an application constructor (`androidx.core.view.d`, `qs2`, `zzr`, `UnityPlayerForActivityOrService`).
- `getField`, `setField`, `getStaticField` — reads/writes public application fields reflectively.
- Argument matching handles subclasses/interfaces and boxes/unboxes primitive parameters (`boolean`, `int`, etc.).

#### Cleanup relative to the original embedded DEX

The APK's minSdk is 32, so unreachable compatibility branches in the original bytecode were removed from the recreated Java sources:

- The API < 30 `WindowInsetsCompat` legacy controller branches (`rh0`, `qh0`) in `AuthenticationActivity$c2020060317.onCreate` are gone; the API 30+ `androidx.core.view.d` path is always used. The API 28 guard around layout-params handling is also unnecessary on API 32+.
- The no-op `Checks.a` field read and discarded `getClass` probe in `InstrumentationActivityInvoker$BootstrapActivity$c2020060319.onResume` were removed; the real pending-intent flow is unchanged.
- The extension is now source, not a checked-in prebuilt `.dex` resource.

#### Compile-only application stubs

The extension's method descriptors reference the app's own classes (`InstrumentationActivityInvoker$BootstrapActivity`, `AuthenticationActivity`, `AssetPackExtractionService`, `UnityPlayerActivity`, etc.), which are not compile dependencies. `extensions/stickwarlegacy/stubs/` contains minimal empty type declarations with exactly those binary names. `build.gradle.kts` registers `compileStubs` and `stubsJar`, adds the jar as `compileOnly`, and never packages the stubs in the extension DEX. R8 rules in `extensions/proguard-rules.pro` keep the callback holder names/methods and suppress missing-class warnings for the application descriptors.

## Manifest transformation

`ManifestTransformer.transform()` validates and edits the decoded `AndroidManifest.xml`:

1. Root must be `<manifest>` with package `com.maxgames.stickwarlegacy`.
2. `<application android:name>` must be `com.pairip.application.Application`.
3. Removes the single `<uses-permission android:name="com.android.vending.CHECK_LICENSE"/>`.
4. Removes the single `<activity android:name="com.pairip.licensecheck.LicenseActivity"/>`.
5. Checks that each expected entry was found exactly once; missing/duplicate entries abort the patch with an exception.

No other permissions, activities, services, providers or metadata are removed.

## Native library repair

`NativeLibraryPatcher` patches three ARM64 ELF shared libraries inside the APK:

| Library path | Original SHA-256 | Byte diff ranges | Changed bytes | Recreated `JUMP_SLOT` relocations |
| --- | --- | ---: | ---: | ---: |
| `lib/arm64-v8a/libunity.so` | `2f8fe61dac7b1e28cfc2fce3525a849d49144a0f0954b190b76fed54f75cc096` | 466 | 93,522 | 200 |
| `lib/arm64-v8a/libil2cpp.so` | `a104a9a32d0b55334680f9b96ecac0904f14dfc52051cbb176dac433737e659e` | 357 | 101,885 | 200 |
| `lib/arm64-v8a/libdiscord_partner_sdk.so` | `1a7c79ead1901fc01fe77477e8782f189e1286d0c7be10b8b388f9fe6be8e44a` | 221 | 52,369 | 185 |

The original-library SHA-256 is checked before any write; an unexpected library/version fails with `PatchException`.

### What the repair does

1. Copies the decrypted code/data bytes recovered from the original signed app's runtime memory into the original ELF file at exact file offsets.
2. Reconstructs the dynamic linking metadata that PairIP stripped:
   - appends new `.dynsym`, `.dynstr`, `.gnu.version` and `.rela.plt` contents in a new appended `PT_LOAD` segment with `PF_R` permissions;
   - appends new symbol entries for the recreated jumps and a `JUMP_SLOT` (`R_AARCH64_JUMP_SLOT = 0x402`) relocation per slot;
   - updates `DT_SYMTAB`, `DT_STRTAB`, `DT_STRSZ`, `DT_VERSYM`, `DT_JMPREL` and `DT_PLTRELSZ` in the `PT_DYNAMIC` table;
   - adds a new program header and extends the table, adjusting `e_phnum` and `PT_PHDR` size fields.
3. Neutralizes PairIP's encrypted `DT_INIT` routine: preserves the leading `BTI C` landing pad (`0xd503245f`) and writes `RET` (`0xd65f03c0`) at `DT_INIT + 4`, so the routine becomes a plain return.

The resulting libraries are larger than the originals due to the appended metadata segment and page alignment.

### Native patch resource format

`patches/src/main/resources/stickwarlegacy/native_patches.bin` is read by `NativeLibraryPatcher`; all integers are little-endian:

```text
magic                   4 bytes   "SWNP"
version                 u32       currently 1
libraryCount            u32       currently 3
repeat libraryCount:
  pathLength            u16
  path                  pathLength bytes, UTF-8 ("lib/arm64-v8a/...")
  bytePatchCount        u32
  repeat bytePatchCount:
    fileOffset          u32
    length              u32
    bytes               length bytes
  relocationCount       u32
  repeat relocationCount:
    slotVirtualAddress  u64
    symbolType          u8        (STT_FUNC=2 or STT_OBJECT=1)
    nameLength          u16
    symbolName          nameLength bytes, UTF-8
```

Unknown magic/version, out-of-range byte patches, missing dynamic tags/symbol table or unexpected `DT_INIT` prologue abort the patch.

## Known behavior and limitations

- PairIP's startup VM and `libpairipcore.so` are not executed; `libpairipcore.so` and the VM bytecode assets remain present in the APK unchanged.
- `VMRunner.invoke` returns `null` for all remaining PairIP-virtualized call sites. There are 20 non-PairIP call sites in the original dex (including `androidx.work` diagnostics/worker paths, Discord WebRTC network monitor, ads offline buffering/posters, Play appupdate/assetpacks internals, Unity notification classes, `HFPStatus`, EssentialKit `HtmlImageGetter`, FMOD audio manager, obfuscated app classes, and AndroidX test invoker receivers). Those optional methods are now no-ops/null-returning; core launch, Unity/IL2CPP rendering, audio, Discord presence SDK, server-time sync and main menu flow have been verified on device.
- PairIP field data and callback class names are version-specific (`$c20200603...`). The patch deliberately rejects other version codes and native library hashes.
- The patch does not spoof Google Play licensing to other components and does not alter Google Play Billing/IAP or ad logic.

## Build

Requirements: JDK 17 or 21 (JDK 21 used for local verification) and an Android SDK with platform 36 and build-tools 36.0.0 for the extension module.

```bash
./gradlew :patches:buildAndroid
```

Output: `patches/build/libs/patches-<version>.mpp`. The extension module is built automatically through the Morphe settings plugin; its artifact is placed at `extensions/stickwarlegacy.mpe` in the patch bundle. `patches-list.json` and the generated README patch section are maintained by the release workflow and should not be edited manually.

## Verification performed

Built `.mpp` was applied to the merged XAPK APK for `com.maxgames.stickwarlegacy` `2026.1.3480` with Morphe Desktop 2.7.0, signed and installed over ADB on an arm64 Android 16 (API 36) device:

- App process stayed alive and `com.unity3d.player.UnityPlayerActivity` remained the top resumed activity.
- Logcat showed Firebase initialization, `IL2CPP: JNI_OnLoad`, Unity `6000.3.29f1` (`il2cpp`, `arm64-v8a`), `DiscordSocialSdk` native library loading, `[DiscordPresence]` client creation/presence updates, Unity `AudioMixer` snapshot setup, and `[ServerTimeManager]` synchronization.
- Pressing HOME and bringing the activity back kept the same PID and reused the restored `onPause`/`onStart`/`onResume` lifecycle callbacks with no fatal exceptions.
- Generated extension DEX contains all 20 original callback class/method descriptors exactly; compile-only stubs are not present in the DEX.

## Updating to another game version

Do not only bump `STICK_WAR_VERSION_CODE`/`STICK_WAR_VERSION_NAME`. A new version requires:

1. Re-checking the manifest transformer expectations (package, PairIP application class, license permission/activity names).
2. Refreshing `Fingerprints.kt` if PairIP wrapper bytecode changed.
3. Regenerating `PairIpFieldData.kt` from the new runtime capture and recomputing any changed callback class suffix/methods.
4. Updating the recreated extension sources (or adding any new embedded callback classes) with exact descriptors.
5. Rebuilding `native_patches.bin` and updating `EXPECTED_ORIGINAL_SHA256` for the new libraries.
6. Re-running device verification, including cold launch and pause/resume.
