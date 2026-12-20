# Extension `.mpe` & ProGuard Rules (`extensions/`)

Loaded when editing Java/Kotlin extension code or `extensions/proguard-rules.pro`. Full reference: `docs/guides/patch-conventions.md`.

## Module Layout

- One extension module per app (`extensions/<app>/`), registered via `extendWith("extensions/<app>.mpe")` in patch code and `extension { name = "extensions/<app>.mpe" }` in `build.gradle.kts`.
- Move helpers to a shared extension module only once two apps need them.
- List new extension source files in `docs/apps/<app>/README.md` before committing.

## Class responsibilities

Apply the [repository responsibility rule](../AGENTS.md#responsibilities-across-the-repository) to UI, data access, work scheduling and pure logic. See [extension examples](../docs/guides/patch-conventions.md#extension-responsibilities).

## Runtime Invariants

- **Disabled does nothing:** When a patch's setting is off, return immediately—no UI mutations, threads, database/file I/O, network calls, or work in hot hooks.
- **API 26 floor:** `./gradlew buildAndroid` runs `checkAndroidApi` (AnimalSniffer). Never suppress it; replace missing JDK APIs with Android-safe alternatives.
- **Exception safety:** Wrap injection-point entry methods in `try/catch` and log failures via Android `Log`; never swallow exceptions silently or crash the host app. (Trivial getters need no `try/catch`.)
- **Interacting with host classes:** Prefer adding a `patch_`-prefixed interface method over reflection.
- **No transition flash on overlays:** When a full-screen overlay navigates into a host screen, never call `close()` before triggering host navigation—keep the overlay mounted (and input-locked) until the destination screen attaches/binds (with a bounded safety timeout fallback). On Back return, attach synchronously in `onAttachedToWindow`/`bind` (never deferred with `post`) and hydrate from the saved in-memory snapshot so the underlying host screen never flashes.
- **Exact return-state restoration:** Persist and restore query, filters, active tab, pagination limit, list scroll `(index, top)`, and horizontal strip scroll together. Apply the scroll anchor after the list lays out populated rows, guard it so initial-load `resetScroll` never clobbers a pending restore, and consume the restore token once applied.
- **Modular extension classes:** Split distinct UI surfaces (custom views, pickers, row adapters, filter menus, screen controllers) into focused classes rather than accumulating god files.
- **Code style:** `@Nullable` where null is possible, `final` for primitive locals/fields, named constants over magic numbers, ASCII comments.
- **Resources:** English `values/` strings only; use `%s` placeholders (`%1$s` only with multiple args).

- **Compose interop:** For actions that appear after data arrives, test the first transition from unbound to ready. Check measured and visible bounds of the host and child, then activate the control. Keep fixed targets measured while hidden and disable input. A painted icon alone cannot prove hit testing works.

## ProGuard (`extensions/proguard-rules.pro`)

- Every static hook entry point called from Smali (`invoke-static`, `Lapp/tweakbox/extension/...`) and every `patch_`-prefixed interface must be kept from shrinking/obfuscation.
- Keep public extension classes/methods referenced by patch strings explicitly documented when adding custom keep rules.

## Testing

Pure extension logic can use JUnit under `extensions/<app>/src/test/java/` and run via `./gradlew check`.
