# Pillo patches for any version

Six features have a sibling patch named `<regular name> (Experimental, any version)`: hybrid lock-screen
notifications, local backup and restore, JSON weight import, JSON weight export, weight change summaries and
weight in Progress. **Premium and ad-free** also has an any-version sibling. It resolves the
coroutine launch, state-flow update and profile callback from the APK before validating and
applying the same three edits as the regular patch.

The siblings declare one target without a version (minimum API 28) and never read the version while patching.
The regular patches keep their exact version lists. Select one variant of each feature: selecting both fails.

## How a release is resolved

`PilloResolver` maps the reviewed 0.6.27 names to the names in the selected app, per feature. Each rule uses
app-named signatures, constants, call sites or method shape, and must have exactly one answer.
`Pillo627.t(...)` then translates through that table, so contracts and hooks are the same code as the regular
patches. `Pillo627.anyVersion(...)` runs in this order:

1. Reject an app that already has the feature.
2. Resolve every name, check the contracts, and apply the hooks to copies of the methods.
3. Write the names into the runtime (`NativeNames.table()`), then apply the hooks to the app.

A missing or ambiguous rule stops the patch in step 1 or 2, before that patch changes the app. The runtime also
fails on a name the patch did not resolve. Regular patches leave the table empty and behave as before.

Facts that are not names are resolved too:

- Backup: Room schema version and identity from the generated `AppDatabase_Impl`, and the oldest schema reachable
  through consecutive `getMIGRATION_x_y` getters. Restore accepts any Pillo version tag, then judges the staged
  database: known releases must match their known identity, newer schemas are refused, older ones are upgraded
  with the native migrations, and the result must match the installed identity.
- Import: `TrackerEvent` constructor positions. A new nullable parameter is passed as null; a new required one is
  rejected.
- Import and export: `firstOnIO`, or `flowOn` + `Dispatchers.IO` + `first` when the helper is gone.

Releases with readable Compose names (0.6.20) use the older hooks and runtime for backup, import, summaries and
Progress. Backup on that path still requires the 0.6.20 database identity.

## Verification

`:patches:verifyPilloAnyVersion` resolves the original 0.6.27, 0.6.30 and 0.6.31 DEX and compares names, facts and
hooked methods with the regular patches. It checks that every name used by the runtime sources is in the table and
that removed, duplicated, ambiguous or already patched classes are rejected. For 0.6.20 it applies the hooks to copies.

Morphe Desktop 2.8.0 applied all six siblings to the 0.6.27, 0.6.30 and 0.6.31 originals and to the 0.6.20 base APK.
On the first three, the only methods that differ from the regular output are the four `NativeNames.table()` methods.
With bundle 0.25.6, all seven experimental patches applied together to the 0.6.31 original XAPK.
The premium verifier also confirmed the same three edits as the regular patch on 0.6.27, 0.6.30 and 0.6.31.

## Limits

- Not tested on a device. Export on 0.6.20 has no regular counterpart, so its runtime has never been compared.
- No other release was available. A release that renames an app class or method, changes a hooked screen, or
  changes a method shape is rejected and needs a new rule.
- Structure cannot prove behaviour: a release that keeps every shape but changes what the code does would be accepted.
- Weight in Progress runs after weight change summaries. If it is rejected, summaries has already been applied in that
  run; Morphe discards the output unless told to continue on errors.
