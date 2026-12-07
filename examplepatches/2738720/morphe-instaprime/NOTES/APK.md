# APK

Status: **operator supplied V8.1; awaiting GATE 1 confirmation** (2026-12-05). APK files live outside the repo at `C:\Users\Ovi\apks\`.

## Operator-supplied build (current candidate): V8.1 Clone

Source: operator download, `C:\Users\Ovi\Downloads\InstaPrime V8.1 64bit (Stable) Clone.apk` (filename says "(Stable)"). Copied to `C:\Users\Ovi\apks\instaprime-v8.1-arm64-clone.apk`.

| Field | Value |
|---|---|
| Size | 179,911,057 bytes |
| SHA-256 | `1226331FC74FFDCCC21A5C62F2E65A16F9B3B14A2C4CAEA514E32FF94AD4D97D` |
| Package | `com.instaprime.android` |
| versionName | `451.0.0.53.80` (same as V8.0. Base unchanged.) |
| versionCode | `2147483647` (same as V8.0, not unique) |
| Native ABI / sdk | arm64-v8a only / minSdk 28, targetSdk 36 |
| Signer SHA-1 | `61ed377e85d386a8dfee6b864bd85b0bfaa5af81` (same as V8.0) |
| Structure | `classes.dex` 5,824 B + `classes2.dex` 1,112 B (V8.0 had only `classes.dex`, 3,628 B). `assets/lib/libs.spo` 26.4 MB and `lib/arm64-v8a/libprimemods.so` 15.9 MB, same as V8.0. |

Pinning: versionName and versionCode are identical between V8.0 and V8.1. **Only the SHA-256 distinguishes them.** Every patch must pin the SHA-256 of the exact build.

## Candidate builds found

| Build | Channel | Status | Evidence |
|---|---|---|---|
| **V8.0 (Stable) 64bit Clone** | instaprime.net `/download/` → `install.instaprime.net` | Labelled "(Stable)" on the official download page and in the official changelog ("Version: 8.0 (Stable Release)", 27 Nov 2026) | Downloaded, verified below |
| V8.0 (Stable) 64bit UnClone | same | Stable, but package is `com.instagram.android` (stock Instagram package name) | Downloaded, rejected, out of scope |
| V8.1 "Bugs Fixed" | official Telegram @instaprimeofficial, 3 Dec 2026, Base 451.0.0.53.80 | Posted as "Release", not "Beta". Not yet on the website. No public file found: guessed `install.instaprime.net` names returned 404 | Telegram post via telemetr.io. **Unverified as stable.** |

Mirrors (APKPure, Uptodown, a2zapk, memudownload) list the same 451.0.0.53.80 base. Those mirrors show armeabi-v7a, or are unlabelled. They are not used.

## Chosen artifact (pending approval)

| Field | Value |
|---|---|
| Filename | `instaprime-v8.0-arm64-clone.apk` (source: `install.instaprime.net/InstaPrime V8.0 64bit (Stable) Clone.apk`) |
| Location | `C:\Users\Ovi\apks\instaprime-v8.0-arm64-clone.apk` (outside repo) |
| Size | 166,403,536 bytes |
| SHA-256 | `E662BA39B46C9C2DD6BA0B6AB4F7BEB88E094E007AF5B4E800F3BA230EF2D972` |
| Package | `com.instaprime.android` |
| versionName | `451.0.0.53.80` (InstaPrime release 8.0, base Instagram 451.0.0.53.80) |
| versionCode | `2147483647` (**not unique**; the same value appears on the UnClone build) |
| Native ABI | `arm64-v8a` only |
| minSdk / targetSdk | 28 / 36 |
| Format | single APK (not a split bundle). No merge needed. |
| Signer | SHA-256 `a40da80a…71bf5dc`, SHA-1 `61ed377e85d386a8dfee6b864bd85b0bfaa5af81`, MD5 `e89b158e4bcf988ebd09eb83f5378e87` |

Signer cross-check: MD5 `e89b158e…` matches Uptodown's listed certificate. SHA-1 `61ed377e…` matches APKPure's listed signature.

## Pinning consequence

`versionCode` cannot pin this build, because it is `2147483647` on both variants. Patches must pin on **versionName `451.0.0.53.80` AND the APK SHA-256** above. Any other build is a "wrong version" failure.

## Structure note (affects Phase 3)

- `classes.dex` is only 3,628 bytes. It is a loader, not the app.
- Most of the app code is not in dex. It sits in `assets/lib/libs.spo` (26.4 MB) and the native library `lib/arm64-v8a/libprimemods.so` (15.9 MB).
- `META-INF/PrimeMods.SF` and `assets/InstaPrime.zip` (1.65 MB) are also present.
- Consequence: smali patching the stock dex is unlikely to reach InstaPrime logic. The prior art's "prebuilt core" approach is likely needed. To be confirmed in Phase 3.
