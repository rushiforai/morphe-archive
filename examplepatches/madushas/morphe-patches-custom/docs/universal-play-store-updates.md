# Block Play Store updates (universal)

`Block Play Store updates` is an opt-in universal patch (`default = false`) available for any
app. It detaches a patched build from Play Store updates by raising `android:versionCode` in
`AndroidManifest.xml` to `2147483647` (`Int.MAX_VALUE`), the highest value Android accepts. The
Play Store sees the installed build as newer than every published release and stops offering
updates.

## What it rewrites

- **Manifest:** reads the original `android:versionCode` (handling namespace/prefix variants and
  an already-detached `Int.MAX_VALUE` manifest idempotently), then sets it to
  `2147483647` in the resource finalizer.
- **Extension:** `app.template.extension.shared.updates.PlayStoreUpdatesPatch` provides
  `getVersionCode(PackageInfo)` and `getVersionCodeLong(PackageInfo)`. The original version code
  is baked into its static `originalVersionCode()` placeholder at patch time. `getVersionCode`
  returns the original value when the manifest version code is `Int.MAX_VALUE`;
  `getVersionCodeLong` replaces only the lower 32 bits and preserves `versionCodeMajor` in the
  upper 32 bits.
- **Bytecode:** in the bytecode finalizer, every app class outside `app.template.extension` is
  scanned for `iget ... Landroid/content/pm/PackageInfo;->versionCode:I` and
  `invoke-virtual ... PackageInfo;->getLongVersionCode()J` immediately followed by
  `move-result-wide`. Matches are rewritten in place to `invoke-static/range` calls into the
  extension helpers (the existing `move-result*` is kept). No extra registers are allocated, so
  live registers are not clobbered; high range receivers are supported. Call sites whose result
  register cannot be encoded (int `move-result` above `v255`, wide `move-result-wide` above
  `v254`) are skipped and counted in the patch log.

An APK whose manifest is already at `Int.MAX_VALUE` is left unchanged. If the extension already
carries a baked original version code (re-applying the patch to an already-patched APK), any
remaining unpatched call sites are still wired up. If no baked original is present, bytecode
hooking is skipped rather than returning zero from in-app version checks.

## Limits and incompatibilities

- The raised `versionCode` cannot be replaced by a lower stock or patched build without
  uninstalling the app; **later downgrades and stock updates are not possible**.
- **Root-mount setups are incompatible**: when a patched APK is mounted over a system/base
  package, the package manager's manifest and version code come from the mounted/base package,
  not the patched APK, and update/mount behavior may bypass or conflict with the patched
  manifest.
- Only direct `PackageInfo.versionCode` field reads and `PackageInfo.getLongVersionCode()` calls
  with an immediately following `move-result-wide` are rewritten. Native/JNI reads or other
  version APIs that do not go through these instructions will still see the raised manifest
  version code. The system and other apps intentionally see `Int.MAX_VALUE`; only the patched
  app's own `PackageInfo` reads are mapped back.
- Universal and off by default because it changes install/update behavior and is not suitable
  for every app.
