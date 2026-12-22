# Agent Guidelines — `clue-morphe-patches`

Authoritative instructions for AI coding agents working in this repository. Keep changes minimal, grounded in verified APK/DEX facts, and safe for Morphe's patcher and GitHub Actions release pipeline.

## Repository Layout

- `patches/src/main/kotlin/app/template/patches/clue/` — Clue (`com.clue.android`) patches (`BetterWidgetsPatch.kt`, `UnlockPlusPatch.kt`, `HidePromosPatch.kt`, `DisableTrackersPatch.kt`, `CustomBrandingPatch.kt`, `GmsCoreSupportPatch.kt`, `Fingerprints.kt`).
- `patches/src/main/kotlin/app/template/patches/movinglife/` — MovingLife (`com.moving.movinglife`) patches (`MovingLifeAccuracyPatch.kt`, `MovingLifeBetterChartsPatch.kt`, `MovingLifeBetterPlansPatch.kt`, `MovingLifeCleanUiPatch.kt`, `MovingLifeDisableTelemetryPatch.kt`, `MovingLifeHealthConnectPatch.kt`, `MovingLifeUiRevampPatch.kt`, `MovingLifeWidgetsPatch.kt`).
- `patches/src/main/kotlin/app/template/patches/shared/` — Shared constants (`Constants.kt`), certificate extractor, and GmsCore fingerprints.
- `extensions/extension/src/main/java/app/template/extension/` — Java runtime extensions packaged into `extensions/extension.mpe` and injected into patched APKs.
- `.github/workflows/release.yml` — Automated Gradle build, AnimalSniffer check, semantic-release versioning, attestation, and `patches-*.mpp` publishing on push to `main`.
- `HANDOFF.md` — Current release snapshot, verification status, and next steps. Read this before starting work.

## Non-Negotiable Patching & Build Constraints

1. **Never write `res/values/*.xml` in resource patches.** ARSCLib throws `XmlEncodeException` on new entries under `res/values/`. Only write `res/drawable/*.xml`, `res/layout/*.xml`, `res/xml/*.xml`, and edit `AndroidManifest.xml`. Pass patch options into extensions by hooking static Java string getters (`const-string v0, "..."` / `return-object v0`).
2. **Android API <= 26 compatibility (AnimalSniffer).** All Java extension files under `extensions/extension/src/main/java/` must strictly stick to Android API <= 26 and Java 8/desugared APIs. Avoid API 28+ `Typeface.create(Typeface, int, boolean)`, API 30+ `WindowInsetsController` / `getInsets()`, and Java 11+ `String.isBlank()` / `List.of()` / `Map.of()` / `Set.of()`.
3. **`morphe-patcher` `BytecodePatchContext` API.** Use `classDefForEach { classDef -> ... }` and `mutableClassDefByOrNull(type)`. Do not reference `classes` directly (it is private).
4. **Conventional commits for semantic-release.** Always use `feat:` or `fix:` prefixes on commits to `main`. Do **not** use `feat!:`, which this repo's Angular preset ignores.
5. **Rebase before push.** GitHub Actions pushes automated release commits (`chore: Release vX.Y.Z [skip ci]`, `chore: Publish vX.Y.Z ... [skip ci]`) back to `main`. Always run `git pull --rebase origin main` before `git push origin main`.
6. **Prevent bootstrap recursion.** Inside `MovingLifeWidgetBridge.bootstrapFromLocalDb()`, keep DB reads side-effect-free (never call `refreshAllWidgets()` from inside it).
7. **Close SQLite `Cursor` directly.** `closeQuiet()` only accepts `SQLiteDatabase`; close `Cursor` instances in a `finally` block with `if (c != null) try { c.close(); } catch (Throwable ignored) {}`.

## Ground-Truth Verification Rules

- **Never invent offsets, class names, field names, or method signatures.** Inspect the actual APK DEX files with `python3` before writing or changing a hook.
- **Keep build-dependent targets and constants centralized** (e.g., `Constants.kt` for compatibility definitions).
- **Local Gradle builds may be unavailable** when `GITHUB_TOKEN` / `gpr.key` are unset. Validate pure Java logic locally with `javac` + `java` in `/tmp`, then verify full Gradle compilation + AnimalSniffer via GitHub Actions (`gh run watch <run-id> --exit-status`).
- **Distinguish clearly** between: (1) static/DEX inspection, (2) isolated pure-Java tests, (3) CI Gradle build & release, and (4) real Android device verification.

## Verified MovingLife `5.13.1` Facts (`com.moving.movinglife`)

- **SQLite tables (read-only bootstrap):**
  - `SUSER_INFO`: `USER_ID, NAME, ANOTHER_NAME, SEX, BIRTHDAY, HEIGHT, ACTIVITY, UNIT_SYSTEM, WEIGHT_SYMBOL, PRIMARY_USER, LOGIN`
  - `SWEIGHT`: `TIMESTAMP, USER_ID, WEIGHT, BMI, LF_RF_IMPEDANCE, LH_RH_IMPEDANCE, LH_LF_IMPEDANCE, LH_RF_IMPEDANCE, RH_LF_IMPEDANCE, RH_RF_IMPEDANCE, FAT, MOISTURE, MUSCLE, BONE, BMR, AMR, BODY_SCORE, HEART_RATE, HT_EIGHT_IMPEDANCE, EXTEND_DATA, IS_HISTORY`
  - `SWEIGHT.EXTEND_DATA` JSON (`WeightExtendData` in `classes3.dex`): contains `height, age, sex, activity, visceralFat, boneWeight, subFatWeight, muscleWeightLeftArm..Trunk, fatWeightLeftArm..Trunk`.
  - `SUSER_PLAN`: `USER_ID, START_TIME, END_TIME, FITNESS_TYPE, COMPLETED, WEIGHT_START, WEIGHT_END, WEIGHT_TARGET, FAT_START, FAT_END, FAT_TARGET, UPDATE_TIME`
  - `SCIRCUMFERENCE`: `USER_ID, TIMESTAMP, NECK, SHOULDER, LEFT_ARM, RIGHT_ARM, CHEST, HIP, LEFT_THIGH, RIGHT_THIGH, LEFT_CALF, RIGHT_CALF, WAIST, WAIST_HIP_RATIO`
  - `SWEIGHT_UNCLAIM`: `USER_ID, WEIGHT, TIMESTAMP, STATE, IS_READ, IS_DELETE`
- **Activities & hooks:**
  - `HomeActivity` does **not** override `onBackPressed()`; Back navigation for the Body Composition Companion uses a `Window.Callback` proxy.
  - `FourGuideActivity` overrides `init()V` (not `onCreate`).
  - `HealthConnectClientImpl` and `HealthConnectClientUpsideDownImpl` expose `insertRecords(Ljava/util/List;Lo0O00o0/OooO0o;)Ljava/lang/Object;`.
  - Record constructors verified in `classes.dex`: `LeanBodyMassRecord`, `BoneMassRecord`, `BodyWaterMassRecord`, `BasalMetabolicRateRecord` taking `(Instant, ZoneOffset, Mass/Power, Metadata)`.

## Quick Pre-Push Checks

```bash
# 1. Confirm no res/values/ writes in patches
grep -rn "values/" patches/src/main/kotlin/app/template/patches/ || true

# 2. Confirm no Java 11+/API 28+ banned calls in extensions
grep -rnE "isBlank|List\.of|Map\.of|Set\.of|WindowInsetsController|getInsets\(" extensions/extension/src/main/java/ || true

# 3. After pushing to main, watch CI and verify published release
RUN_ID=$(gh run list --limit 1 --json databaseId --jq '.[0].databaseId')
gh run watch "$RUN_ID" --exit-status
gh release view --json tagName,name,publishedAt,assets
```
