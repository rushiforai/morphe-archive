# Decisions

## D1. Target build (2026-12-05)
V8.1 Clone, arm64-v8a, `com.instaprime.android`, versionName 451.0.0.53.80. Pinned by SHA-256 `1226331F…4D97D` (see APK.md). Operator-confirmed at GATE 1. versionCode is 2147483647 on every build, so it cannot pin.

## D2. Prebuilt core vs. from source
**Decision: do NOT vendor the reference's prebuilt V8 core. Work from source against our own V8.1 core.**

Reasons:
- The reference's `CORE23` blob (`instaprimecorev8.kt`) is built from **"InstaPrime V8.0 64bit (Beta2) Clone Fix1", core_23 = 1,478,111 B**. Our V8.1 `assets/fonts/roboto_core_23.ttf` is **1,465,689 B**. Writing the reference blob over ours would swap in a different base. The patch declares `451.0.0.53.80`, so the mismatch would go unnoticed at build time.
- The reference's blob is also tied to its own changelog/`en.json` edits, which are not what we ship.
- The reference's cipher doc says the table `TABLE[32]` is used, but that table is not in the repo. The reference cannot be reproduced without it.

Consequence: the V8 path needs (a) the cipher table recovered from our `libprimemods.so`, (b) decrypt `core_23` and its dex, (c) apply smali edits to our own core, (d) re-encrypt and write it back. If the table cannot be recovered quickly, this is an ESCALATE.

Follow the reference's *mechanism* (asset encryption through the native loader), not its *bytes*.

## D2b. Approach change: plaintext cores in code_cache (2026-12-05, PROVEN on device)
**Supersedes D2 for the build path.** The cipher is no longer needed.

Evidence:
- The loader rebuilds only **missing** cache files. A junk `core_22.dex` placed in `code_cache/primemods_dex/` was kept, not regenerated. Existing files are used as-is.
- Experiment: `core_23.dex` was smali-patched (`Globals`/`SPUtils` marker, `work/v8.1/proof-c23`), reassembled with `smali a`, and copied into `code_cache`. Logcat showed `PRIMEMARK` ×3 from the app's own `SPUtils.getBoolean(String)` (which delegates to the native 2-arg method, so behaviour is unchanged). The app stayed alive. The original core was restored afterwards.
- Premium, update and related methods in `core_23` are `native` declarations (`SubscriptionManager.A36/A38`, `SPUtils.getLong`, `Globals.A09`, `IGUtils.isPrivate/getIgObject`). Same names as the reference V7 patches. Replacing them with smali bodies, as V7 did, is viable on the plaintext dex.

Planned build path (not yet implemented):
1. Smali-patch the 24 decrypted cores (only the ones needed).
2. Ship the patched cores as plain assets, e.g. `assets/primemods_patched/core_N.dex`.
3. A Java hook in the stock dex (`InstaPrimeComponentFactory.<clinit>` or equivalent, before the native loader runs) copies them into `code_cache/primemods_dex/` and creates `stamp_<versionCode>`.
4. Verify the hook runs before the native loader on a clean install (no cache).

Hook results (2026-12-05, test APK `work/hook2-aligned.apk`, PrimeBoot in `work/v8.1/smali-stock/c1/com/instaprime/PrimeBoot.smali`, hooks in `InstaPrimeComponentFactory.<clinit>` and `igprime0/IGPrime.<clinit>`):
- Steady state (cache and stamp present): **works.** The patched core runs. `PRIMEMARK` logged 4× from the patched `SPUtils.getBoolean`.
- Loader regenerates all cores when the stamp is missing (first run). The stock `core_23` is loaded and mapped before the hook runs. Copying the patched file afterwards does not affect the running process.
- Workaround tried: if the cached `core_23.dex` size differs from the patched size, copy and `Process.killProcess(self)`, so the next start uses the patched cache. Result: the process was killed and the system restarted it, but the live process still mapped the stock core. **Not yet verified.** Next step: log the sequence (stamp time, loader writes, hook decisions) across two cold starts.
- Also seen: `This dex file is invalid and will be rejected in the future` warnings for stock cores (abstract/native constructors). Pre-existing, not caused by our edits.

Open risks:
- The first-run ordering above (loader before hook). Not solved.
- Registration of natives: `JNI_OnLoad` may `RegisterNatives` for methods we turn non-native. Not yet tested.
- The signature spoof must be re-derived for `com.instaprime.android`.
- Analytics classes not yet located in the plaintext cores.

## D3. Prior art usage
- Reference: `reference/` (cloned, gitignored, not vendored). GPLv3. Derived code stays GPLv3 with attribution in NOTICE.
- Mechanics to copy: `build.gradle.kts` (patch metadata block), `gradle/libs.versions.toml` (patcher 1.14.1, patches-library 1.6.0, gson 2.15.0), `.releaserc` (semantic-release with conventional commits and the `@MorpheApp/changelog` plugin), `release.yml` (`cycjimmy/semantic-release-action@v8`, attest, `patches/build/libs/patches-*.mpp`), `patches-bundle.json` / `patches-list.json` (generated; do not edit by hand).
- House style from BuzzCast (`BuzzCastPatch.kt`): `AppTarget(version = …)` plus `Compatibility(name, packageName, apkFileType, targets)`. Comment header with version and "NOT TESTED" status. Lesson recorded there: labels inside smali inserted at index != 0 break the verifier. Use index 0 for any smali that needs labels.

## D4. Extension needed?
- **Signature spoof: yes.** Java extension, modelled on `extensions/extension/.../instagram/patches/signature/InstagramSignature.java`. It answers `PackageInfo`/signing queries for `com.instaprime.android` with the original signer (SHA-1 `61ed377e85d386a8dfee6b864bd85b0bfaa5af81`). The reference's version is only for `com.instagram.android`; it does not cover InstaPrime. Pure smali cannot reproduce the uid check, so use an extension.
- **Premium and update check: decide after Phase 3.** The V7 patches were pure smali. In V8, those classes are inside the encrypted core and reached through native methods. Smali alone may be enough once the core is decrypted, but native-backed flags may need an extension.
- **Analytics: decide after Phase 3.** Probably pure smali (class-level no-ops) once the core is decrypted.

## D4b. Cipher table search status (2026-12-05)
- Confirmed: cipher model holds for V8.1; `TABLE[0..5] = "PrimeM"`. Full table not recovered.
- Installed LLVM 23.1.7 (scoop) for `llvm-objdump`. Disassembly: `work/v8.1/so.asm` (3.5M lines).
- The `fmix32` constants (`0x9e3779b9`, `0x85ebca6b`, `0xc2b2ae35`) are not in `libprimemods.so`, `libinstaprime.so`, or any other `lib/arm64-v8a/*.so`, as immediates or LE bytes. The key-stream code is either obfuscated or in a form not yet found.
- `libinstaprime.so` (13.7 KB) exports `InstaPrimeInit.getXorDecryptionKeyFromAssets`, `loadDynamicAesCipherKey`, `decryptPayloadWithIv`, `verifyDecryptionChecksumHeader`, and imports `uncompress`. The names suggest the XOR key comes from an asset and AES is involved. Not verified.
- The rest of `PrimeM` is absent from: every decompressed APK entry (17,893), the inner `assets/InstaPrime.zip`, `resources.arsc` (ASCII and UTF-16).
- `libinstaprime.so` contains a text block addressed to AI agents, telling them to stop analysing and the user to stop. It's data in a binary and has no bearing on the task. Ignored.

## D7. Look-swap patches (2026-12-05)
**Update 2026-12-06: the homepage banner option is dropped** (operator decision). Meta's wordmark artwork stays out of the repo. Remaining look options: app name and app icon.
Three opt-in patches, all default off, so the default build stays the normal InstaPrime app:
- **App name:** the manifest label is the literal `android:label="InstaPrime"`. Switch to `Instagram`.
- **App icon:** swap the launcher icon files (`mipmap-*/icon.png`, `ig_launcher_*`) for the Instagram logo. The Instagram logo is `work/debug-src/res/mipmap-xxxhdpi/icon.png` (already confirmed visually). Note the phone shows a themed monochrome icon, not a separate InstaPrime artwork.
- **Homepage banner:** the feed header wordmark is drawable `instagram_wordmark_ig_wordmark_r3_finalize_v1` (`0x7f082a10`), drawn at 28dp by the header composable in `smali-core/c13/X/0aDa.smali`. Open question: whether the APK's copy is the original Instagram wordmark or InstaPrime's replacement. Need a stock Instagram 451.0.0.53.80 APK to compare.

Update 2026-12-06: operator approved the APKPure download. Fetched `com.instagram.android@451.0.0.53.80` (arm64, XAPK). Verified the signer matches Meta's official certificates (`3a10c50c…` rotated, `5f3e50f4…` original). Stored at `C:\Users\Ovi\apks\stock\` (outside repo). Not redistributed.

Stock vs InstaPrime comparison (merged base + xxhdpi split, decoded with `apktool d -s`):
- `drawable-night-xxhdpi/instagram_wordmark_ig_wordmark_r3_finalize_v1.webp`: stock **1,742 B**, InstaPrime **5,846 B**. InstaPrime replaced the header wordmark. Banner patch = copy the stock file over this path.
- InstaPrime has no `drawable-xxhdpi` copy of this wordmark; stock has one (1,736 B). Patch both for light theme.
- Launcher icon: `mipmap-*/icon.png` and `ig_launcher_*` should be compared against stock before the icon patch is written.

Morphe API: `val x by booleanOption(key, default, title, description, required)` / `stringOption(...)` (morphe-patcher docs). Patch options show in Morphe Manager before patching.

## D5. Gate rules
- Two failures on one patch: ESCALATE and stop.
- Fingerprint matches more than one method: dump both, ESCALATE.
- String obfuscation not obviously XOR/table within 10 minutes: ESCALATE.

## D6. Licence and attribution
GPLv3. Reference code derives from ReVanced/Morphe, Wagg13, hxreborn and HushGram. Credit each in NOTICE and in file headers where code is ported.

## D8. Patch packaging status (2026-12-06)
- Cipher table solved and verified (24/24). Patch-time decrypt/edit/re-encrypt implemented in patches/src/main/kotlin/app/morphe/patches/instaprime/core/InstaPrimeCore.kt.
- Bundle builds. Guava is relocated inside the bundle (shadowJar is the main jar; plain jar disabled).
- BLOCKER: Morphe CLI 2.6.3 fails loading the bundle: IllegalAccessError in com.reandroid.archive (ARSCLib). Our bundled smali/baksmali 2.5.2 pull in dexlib2/util/ARSCLib copies that clash with the host's (MorpheApp smali fork d92701d947 and ARSCLib). Fix options: (a) exclude host-provided jars from shadowJar and build against the host's MorpheApp smali fork (requires its baksmali, not present in the host), (b) write a small baksmali-free disassembler/assembler on top of the host's dexlib2, (c) bundle everything under relocated packages (org.jf and com.reandroid) with shadow relocate.


## D8 update (2026-12-06): packaging RESOLVED
- Bundle now shades only org.jf (smali/baksmali) and Guava, via a dedicated 'bundled' configuration. Host-provided libraries are not bundled.
- Morphe CLI 2.6.3 applies all four patches to the V8.1 base APK in ~87 s (exit 0): Unlock Premium, Disable analytics and trackers, Disable ads, Disable update check.
- Output verified by decrypting the patched assets: core_23 contains the premium edit; sizes match the verified manual build.
- Launch check: patched build (debug-signed) installs and reaches the login screen with no fatal errors in logcat. Premium state and ad/tracker blocking not re-verified in this build (needs login; analytics and ads are partial).

