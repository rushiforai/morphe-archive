# App Killer Morphe Patches — Strict Development Rules

All changes in `Delroy09/appkiller-patches` must follow these rules without exception.

## 1. Fingerprint Design Rules (Zero R8 Assumptions)
- **Never hardcode R8-minified identifiers:** Do not reference `Ldefpackage/...`, single-letter class/method/field names, or obfuscated parameter types in `definingClass`, `name`, or `parameters`.
- **Never declare partial `parameters` lists:** `morphe-patcher` enforces an exact parameter count and type match whenever `parameters` is specified. If any parameter type is obfuscated, omit `parameters` from the `Fingerprint` DSL and validate `method.parameterTypes.size` and individual parameter types inside `custom { method, _ -> ... }`.
- **Avoid over-strict `accessFlags` and `definingClass`:** R8 frequently strips `public`/`final` (leaving methods package-private) or moves lambdas into synthetic classes (`*$$ExternalSyntheticLambda*`). Only include `accessFlags` or `definingClass` when required to disambiguate multiple matches.
- **Anchor on stable signals:** Match against Android SDK / Google Play Services method calls (`methodCall(...)`), exact string literals (`string(...)`), return types, and opcode sequences.
- **Verify 1:1 uniqueness across all dex files:** Every fingerprint must resolve to **1 unique method** across `classes.dex`, `classes2.dex`, and `classes3.dex` in `base.apk`.

## 2. Bytecode & Resource Patching Rules
- **Enforce Resource + Bytecode parity:** When removing UI elements (ads, cross-promo cards, premium crowns, upgrade banners, rating/review prompts), collapse them in XML (`android:visibility="gone"`, `0dp` dimensions/margins so no empty gap remains) **and** neutralize their runtime `setVisibility(0)` / `setVisible(true)` / dialog triggers in bytecode.
- **Preserve Edge-to-Edge Insets (Android 15–17 / API 35+):** Keep `android:fitsSystemWindows="true"` (or top/bottom `WindowInsets` padding) on Activity root layouts and set `android:windowLightStatusBar="false"` so toolbars never draw behind the status bar.
- **Maintain Eye-Friendly AMOLED Palette:**
  - Screen backgrounds, hero headers, and system bars: `#000000` (pure AMOLED black)
  - Elevated cards, dialogs, and sheets: `#121413` / `#171A18` with `#222724` borders
  - Primary / secondary text: `#E4E7E5` / `#9BA39E` (avoid harsh `#FFFFFF` glare)
  - Signature accents (RAM gauge progress, icons, controls): `#10B981` / `#00B875` with `#172B23` gauge track
- **Protect core functionality:** Never alter app-closing logic, whitelist filtering, memory calculation, or legitimate progress/result flows.

## 3. Mandatory Verification Before Every Commit
- **Compilation alone is insufficient:** `./gradlew :patches:buildAndroid` only validates Kotlin syntax—it does not execute `Fingerprint.match()` or `Patch.execute()`.
- **Run headless `Patcher` tests:** Every patch edit must pass `./gradlew :patches:test :patches:buildAndroid`, executing `app.morphe.patcher.Patcher` end-to-end against `base.apk` from `App_Killer_v1.0.63_bundle.apks` (guarded with `Assumptions.assumeTrue` so CI skips cleanly when the local `.apks` is absent).
- **Clean temporary files and protect `.gitignore`:** Delete any `/tmp/*` extraction directories after testing, and never stage `.apks`, `.apk`, `.zip`, `morphe-signing.key`, `*.keystore`, `.local/`, or `App Killer-*-split-apks/` files. (`.gitignore` covers `*.apk`, `*.apks`, `*.zip`, `morphe-signing.key`, `*.keystore`, `.local/`, and `App Killer-*-split-apks/`.)

## 4. Git & Release Workflow Rules
- **Conventional Commits:** Use `fix:` for fingerprint or bug fixes (`v1.0.x`) and `feat:` for new patch features or UI improvements (`v1.x.0`).
- **Rebase before pushing:** Always run `git pull --rebase origin main` before `git push origin main` so `semantic-release` bot commits never cause push rejections.
- **Sync `dev` after every release:** Once GitHub Actions publishes a release, align `dev` to `main` (`git fetch origin main dev && git push --force-with-lease origin origin/main:dev`) so future backmerges never conflict. If a release workflow failed, run `git diff origin/main..origin/dev --stat` first to confirm no unmerged changes exist on `origin/dev` before force-updating.