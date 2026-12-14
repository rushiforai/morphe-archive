# Tyler Patches

Morphe patches for the apps I use, kept in one repository. One release feeds every app, so a
new app is a new package here, not a new repository.

## Add to Morphe

In **Morphe** (Manager on Android, or Desktop), open **Sources** and add:

```
https://github.com/TylerPauley/patches
```

Then pick the app, let Morphe suggest the version listed below, download that exact original
file yourself (APKMirror or UpToDown), and patch. Uninstall the store version first: the
patched build is signed with a different key.

CLI equivalent:

```bash
java -jar morphe-desktop-*-all.jar patch \
  --patches https://github.com/TylerPauley/patches \
  --out app-patched.apk \
  app-original.apkm
```

## Apps

<!-- PATCHES_START -->
> **[v1.0.1](https://github.com/TylerPauley/patches/releases/tag/v1.0.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Paprika 4**](PATCHES.md#paprika-4-comhindsightlabspaprikaandroidv3) | 4 | `4.0.19` | [`com.hindsightlabs.paprika.android.v3`](https://play.google.com/store/apps/details?id=com.hindsightlabs.paprika.android.v3) |
<!-- PATCHES_END -->

| App | Package | Suggested version | File |
| --- | --- | --- | --- |
| Paprika 4 | `com.hindsightlabs.paprika.android.v3` | 4.0.19 (89) | APKM |

## Paprika 4

| Patch | Default | What it does |
| --- | --- | --- |
| Unlock premium | yes | `BasePurchaseManager.get_Mode` returns `PurchaseMode.Premium` (2), which every entitlement check reads: paywalls, cookbooks, pantry locations, advanced search, duplicate finder, recipe limit, cloud sync, barcode/OCR scanning, nutrition, calendar feeds, messaging UI. |
| Remove tracking | yes | Neutralizes `Sentry.SentrySdk.Init` (crash/ANR/session reporting), `Analytics.SubmitStatisticsAsync` (install UID + sync e-mail + version upload) and the billing experiment channel (`Experiments.Flush`, `Experiments.get_CountsOffers`). |
| Remove promo and review prompts | yes | Skips `SalePrompt.ShowIfDue` (full-screen sale sheet on resume) and makes `PurchaseManager.ShouldShowReviewPrompt` return false. |
| Show hidden debug menu | yes | Flips the final `ldc.i4.0` in `SettingsFragment.OnCreatePreferences` so the hidden **Debug** settings entry stays visible. |

### Why these are IL patches and not smali patches

Paprika 4 is a .NET for Android app. The base APK is runtime glue (`crc64…` Java classes,
`libmonodroid.so`, `libmonosgen-2.0.so`); all of the application logic is managed IL inside
`lib/<abi>/libassembly-store.so`, and the four ABI splits also ship `libaot-*.dll.so` native
images compiled from that IL.

An AOT image wins over the IL at run time, so patching the IL alone would do nothing on the
paths that were AOT compiled. Each patch therefore:

1. Unpacks the `XABA` assembly store inside `lib/<abi>/libassembly-store.so`
   (header → hash index → descriptors → name manifest → `XALZ` payloads).
2. Locates the target type and method through the ECMA-335 metadata (TypeDef/MethodDef) by
   **name and namespace**, not by offset.
3. Rewrites the method body (tiny header) or a single IL opcode in the existing body.
4. Repacks the edited assembly with an LZ4 block encoder, verifies the round trip, rebuilds
   the store with corrected descriptor offsets, and grows the ELF `payload` section
   (moving the section header table with it).
5. Deletes `lib/<abi>/libaot-<assembly>.dll.so` for every assembly it edited, so Mono JIT
   compiles the patched IL. `libarc.bin.so` reports
   `RuntimeFeature.IsDynamicCodeSupported = true`, so the runtime supports running without
   the AOT image.

Nothing is anchored on obfuscated names because nothing in the managed layer is obfuscated:
the assembly keeps its real type, method and field names.

### Limits

- Family sharing by account, cross-account direct messaging and anything else the server
  authorizes from the account's own subscription stay server-side; the client patch cannot
  grant them.
- The patches are pinned to 4.0.19. A new version needs a compatibility bump and a check that
  the four anchors still exist (the patch fails loudly if an anchor is gone).
- Play Store updates cannot be applied over a locally signed build.

## Build

JDK 21 is required (the Gradle build also uses it for D8).

```bash
./gradlew buildAndroid
```

The bundle lands in `patches/build/libs/patches-<version>.mpp` and carries every app declared
in this repo.

## Adding another app

1. Create `patches/src/main/kotlin/app/<app>/patches/`.
2. Add a `shared/Constants.kt` with a `Compatibility` for that package (name, package name,
   `ApkFileType`, icon colour, `AppTarget(version = "…")`).
3. Declare one or more patches with `patch(name = …, description = …) { compatibleWith(…) … }`.
4. `./gradlew buildAndroid`, install the `.mpp` with Morphe Desktop, verify on a device.
5. Commit with a `feat:` message. The release workflow publishes a new bundle version and
   regenerates `patches-list.json`, `PATCHES.md` and the README table.

Each app keeps its own package, so patches from different apps never collide and a broken app
can be disabled in Morphe without touching the rest.

## Releasing

See [PUBLISHING.md](PUBLISHING.md): the GitHub setup, the Ed25519 signing key, and how a push
to `main` turns this repo into a patch source.
