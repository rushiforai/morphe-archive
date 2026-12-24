# App Patching Recipes

Practical patterns for signature-sensitive apps, in-app patch settings and split
bundles. The API names used here are checked against `docs/`; anything not
documented is marked **confirm in docs/4_apis.md** and must be verified before
use. Find the exact method with the `apk-reverse-engineer` skill and prove it in
smali before writing a patch.

This guide does not change the project rules: work stays on `main`, the
`MorphePatcher` primary agent and its five subagents are untouched, and every
app-specific patch declares `compatibleWith(...)` with an `AppTarget` that sets
`minSdk`.

## 1. Signature spoofing, GmsCore and MicroG

### Why re-signing breaks Google features

Morphe patches are re-signed with a different key than the developer's. Android
verifies the new signature and is happy, but three things that compare the
*original* identity break:

- **Push (FCM)** - the app registers with Google Play Services, which checks the
  calling app's package and signature. A changed signature makes registration
  fail, so notifications stop.
- **Maps** - the Maps SDK key is bound to the package name *and* the signing
  certificate SHA-1. A new certificate gets an authorization failure and the map
  stays blank.
- **Google login** - OAuth and account flows reject an app whose signature no
  longer matches what was registered.

This is an identity problem, not a bug in the patch. Do not try to "fix" it by
faking the certificate in a random method.

### Bypass local signature checks

Distinguish where the check lives before touching it:

- **App reads its own APK** (opens the file, parses the signing block or
  `META-INF`). Use the documented helpers `retainOriginalV1Signature()` and/or
  `retainOriginalV2Signature()` in `execute { }`. They keep the original
  signature material so the self-read still matches. Keeping the v2 block forces
  v3 signing; give the `AppTarget` `minSdk = 28` (see `docs/4_apis.md`).
- **App asks `PackageManager`** (`getPackageInfo(..., GET_SIGNATURES)` or
  `GET_SIGNING_CERTIFICATES`, then compares `Signature` bytes or a hash). Find
  the comparison and make it return the expected result with `returnEarly(true)`
  or by returning the known-good value. Prefer the smallest gate over stubbing
  `PackageManager` itself.
- **App compares to a hardcoded hash string**. Match the comparison, not the
  string, so a version bump does not silently change the constant.

Rules:

- Patch a check only after confirming it is the one that gates the feature, not
  a generic integrity check that also guards other code.
- Do not remove crash reporting or anti-tamper that unrelated features rely on.
- Log what you changed and why in KDoc.

### Support GmsCore / MicroG

MicroG replaces Play Services and relies on **signature spoofing** at the
framework level (the ROM grants it a spoofing permission). Patched apps then
talk to MicroG, which answers as if it were the real Play Services.

Practical approach:

- Match the GMS package the device actually uses. Do not hardcode one package;
  make it configurable with a patch option when builds vary.
- Reuse the existing Morphe helpers for GMS/MicroG package and signature
  handling before writing your own (see `.ai/steering/08-advanced-patch-patterns.md`).
  Look them up in the patches/extension library source; **confirm in
  docs/4_apis.md** any helper name you have not read there.
- Keep the app's own package unless a rename is explicitly requested.
- Tell the user which flows still need MicroG and signature spoofing enabled in
  the ROM.

### Root, integrity and account safety

Re-signed APKs trigger more than signature checks. Treat these as risk signals,
not automatic patch targets:

- **Root / Magisk / Frida / emulator checks**: look for `su` binaries, Magisk
  paths, `frida-server`, Xposed/LSPosed classes, `ro.debuggable`,
  `ro.secure`, `test-keys`, emulator properties and `Build.FINGERPRINT`.
- **Play Integrity / SafetyNet**: the verdict is produced by Google and checked
  server-side. A client-side bypass may satisfy a local UI gate but not the
  server.
- **PairIP license checks**: see the PairIP section in
  `.ai/steering/03-common-bypass-patterns.md`.
- **Certificate / SSL pinning**: `OkHttp CertificatePinner`, custom
  `X509TrustManager`, and `network_security_config.xml` pin sets. Weakening TLS
  is a security regression. Do it only for local analysis, behind an explicit
  option, and say so.

Patch the single gate that blocks the feature, not every detector. Keep
crash reporting, anti-fraud and safety checks intact unless the user explicitly
asked for that change.

Account-safety caveats:

- Do not test with a real primary account. Use a throwaway account and a spare
  device or emulator.
- A modified client can trigger account locks, bans or lost data. Warn before
  patching finance, banking, wallet, government, ride-share or other
  high-security apps.
- Do not bypass 2FA, anti-fraud, KYC or payment authorization. If the feature
  depends on the server, document it as unsupported.
- Tell the user which checks remain server-side and which flows were not tested.

### Never fake server-side checks

A signature can be compared on the server (receipt validation, Play Integrity,
attestation). You cannot patch that from the client:

- Play Integrity and SafetyNet verdicts are produced by Google and verified
  server-side.
- Purchase and license receipts are validated against Google's servers.
- Account and OAuth tokens are issued remotely.

Patching the client only changes what the client sends; the server still
rejects it. Say so plainly in the patch description instead of implying the
feature is unlocked.

### Rename or clone a package safely

Renaming changes identity everywhere, not just the manifest `package`:

- **Manifest** - update `package` with `resourceXml("AndroidManifest.xml")`.
  Relative component names follow it, but absolute names do not.
- **Permissions** - custom permissions are usually `<package>.permission.X`.
  Rename their `android:name` and every `uses-permission` reference together.
- **Authorities** - ContentProvider authorities must stay unique or the new
  copy collides with the original. Rewrite each authority, including FileProvider
  and any `<package>.provider` values.
- **Intent actions / categories** - custom actions such as `<package>.OPEN`
  must match between sender and receiver.
- **Providers, services, receivers, activities** - check exported components,
  `android:process` names and `<meta-data>` that embeds the package.
- **Shared identity** - `sharedUserId`, account types, sync adapters, notification
  channels and deep-link hosts all carry identity.
- **Native / resources** - some libraries embed the package in `.so` strings or
  resource names; grep the smali for the old package after renaming.

Always test both apps installed side by side, and each renamed component's flow.

### What must still be tested

- Push notification arrives after patching (with MicroG if used).
- Map renders and location works.
- Google login, or a documented alternative sign-in.
- Purchases / restore, and Play Integrity-gated screens (expected to fail).
- The renamed app launches, deep links open, file picker and share work.
- The original app is not broken by a rename.

## 2. In-app patch settings and UI tweaks

### Inject a Patch Settings menu

Keep runtime logic in the extension module (`extensions/extension/src/main/java/...`)
and only inject the hook from the patch.

- Reuse the settings classes from `app.morphe.extension.shared`
  (`morphe-extensions-library`); do not reimplement preferences.
- Find the app's settings screen with a fingerprint on `PreferenceFragmentCompat`
  (or its actual base), then `addInstructions` with temporary registers
  `t0`, `t1`, ... to add a preference that opens your screen. Temporary registers
  are allocated for you, so no manual free-register search is needed.
- Add the preference XML with `resourceXml("res/xml/...")`, or copy elements
  from bundled XML with `readXml`.
- Guard with `validate` checks when a resource you reference may not exist in a
  given app version.

Shape (illustrative, not a full patch):

```kt
execute {
    SettingsFingerprint.let {
        val index = it.instructionMatches.last().index + 1
        it.method.addInstructions(
            index,
            """
                invoke-virtual { p0 }, Landroidx/preference/PreferenceFragmentCompat;->getPreferenceScreen()Landroidx/preference/PreferenceScreen;
                move-result-object t0
                if-eqz t0, :skip
                invoke-static { t0 }, Lapp/morphe/extension/SettingsPatch;->createPreference(Landroidx/preference/PreferenceScreen;)Landroidx/preference/Preference;
                move-result-object t1
                invoke-virtual { t0, t1 }, Landroidx/preference/PreferenceScreen;->addPreference(Landroidx/preference/Preference;)Z
                :skip
                nop
            """
        )
    }
}
```

### Keep runtime settings isolated

- Use a dedicated `SharedPreferences` file per patch (e.g.
  `morphe_<feature>_prefs`), or prefix every key with your patch name.
- Never reuse the app's own preference keys; a collision silently changes app
  behavior.
- Give each option a stable key, safe default and description. Validate values
  at read time and fall back to the default instead of crashing.
- Make hooks idempotent and keep each feature's failure inside its own boundary,
  so a broken setting does not take the app down.

### AMOLED black theming

- Override colors in `res/values-night/colors.xml` with `resourceXml(..., copy = false)`
  so the file is created if missing, and keep the light `res/values/colors.xml`
  intact for light mode.
- Match the app's actual theme attributes (background, surface, card) rather than
  hardcoding one color; a single black value often leaves grey cards.
- Some surfaces are built at runtime: mirror the change in the extension by
  adjusting the view background when it is created.
- Test light, dark and system-follow modes, plus dialogs and bottom sheets.

### Update-prompt killers

- Fingerprint the force-update gate (a boolean such as `isUpdateRequired()` or a
  dialog builder) and `returnEarly(false)` on the decision, not on the dialog
  code.
- Keep the silent update check if it also refreshes content or security data;
  kill only the blocking prompt.
- Do not disable updates that the app needs to function (API-version gates);
  document the trade-off.

### URL tracking strippers

Strip only known tracking parameters and preserve everything functional:

- Remove: `utm_*`, `fbclid`, `gclid`, `dclid`, `msclkid`, `mc_cid`, `mc_eid`,
  `_ga`, `igshid`, `yclid`, and similar campaign tags.
- Keep: path, query values the server needs (`id`, `q`, `page`, `redirect`,
  `token`, `code`), signed parameters (`signature`, `expires`, `sig`), and the
  fragment unless it is itself a known tracker.
- Parse with `Uri`/`Uri.Builder` in the extension, remove names from an explicit
  allow-list of trackers, and rebuild. Never strip unknown parameters.
- Test a redirect link and an authenticated link, or you will break logins.

## 3. Split APK handling (APKM / APKS / XAPK)

Split bundles are the normal case for Play-distributed apps, so patch the full
bundle, not a lone base APK.

- **Pull every split**: `adb shell pm path <package>` lists all paths (base plus
  `split_config.*`); pull each one. Do not stop at `base.apk`.
- **Decompile the base for the manifest**: `AndroidManifest.xml` and the app
  identity live in the base APK. Read package, version and `minSdkVersion`
  there for recon and `Constants.kt`.
- **Disassemble every `classes*.dex`** (base and each split's dex) into one smali
  tree before hunting targets, or a class in a config split will look missing.
- **Test with `install-multiple`**: `adb install-multiple *.apk`, or let Morphe
  install the patched bundle. A single-APK install of a split app fails or
  installs incompletely.
- Declare `apkFileType` to match how the app ships (`ApkFileType.APKM`, `APKS`,
  `XAPK`, ...; see `docs/4_apis.md`). XAPK may also carry OBB files, which
  patches reach through `packageMetadata.obbFiles`.

The `apk-reverse-engineer` skill has the detailed split-bundle procedure; this
section is the summary.

## Verification checklist

- [ ] Signature check is local (patched) or server-side (documented as blocked).
- [ ] MicroG / GmsCore path tested, or the untested flow is named.
- [ ] Renamed package: both apps install, deep links, providers and permissions work.
- [ ] Patch settings are namespaced and default-safe.
- [ ] AMOLED tested in light, dark and system modes.
- [ ] Tracking stripper keeps functional and signed parameters.
- [ ] Split bundle disassembled fully and installed with `install-multiple`.
- [ ] `./gradlew buildAndroid` and `./gradlew check` pass.
