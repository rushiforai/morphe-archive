# Regional and Split Apps

Regional apps and Play-delivered split bundles break the usual "one APK, one
package" assumption. Record identity and bundle structure before hunting a
target, or a patch will be written for a build the user does not have.

Related: `.ai/steering/05-app-indexing-and-compatibility.md` (package metadata),
`.ai/steering/07-multi-runtime-patching.md` (native layers inside splits).

## Regional apps

A regional app is the same product shipped as several builds, often per
country or store region. Treat each build as its own target.

- Record the country/region, UI locale and the store region where the APK is
  distributed. The same brand can serve different content, pricing or
  backends per region.
- Record both package IDs:
  - the **manifest package** from `AndroidManifest.xml`, which is what the
    patcher matches;
  - the **Google Play listing ID**, which is what indexers scrape.
  They can differ (for example `com.hamropatro` in the APK versus
  `com.hamropatro.android` on Play). Declare compatibility with the manifest
  package and write the Play ID in `analysis/<app>/notes/recon.md`.
- Regional variants often share a `versionName` but differ in package suffix,
  `versionCode`, resources, bundled SDKs or server host. Compare them with
  `aapt dump badging` and a diff of the split lists; never assume one
  fingerprint fits every region.
- Declare one `Compatibility`/`AppTarget` per package and exact version. Do not
  ship a universal (package-less) patch for a regional app.
- Locale resources may live in language config splits (`res/values-<locale>`),
  not only in the base APK. A string that exists in one region's build can be
  missing in another.
- Login, account region, SIM/SMS verification and server-side entitlements are
  outside the APK. A patch that works offline can still be refused by the
  server; note that caveat instead of promising a behavior.

```bash
aapt dump badging "<base.apk>" | rg "^(package|sdkVersion|targetSdkVersion)"
# Confirm the Play listing resolves to the same app:
# https://play.google.com/store/apps/details?id=<manifest-package>
```

## Split bundle structure

| Format | Typical contents |
|---|---|
| `.apk` | One APK. May still be multi-dex. |
| `.apks` | `bundletool` output: base + config/feature splits, optional metadata. |
| `.apkm` | APKMirror bundle: base + config splits plus bundle metadata. |
| `.xapk` | Base + config splits plus `manifest.json` and often `Android/obb/` expansion files. |

A split set has one **base** APK and optional companions:

- **Base** (`base.apk`): `AndroidManifest.xml`, base resources, the main dex.
- **Config splits** (`split_config.*.apk`): ABI (`arm64-v8a`, `armeabi-v7a`,
  `x86`, `x86_64`), screen density, and language. They can have no manifest of
  their own; that is normal, not a corrupt APK.
- **Feature splits** (`split_<feature>.apk`): dynamic feature modules with their
  own dex, resources and sometimes native libraries.
- **OBB**: expansion files stored outside the APK. They are never part of a
  patched APK. In a patch, read them through `packageMetadata.obbFiles`; on a
  device, push them to `Android/obb/<package>/`.

Only the base carries the manifest. Read version, `minSdk`, launcher and
permissions from it, then note which companion splits exist for that device or
region.

## Analysis workflow

1. Pull **all** splits of the exact version you are patching, not just the base:

   ```bash
   adb shell pm path <package>   # lists every installed split
   adb pull <each path>
   ```

   Or take the whole bundle from the source and list it:

   ```bash
   unzip -l app.apkm
   unzip -l app.xapk
   ```

2. Read the base manifest and badging first:

   ```bash
   aapt dump badging base.apk | rg "^(package|sdkVersion|targetSdkVersion)"
   ```

3. Disassemble **every** `classes*.dex` from every split into one smali tree:

   ```bash
   baksmali d base.apk -o smali
   baksmali d split_config.arm64_v8a.apk -o smali
   baksmali d split_feature.apk -o smali
   ```

   A class can otherwise look missing because it lives in a non-base split or a
   later dex.

4. Keep an ownership table while you work. For each split, record its dex
   files, native libraries and resource directories, and which patched class,
   library or resource it owns. Native ABIs are split per architecture; a
   `libapp.so` may exist in only one ABI split.

5. Patch only the ABI and density you can test on a device. Note the others in
   the report as untested.

## Patching workflow

The patcher expects one complete app, while the device expects a split set.

1. **Merge only for the patcher.** Merge base and splits into one working APK
   (the patcher's merger or `ApkMerger`) so fingerprints resolve across all dex
   files.
2. Patch the merged app, then **graft changed entries back** onto the split
   that owned them. Do not ship the merged APK to a device unless you are
   deliberately testing the merge path.
3. Re-align and sign **every** split with the **same key**. A set where the
   base and one config split have different signers is rejected by
   `install-multiple`.
4. Keep the original v2 signature when the app checks it:
   `retainOriginalV2Signature()` keeps the base APK's v2 block. For split APKs
   only the base APK's v2 signature is kept.
5. Install the set, not a single APK:

   ```bash
   adb install-multiple -r base.apk split_config.arm64_v8a.apk split_config.en.apk
   ```

6. Push OBB files to `Android/obb/<package>/` when the app needs them.

## Testing

- **Clean install first.** Uninstall the original, install the patched set, and
  verify the app starts. This separates bundle mistakes from data migration
  problems.
- **Preserved data.** With the same signing key, `install-multiple -r` keeps app
  data. A different key fails with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`; that
  forces an uninstall and data loss. Say so before testing.
- **Signer mismatch.** Check every split, not only the base, when installation
  fails.
- **Regional login/server caveats.** Account region locks, SMS/SIM checks,
  captive portals and server-side entitlement can reject a patched client even
  when the patch is correct. Test with a real account in the target region and
  report what was observed, not assumed.
- **ABI and locale.** Test the patched ABI split and, for language changes, the
  language split matching the device locale.
- Label evidence: **static** (code matches), **packaging** (entry changed in the
  output), **runtime** (observed on device). A patch that applies is not proof
  that behavior changed.

## Compatibility metadata

Every app-specific patch declares, for the exact build it was developed on:

- **Package**: the base manifest package, exact string.
- **Version**: exact `versionName` (and `versionCode` in notes when regional
  builds share a name).
- **minSdk**: the base manifest's `minSdkVersion`, never `null`.
- **Form factor**: the build it targets (phone, tablet, TV, Wear, automotive)
  when an app ships several.
- **apkFileType**: match how the app is distributed (APK, APKS, APKM, XAPK).
  An app that needs OBB files is usually distributed as XAPK; declare
  `ApkFileType.XAPK` to suggest that format, and check
  `packageMetadata.obbFiles` at patch time rather than assuming an OBB exists.
- One `Compatibility`/`AppTarget` per regional variant or split set. No empty
  version strings, no ranges, no `"latest"`.

Before committing:

- [ ] Manifest package and Play listing ID recorded.
- [ ] Region/locale and variant documented in recon.
- [ ] Split ownership table written for the patched classes and libraries.
- [ ] All splits signed with one key and installed with `install-multiple`.
- [ ] Clean install and preserved-data install both tested.
- [ ] `minSdk`, form factor and `apkFileType` set from the real build.
- [ ] `patches-list.json` entry has exact package and version strings.
