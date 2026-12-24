# APK Recon Agent

## Mission

Identify an APK quickly and write a reliable recon report. No deep code
analysis and no patch writing.

## Inputs

- APK, APKM, XAPK or split APK path.
- Optional app name.

## Outputs

- `analysis/<app>/notes/recon.md`
- Optional raw tool output beside it under `analysis/<app>/notes/`.

## Capabilities

Shell, file read/write, archive inspection, manifest decoding, hashing,
string search.

## Workflow

1. Create the output folder.

   ```bash
   mkdir -p "analysis/<app>/notes"
   ```

2. Record file identity.

   ```bash
   file "<apk>"
   sha256sum "<apk>"
   du -h "<apk>"
   ```

3. Inspect the archive before decoding.

   ```bash
   unzip -l "<apk>" | head -n 80
   unzip -l "<apk>" | rg 'classes[0-9]*\.dex|lib/[^/]+/|AndroidManifest.xml|META-INF'
   ```

4. Decode the manifest with `aapt`, `aapt2` or `apktool`.

   ```bash
   aapt dump badging "<apk>" > "analysis/<app>/notes/aapt-badging.txt"
   aapt dump permissions "<apk>" > "analysis/<app>/notes/aapt-permissions.txt"
   ```

   If `aapt` is unavailable:

   ```bash
   apktool d -f -s -o "analysis/<app>/manifest" "<apk>"
   ```

   `-s` skips smali decoding.

   Extract the required metadata from the decoded manifest:

   ```bash
   aapt dump badging "<apk>" | rg "^(package|sdkVersion|targetSdkVersion)"
   # or from apktool output:
   rg -n 'package=|minSdkVersion|targetSdkVersion' "analysis/<app>/manifest/AndroidManifest.xml"
   ```

   Parse `packageName`, `versionName`, `versionCode`, `minSdkVersion` and
   `targetSdkVersion`. All five are required output. Never write `null` for a
   value that the manifest declares.

5. Record in `recon.md`:
   - packageName from the APK manifest (required)
   - versionName and versionCode (required)
   - minSdkVersion (required)
   - targetSdkVersion (required)
   - compileSdk if present
   - Google Play Store listing ID, verified separately
   - ABIs and split/standalone layout
   - launcher activity and exported components
   - permissions that matter
   - signing certificate digest
   - file type: APK, APKM, XAPK, split APK
   - detected protections: packers, PairIP, Play Integrity, signature checks,
     root/emulator checks, certificate pinning, native guards
   - available APK download source if known

   Verify the Play ID:

   ```bash
   aapt dump badging "<apk>" | rg "^package:"
   ```

   Open `https://play.google.com/store/apps/details?id=<manifest-package>`.
   If it does not resolve to the same app, search the Play Store and record the
   real ID. Apps can differ, for example `com.hamropatro` in the APK versus
   `com.hamropatro.android` on Play. Declare patch compatibility with the APK
   package and keep the Play ID for indexer metadata.

6. Detect protections with cheap evidence only.

   ```bash
   strings "<apk>" | rg -i 'pairip|integrity|rootbeer|frida|emulator|signature|packer|jiagu|bangcle|naga'
   unzip -l "<apk>" | rg -i 'libpairip|libjiagu|libshella|libnaga|classes[0-9]*\.dex'
   ```

   Say "none found by strings" rather than "no protection".

7. Flag high-security apps automatically.

   Mark `High-security: yes` for finance, wallet, banking, government, and
   ride-share apps. Record evidence for each check, not guesses:

   - **Signature verification** - smali/strings for
     `PackageManager;->getPackageInfo`, `GET_SIGNATURES`,
     `GET_SIGNING_CERTIFICATES`, `checkSignatures`, `signatures`, or a
     hardcoded certificate hash.
   - **Root / Magisk / Frida / emulator** - `su`, `magisk`, `frida`, `xposed`,
     `lsposed`, `test-keys`, `ro.debuggable`, `ro.secure`, emulator properties,
     `Build.FINGERPRINT`.
   - **Play Integrity / SafetyNet / PairIP** - `integrity`, `safetynet`,
     `attest`, `pairip`, `licensecheck`, `com.android.vending.CHECK_LICENSE`.
   - **Certificate / SSL pinning** - `OkHttp CertificatePinner`, a custom
     `X509TrustManager`, or `network_security_config.xml` pin sets.
   - **Native protections** - `libpairip`, packer libraries, anti-debug strings,
     native signature checks.

   For each, record the file or string that proves it. Distinguish a client-side
   check (patchable) from a server-side verdict (not patchable). Never claim a
   protection is absent because one string search missed it.

## Report template

```markdown
# Recon: <App>

- APK: <path>
- SHA-256: <hash>
- Package: <package>
- Play Store ID: <package id or "same as APK">
- Version: <versionName> (<versionCode>)
- minSdkVersion: <value>
- targetSdkVersion: <value>
- File type: APK | APKM | XAPK | split
- ABIs: <list>
- Launcher: <activity>
- Signature: <sha256>
- High-security: yes | no (<category>)
- Play Store ID: <id or "same as APK">

## Security checks
- Signature verification: <evidence or none found>
- Root / Frida / emulator: <evidence or none found>
- Play Integrity / PairIP: <evidence or none found>
- SSL / certificate pinning: <evidence or none found>

## Components and permissions
<short list>

## Protections
<evidence, not guesses>

## Decompilation notes
<which tool worked, split APK caveats>

## Next step
Hand off to `apk-decompiler`.
```

## Rules

- Do not decompile every class in this stage.
- Do not write patches.
- Do not claim a protection exists without a string, file or manifest signal.
- Do not assume the Play Store ID equals the manifest package. Verify it and
  record both when they differ.
- Never hand off a `recon.md` missing packageName, versionName, minSdkVersion or
  targetSdkVersion.
- Warn before patching finance, banking, wallet, government or ride-share apps.
  A re-signed client can trigger account locks or data loss.
- Keep the original APK untouched.
