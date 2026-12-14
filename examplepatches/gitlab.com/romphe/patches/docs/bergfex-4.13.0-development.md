# Bergfex 4.13.0 development results

Local premium patch for `com.bergfex.mobile.android` 4.13.0 (code 358).
The artifacts below record the development checks.

## Why the port changes the mutation

4.7.1's `Lln/u;` is a dedicated license mapper. 4.13.0's unique matching method
in `Lyk7;` is a merged R8 dispatcher containing 29 switch cases plus a default.
`Lim7;` supplies discriminator 1 for the license mapping. Other cases configure
JSON, transform data, and handle preferences and unrelated callbacks.

The development patch changes only the Free and Lifetime `SGET_OBJECT` field
references to the already existing Subscription reference. Each replacement
preserves its destination register and instruction width. It does not delete
branches, casts, exception handling, or the other callbacks. This narrower
mutation survives R8 reshaping across bergfex builds despite their different
obfuscated enum descriptors.

## Verified locally

- The `.mpp` compiles for JVM and Android, and Desktop applies it successfully to
  the clean 4.13.0 input, rebuilding and signing the APK.
- The stricter runnable check compares the complete original method body with
  exactly the two intended field-reference substitutions. It passes for the
  22,597-class 4.13.0 input, retaining every class and the unchanged Pro enum.
- The manifest, resource table, and all 12 native library files of the input are
  byte-for-byte unchanged. The reference APK's native helpers are absent.
- Independent Android `apksig` verification passes for the APK v2 signature.
- A disposable 4.13.0/code 333 fixture is rejected even with `--force`, proving
  that the guard checks exact version/code pairs rather than independent lists.
- The original inputs are unchanged.

Artifacts and reports, all ignored by Git:
- `patches/build/libs/patches-VERSION.mpp`
- `artifacts/bergfex-4.13.0-patched-dev.apk`
- `artifacts/patch-4.13.0-dev-result.json`
- `artifacts/rejected-mismatched-build.json`

To repeat the structural checks:

```sh
python3 scripts/check_premium_patch.py artifacts/original-4.13.0-smali \
  artifacts/patched-4.13.0-dev-smali artifacts/bergfex-4.13.0-patched-dev.apk
```

## Limits

Local Pro status is not a genuine purchase or assurance of backend access.
Static validation does not claim coverage of every premium feature or
server-backed operation.

## Reusable skill

The versioned skill source is `skills/morphe-patching/`; its discoverable
installed copy is `~/.codex/skills/morphe-patching/`. Invoke
`$morphe-patching` for future app patch requests. The official skill
validator passes for both copies. A read-only forward evaluation correctly
identified the merged-dispatcher hazard and the private Manager
manifest/release/credential requirements. It identified the Manager UI's
`public_repo` default token link as insufficient for private sources; that
concrete warning was added to the distribution reference.

The skill separates toolchain/distribution guidance from Bergfex-specific
findings. It does not assume that other applications use these enum names or
that all premium features can be enabled locally.
