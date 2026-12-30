# AGENTS — Twitter / Harpy Module

Read the root [AGENTS.md](../../AGENTS.md) first, then enforce every rule below when working on
`extensions/twitter/**` or `patches/src/main/kotlin/app/ra1nify/f4t/twitter/**`.

These rules are enforced automatically by `scripts/architecture-check.ps1` (13 checks).

## 1. First-Class UI — Zero UI Parasitism

- `HarpyActivity` is the primary Manifest entry point. It owns:
  - `android.intent.action.MAIN` + `android.intent.category.LAUNCHER`
  - `android.app.shortcuts` metadata (`res/xml/shortcuts.xml`, non-Grok shortcuts repointed to `HarpyActivity`)
  - Web `ACTION_VIEW` (`twitter.com`, `x.com`, `www.*`, `mobile.*`, `m.*`, `t.co`) and custom schemes (`x://`, `twitter://`)
  - Dedicated splash theme `@style/Theme.Harpy.Launch`
  - `ACTION_SEND` / `ACTION_SEND_MULTIPLE` (when `ShrinkStockUiPatch` is enabled)
- **Strictly forbidden**:
  - Hooking `com.x.android.main.MainActivity` (`onCreate`, `onNewIntent`, or any other method) or any other Stock UI Activity / Compose destination / presenter / ViewModel.
  - Re-introducing UI trampoline state or flags (`onMainCreate`, `EXTRA_STOCK_HANDOFF`, `stockHandoffPending`, `pendingDeepLinkUrl`, `captureHostActivity`).
  - Keeping `com.x.appicon.*` aliases pointing at `MainActivity` with duplicate `LAUNCHER` / `VIEW` filters.

## 2. Strict 3-Probe Headless Hook Ceiling

- `HarpyPatch.kt` may invoke **only** these three `HARPY_ENTRY->` methods:
  1. `captureAccountManager` (`AppAccountManager.<init>`)
  2. `captureUserComponentProvider` (`UserComponentProvider.<init>`)
  3. `onDmEntryWritten` (`dm_entry` post-commit SQLDelight return)
- All patch-time resolved obfuscated class maps (`createPost`, `graphqlRepo`, `graphql`, `xchat`) **must** be written to `assets/harpy_host_spec.txt` and loaded by `BackendInstaller.ensureHostSpecLoaded(...)`. Never synthesize bytecode registration methods on host classes (`f4tRegisterHarpyCompose`, `register*Class*`).
- Adding any new `HARPY_ENTRY->` hook requires explicit user approval and a corresponding update to `scripts/architecture-check.ps1`.

## 3. Layer Boundaries

- `extensions/twitter/.../*.java` (UI root): depends only on `backend/` (`HarpyBackend`, `HarpyLoginTransport`). No direct `twitter.stock.*`, `DmStore.*`, `XChatBridge.*`, `MessagesModel.*` mutations, `openConnection(`, or `Class.forName("com.x.*")` calls.
- `backend/`: **zero** host imports (`com.x.*`, `okhttp3.*`, `stock.*`).
- `stock/`: owns all host reflection, DI traversal, OkHttp/GraphQL/REST transport, login auth, and JSON parsing.
- Composition roots exempt from the UI-root import restriction (strict allowlist): `HarpyEntry`, `HarpyAccount`, `BackendInstaller` (plus `DmStore`, `XChatBridge` for DM host bridging).
- Layout widths must go through `HarpyLayout` or measured container widths — never direct `DisplayMetrics.widthPixels` in UI code.

## 4. Explicit Stock Fallback Rule

- Every intentional fallback into Stock X (Stock Login via `HarpyActivity.onOpenStockLogin`, account security via `NavIntents.openHostRoute`, Grok/Spaces/etc. via `NavIntents.openUrl`) **must** set `ComponentName(packageName, "com.x.android.main.MainActivity")` explicitly.
- **Never** launch an implicit `ACTION_VIEW` with `setPackage(selfPkg)` for a Twitter/X URL — because `HarpyActivity` owns `ACTION_VIEW`, it will loop back into Harpy instead of reaching Stock X.
- Keep `MainActivity` (`call.x.com` filter preserved) and the "Sign in with Stock X" fallback intact; never delete them in `ShrinkStockUiPatch`.

## 5. Shrink Stock UI Invariant

- Every Harpy code path — including cold-start bootstrap (`BackendInstaller.bootstrap`), logged-out login transport (`StockLoginAuth`), `MediaViewerActivity`, and deep-link handling (`HarpyActivity.routeLaunchDeepLink`) — **must** assume Stock `MainActivity` has **never** been created in the process.
- Deep-link entry from `DirectOpenActivity` / `l.l()` arrives wrapped in `com.x.deeplink.EXTRA_DEEP_LINK_INTENT` (or `ClipData`) and is unwrapped directly inside `HarpyActivity`.

## 6. Runtime, Build & Verification Rules

- **Java-only**, extension `minSdk = 28` (patch raises host APK `minSdk = 31`).
- **No lambdas (`->`)**, **no method references (`::`)**, **no `androidx.*` or `kotlin.*` imports**. Use anonymous classes.
- Keep `-dontoptimize` in `extensions/twitter/proguard-rules.pro`.
- Code comments and logs: **en-US only, concise**. Keep `en-US.json` and `zh-CN.json` keys 100% synced.
- Patches must be **fail-closed** and host-version agnostic (anchor strings, structural predicates, exact counts).
- Before finishing any change in this module, run:
  ```powershell
  powershell -NoProfile -ExecutionPolicy Bypass -File scripts/architecture-check.ps1
  .\gradlew.bat :extensions:twitter:compileReleaseJavaWithJavac :patches:compileKotlin --offline --no-build-cache --console=plain
  ```
- Do not build `.mpp`, push, publish, or control devices (`adb`) unless explicitly requested.
