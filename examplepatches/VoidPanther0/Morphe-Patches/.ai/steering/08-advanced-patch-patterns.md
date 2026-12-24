# Advanced Patch Patterns

Patterns adapted from real Morphe patch repos. The API names below are
verified against `docs/`; when a legacy example uses `bytecodePatch` or
`resourcePatch`, write the 2.9.0 equivalent with `patch { }` unless the project
still builds against the legacy API.

## Configurable patch options

Options make one patch cover several user choices. Declare them inside the
patch block and delegate them:

```kt
val patch = patch(name = "Example", default = false) {
    val enabled by booleanOption(
        title = "Enabled",
        default = false,
        key = "enabled",
        description = "Turn this behavior on.",
    )
    val orientation by stringOption(
        title = "Orientation",
        default = "landscape",
        key = "orientation",
        description = "Force a fixed screen orientation.",
        values = linkedMapOf(
            "Landscape" to "landscape",
            "Portrait" to "portrait",
        ),
    )
    val width by intOption(
        title = "Outline width",
        default = 2,
        key = "outlineWidth",
        description = "Width in dp.",
    )

    execute {
        if (enabled) {
            // ...
        }
    }
}
```

Rules:

- Every option has a stable `key`, a clear `title`, a safe `default` and a
  `description`.
- Validate user input in `execute`. On invalid input, log a warning and return
  instead of crashing the whole patch.
- Use `values` for a fixed choice set.
- Use `listOption` only when the patcher version exposes it. Confirm its
  signature in `docs/4_apis.md` or the patcher source; do not guess.
- Do not add an option for something the code can decide reliably.

## SDK initialization hooks

Disabling an SDK at init is usually smaller than removing every call site.

- Fingerprint the SDK's init method, not the app that calls it.
- Match all overloads, then only stub methods that return `void` and have a body.
- Keep a counter and log how many overloads were patched.
- Log a warning when nothing matched; do not silently do nothing.
- Some apps gate content on init callbacks. Aggressive init blocking can hang
  them. Say so in the patch description.

Shape:

```kt
execute {
    var patched = 0
    SdkInitFingerprint.matchAll().forEach { match ->
        val method = match.method
        if (method.returnType == "V" && method.implementation != null) {
            method.addInstructions(0, "return-void")
            patched++
        }
    }
    if (patched == 0) logger.warning("SDK init not found; no changes applied")
}
```

Prefer gating the load/show path when the app needs the SDK object to exist.
Use `returnEarly(...)`/`returnLate(...)` for non-void decision methods.

## Warning logs vs fatal exceptions

Use a warning and a no-op when the target is optional or the app can run
without the patch:

- an SDK that is not present in this app
- a manifest entry that does not exist
- an optional theme or resource

Use `PatchException` (or `error(...)`) when continuing would produce a broken
or misleading APK:

- a byte assertion at a pinned native offset fails
- a required fingerprint matches zero or several methods
- the output would be dex-less or unsigned
- a required input APK/split is missing

Never swallow an exception that means the patch did not apply. Log the exact
observed value and the recovery step.

## Manifest surgery with resources

Use `resourceXml("AndroidManifest.xml")` in 2.9.0, or `document(...)` when a
legacy example needs DOM APIs. Close the document with `use`.

Typical operations:

- remove `<uses-permission>` entries by `android:name`
- remove `<activity>`, `<provider>`, `<service>` or `<meta-data>` entries
- add or remove `<queries>` packages
- set `<application>` attributes such as `android:allowBackup`,
  `android:hasFragileUserData` and `android:extractNativeLibs`
- set `android:screenOrientation` and merge `android:configChanges`
- add permissions only when the patched feature needs them

Rules:

- Match names by exact value or a deliberate suffix. Some vendors prefix a
  provider with the app package.
- Iterate a live DOM list backwards when removing nodes.
- Count changes and log `removed N`, or warn when zero.
- Preserve unrelated attributes and existing `configChanges` flags.
- Never edit binary `resources.arsc` by hand.

## Universal runtime overlays

A universal overlay works without package-specific fingerprints:

- The patch discovers the real `Application.onCreate`, or falls back to the
  launcher Activity's `onCreate`.
- It injects a small bridge with safe temporary registers, then the extension
  does the runtime work.
- The extension registers `ActivityLifecycleCallbacks`, attaches views to the
  Activity content and isolates module failures.
- Configuration is serialized into the patch and decoded in the extension.
- Activity modules, statistic modules and hook modules have separate base
  classes and independent failure boundaries.
- If attachment fails, the host app continues without the overlay.

Rules:

- Keep patch-time discovery and configuration in Kotlin; keep UI and runtime
  behavior in the extension.
- Do not keep destroyed Activities in static fields.
- Inject after `invoke-super` for Activity fallbacks so AppCompat, Unity and
  Godot activities have completed framework setup.
- Make the bridge idempotent: detect its own marker and report “already
  injected”.
- Use range invokes when the target frame may have more than 16 registers.

## Play Services and MicroG helpers

- Prefer existing Morphe helpers for GMS/MicroG package and signature handling.
- Make the GMS package name and main Activity configurable when they vary.
- Do not fake a signature when the app verifies server-side state; document the
  limit.
- Keep the original app package unless a rename patch is explicitly requested.
- Test login, Play Integrity and purchase flows, or say which one you could not
  test.

## Ad and analytics hooks

Order of preference:

1. Stop the request or init once.
2. Gate the load/show decision.
3. Hide the container or view.

Never break a rewarded callback silently. If the app needs the callback, call
the success path with a harmless result or leave the SDK alive and gate only the
display.

For telemetry, prefer disabling the client or event method once over deleting
every call. Do not remove crash reporting unless asked.

## Verification

- [ ] Option defaults and invalid values behave.
- [ ] Each hook is idempotent.
- [ ] A zero-match path warns or throws as designed.
- [ ] Manifest changes read back from the output APK.
- [ ] SDK-disabled app still launches and reaches the main screen.
- [ ] Rewarded/interstitial flows still complete or are documented as blocked.
- [ ] Static, packaging and runtime results are labelled separately.
