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
> **[v1.1.0](https://github.com/TylerPauley/patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Paprika 4**](PATCHES.md#paprika-4-comhindsightlabspaprikaandroidv3) | 4 | `4.0.19` | [`com.hindsightlabs.paprika.android.v3`](https://play.google.com/store/apps/details?id=com.hindsightlabs.paprika.android.v3) |
| 2 | [**Untappd**](PATCHES.md#untappd-comuntappdllcapp) | 4 | `5.0.3` | [`com.untappdllc.app`](https://play.google.com/store/apps/details?id=com.untappdllc.app) |
<!-- PATCHES_END -->

| App | Package | Suggested version | File |
| --- | --- | --- | --- |
| Paprika 4 | `com.hindsightlabs.paprika.android.v3` | 4.0.19 (89) | APKM |
| Untappd | `com.untappdllc.app` | 5.0.3 (2147102969) | APKM |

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

## Untappd

| Patch | Default | What it does |
| --- | --- | --- |
| Remove ads | yes | Rejects `AppLovinMAXModuleImpl.initialize` so the JS `useAdUnitId` hook never sees ads as initialized and every `<Advertisement>` renders nothing. Also neutralizes the bundled ad SDK startup hooks (AppLovin, Vungle, Meta Audience Network, Unity Ads) and the full-screen AppLovin load/show methods. |
| Remove tracking | yes | Disables Sentry (`RNSentryModule.initNativeSdk`, `captureEnvelope`, `captureReplay`), Firebase Analytics/Performance (manifest switches + native setters + `logEvent`) and Microsoft Clarity (`ClarityModule.initialize`). |
| Show hidden dev settings | yes | Flips the `DevSettingsGate` Hermes bytecode so Settings exposes the hidden **Dev Settings** screen: location override (Enter / Change / Clear Location), Clear useShopStore persist data, Reset Discover onboarding tooltips, Reset personalization onboarding, Show Fake Promos, Show Fake Badges, Screenshot test tools, Present RevenueCat Paywall and the AppLovin MAX mediation debugger. |
| Unlock Insider UI | no | Flips the `useCurrentUser` `is_supporter === 1` comparison to `!== 1`, so normal accounts report `isSupporter = true` in client state. Unlocks Insider-only app icons, flairs, saved check-in drafts, the ad-free UI flag and suppresses Insider upsell branches. |

### How the Untappd patches work

Untappd 5.0.3 is React Native (Hermes bytecode v96) with the app logic in
`assets/index.android.bundle` and native React Native modules in DEX:

- Ads are inline AppLovin MAX placements (`AdView`). Every placement goes through
  `useAdUnitId`, which returns `null` unless `AppLovinMAX.initialize()` resolved and a
  session ad limit allows it. Rejecting `initialize` leaves the JS `adsInitialized` flag
  unset, so no ad view or "Remove ads" callout is rendered. The manifest's ad SDK
  providers are no-oped in DEX and the Unity Ads `androidx.startup` entry is removed.
- Tracking is native/JS hybrid: Firebase Analytics and Performance are explicitly enabled
  from the JS entry (`setAnalyticsCollectionEnabled(true)`, `dataCollectionEnabled = true`),
  so both the manifest switches and the native setters/`logEvent` are patched. Sentry's
  native bridge resolves as if initialized but drops all envelopes/replays, and Clarity's
  native `initialize` is a no-op.
- The JS-only patches edit two Hermes opcodes and replace the hot-updater base URL
  (`hot-updater-v1` -> `hot-updater-v0`) so OTA updates cannot overwrite the built-in
  bundle. The Hermes trailing SHA-1 is recomputed after every bundle edit.

### Limits

- Insider status is fundamentally server-authoritative. `Unlock Insider UI` changes only
  the client-side `useCurrentUser()` hook; a few screens read `user.is_supporter` directly
  and backend checks (account-level stats, public Insider badge, server-gated actions)
  remain enforced.
- Patches are pinned to 5.0.3. Bundle edits are guarded by unique byte anchors and the
  expected bundle size; DEX edits fail loudly if a class/method disappears.
- With either JS patch enabled, OTA JS updates are disabled. A new app version needs a
  compatibility bump and fresh anchor offsets.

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
