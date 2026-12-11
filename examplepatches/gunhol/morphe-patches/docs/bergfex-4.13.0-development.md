# Bergfex 4.13.0 development results

The initial private source release **v1.0.0** supported 4.7.1/code 333 only.
Its release workflow, generated manifest, and downloaded asset were validated.

On October 8, 2026, the user confirmed that 4.7.1 worked on-device and authorized
publication of the 4.13.0 port. Later that day, the user reported 4.13.0 worked
on-device too and requested replacing v1.1.0 with only non-experimental 4.13.0/code
358 support. 4.7.1 is dropped from the replacement. The artifacts below record
the preceding development checks, separately from the user's device test.

## Why the port changes the mutation

4.7.1's `Lln/u;` is a dedicated license mapper. 4.13.0's unique matching method
in `Lyk7;` is a merged R8 dispatcher containing 29 switch cases plus a default.
`Lim7;` supplies discriminator 1 for the license mapping. Other cases configure
JSON, transform data, and handle preferences and unrelated callbacks.

The development patch changes only the Free and Lifetime `SGET_OBJECT` field
references to the already existing Subscription reference. Each replacement
preserves its destination register and instruction width. It does not delete
branches, casts, exception handling, or the other callbacks. This narrower mutation
works for both app versions despite their different obfuscated enum descriptors.

## Verified locally

- The `.mpp` compiles for JVM and Android, and Desktop applies it successfully to
  both clean inputs, rebuilding and signing both APKs.
- The stricter runnable check compares the complete original method body with
  exactly the two intended field-reference substitutions. It passes for both the
  22,597-class 4.13.0 input and the 29,601-class 4.7.1 input, retaining every class
  and the unchanged Pro enum.
- Both manifests, resource tables, and all 12 native library files per input are
  byte-for-byte unchanged. The reference APK's native helpers are absent.
- Independent Android `apksig` verification passes for both APK v2 signatures.
- A disposable 4.13.0/code 333 fixture is rejected even with `--force`, proving
  that the guard checks exact version/code pairs rather than independent lists.
- The original supplied inputs are unchanged. No APK has been installed.

Artifacts and reports, all ignored by Git:
- `patches/build/libs/patches-1.1.0-dev.mpp`
- `artifacts/bergfex-4.13.0-patched-dev.apk`
- `artifacts/bergfex-4.7.1-patched-dev.apk`
- `artifacts/patch-4.13.0-dev-result.json`
- `artifacts/patch-4.7.1-dev-result.json`
- `artifacts/rejected-mismatched-build.json`

To repeat the structural checks:

```sh
python3 scripts/check_premium_patch.py artifacts/original-4.13.0-smali \
  artifacts/patched-4.13.0-dev-smali artifacts/bergfex-4.13.0-patched-dev.apk
python3 scripts/check_premium_patch.py artifacts/original-smali \
  artifacts/patched-4.7.1-dev-smali artifacts/bergfex-4.7.1-patched-dev.apk
```

## Remaining verification

The user reported successful 4.13.0 operation on-device. Coverage of every premium
feature, process restart, and server-backed operation was not separately specified.
Changed local status is not a genuine subscription or assurance of backend access.
No installation, replacement, uninstallation, or data wipe was performed by the
assistant. The user independently tested 4.7.1 successfully.

## Reusable skill

The versioned skill source is `skills/morphe-patching/`; its discoverable installed
copy is `~/.codex/skills/morphe-patching/`. Invoke `$morphe-patching` for future app
patch requests. The official skill validator passes for both copies. A read-only
forward evaluation correctly identified the merged-dispatcher hazard and the
private Manager manifest/release/credential requirements. It identified the
Manager UI's `public_repo` default token link as insufficient for private sources;
that concrete warning was added to the distribution reference.

The skill separates toolchain/distribution guidance from Bergfex-specific findings.
It does not assume that other applications use these enum names or that all
premium features can be enabled locally.
