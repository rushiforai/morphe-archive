# Patching tooling

Stdlib-only Python helpers for the loop **device -> analysed tree ->
fingerprints -> build -> apply -> install -> A/B -> verify**. These scripts are
ported from [`franticg33k/morphe-patches`](https://github.com/franticg33k/morphe-patches)
under GPL-3.0. See `LICENSE` and `NOTICE` in this directory.

Requires `adb` and a JVM on `PATH`, plus `apktool` (on `PATH` or a standalone
jar). Windows, Linux and macOS are supported.

## Quick start

```bash
python tools/pipeline.py doctor --fix

python tools/intake.py --package <package>
python tools/blutter_stage.py --package <package>
# ... run blutter yourself, then:
python tools/blutter_stage.py --package <package> --check

# write the patch and tools/appdata/<key>.yml

python tools/verify.py --app <key> --no-build --no-clean
python tools/patch.py --package <package>
python tools/device.py ab --plan <key> --stock apks/<key> --patched apks/<key>-patched
```

## Pre-release / hygiene gates

- Preferred compact gate: `python tools/verify.py --all` (parser self-tests,
  clean `buildAndroid`, bundle/DEX and fingerprint checks). Also run the Kotlin
  smoke gate `./gradlew test` before release/deploy commits (APK fixtures may be
  skipped only with explicit `assumeTrue` reason).
- Tool-first rule: use `python tools/*.py` helpers instead of raw `jadx`,
  `apktool`, or verbose `./gradlew` commands when a helper exists; never dump
  full decompiled files or full build logs into context.
- Keep `PROJECT_CONTEXT.md` (when used in a patch bundle repo) generic: scope,
  clean-room/provenance rules, no secrets/private keys/app-specific private data.
- Provenance: record upstream repo/path/URL + license note for borrowed ideas;
  reimplement clean-room. No copied proprietary code or real third-party app
  package names in shared docs/examples.
- Checksum hygiene: record SHA-256 for APK fixtures/splits/bundles; never fake
  hashes/tests/signatures. Verify pinned tool checksums when available.

One command for build, gate, apply, install and A/B:

```bash
python tools/pipeline.py loop --package <package> --install --ab
```

## Commands

| Command | Does |
|---|---|
| `pipeline.py doctor [--fix]` | Environment check with a fix per failure; `--fix` fetches the pinned desktop CLI |
| `pipeline.py loop --package P [--install] [--ab] [--skip-build]` | Build -> static gate -> apply -> install -> A/B |
| `pipeline.py dexcheck --apk A --app K` | Fast DEX descriptor/string pre-check (APK/APKM/XAPK), no Gradle/jadx |
| `dexcheck.py --apk A --app K` | Same check directly; accepts `--spec` or `--class/--method/--return/--params` |
| `pipeline.py decompile --apk A [--app K] [--with-res]` | Run jadx and apktool concurrently into `workspace/<app>/` |
| `pipeline.py update-app --apk A --app K [--with-res] [--skip-decompile]` | Fast update path: recon + dexcheck, decompile only if fingerprints fail |
| `pipeline.py auto-extract A [--app K] [--out F] [--decoded D]` | Unpack/decode + 8-category scan -> `workspace/<app>/targets.md` |
| `auto_extract.py A --out F [--app K] [--decoded D]` | Unified APK/APKM/XAPK/APKS extractor + ranked target scanner (stdlib only) |
| `intake.py --package P` | Pull all splits, apktool the base, stage natives, find AOT magic, ad-SDK census |
| `intake.py --package P --recon A` | Fast in-memory APK recon -> `workspace/<app>/recon.json` |
| `intake.py --package P --census-only` | Census without a device |
| `fingerprints.py --list` | List apps and fingerprint counts |
| `fingerprints.py --app K` | Assert each fingerprint resolves exactly once |
| `fingerprints.py --app K --bundle x.mpp` | Also check compiled literals in a bundle |
| `desktop.py --setup` / `--which` | Download/sha256-verify the pinned Morphe desktop CLI / print what runs |
| `desktop.py run <args...>` | Run the desktop CLI directly |
| `patch.py --package P` | Merge splits, patch, graft changed entries back, align, sign |
| `patch.py --apk A` / `--splits D` | Same for one APK / a split directory |
| `patch.py --package P --list` | List compatible patches without patching |
| `device.py ab --plan K --stock D --patched D2` | Install stock, run scripted pass, install patched, run again, diff markers |
| `device.py pass --plan K --label L` | One scripted pass against the installed app |
| `device.py install --dir D [--fresh]` | Install an APK or split set |
| `device.py shot` / `markers --plan K --log F` | One screenshot / count markers in a log |
| `verify.py --all` | Parser tests, clean, `buildAndroid` last, bundle/dex checks, all fingerprints |
| `verify.py --all --no-build` | Same checks against the newest existing bundle |
| `blutter_stage.py --package P` | Stage natives, write `BLUTTER.md`, summarise blutter output |
| `test_dexdesc.py`, `test_miniyaml.py`, `test_platform.py`, `test/auto_extract_test.py` | Unit tests for the parsers, resolvers, bundle handling and 8-category scanner |

## App data

`tools/appdata/<key>.yml` mirrors each app's fingerprint set so the harness can
check it independently of the Kotlin source. Create it per app; see
`appdata/README.md`.

`tools/testplans/<key>.json` drives the scripted device pass. See
`testplans/README.md`.

## Platform resolution

Each platform choice is a candidate list plus an override, resolved in
`common.py` and printed by `doctor`:

| What | Order tried | Override |
|---|---|---|
| JVM | Android Studio JBR for this platform, then `java` on `PATH` | `MORPHE_JBR` |
| Android SDK | `ANDROID_HOME`, `ANDROID_SDK_ROOT`, platform defaults | either env var |
| build-tools | newest stable directory under `<sdk>/build-tools` | - |
| apktool | `apktool` on `PATH`, then a standalone jar | `PATH` or `~/Downloads/apktool.jar` |
| gradle | `gradlew.bat` on Windows, `./gradlew` elsewhere | - |
| device | `--serial`, `ANDROID_SERIAL`, then the only attached device | either |

The JBR is a preference, not a requirement: JDK 17 or 21 works, but a JDK
newer than 21 can break the release build.

## Reverse-engineering reminders

- Anchor on strings and signatures, not on `definingClass` (R8 renames it).
- Never "first match wins"; assert exactly once.
- Stub the callee; do not remove call sites.
- `accessFlags` is exact int equality, not a mask.
- Dart `print()` is stripped in release AOT; use observable state instead.
- Prefer stopping the request over stopping the show.

## Layout

```text
tools/
  common.py          shared paths, platform resolvers, adb, gradle, SDK, smali, zip
  dexdesc.py         dex descriptor tokeniser          <- tested
  dexcheck.py        fast DEX descriptor/string pre-check (APK/APKM/XAPK), no Gradle/jadx
  auto_extract.py    unified unpack/decode + 8-category target scanner -> targets.md
  miniyaml.py        tiny YAML subset                  <- tested
  test_platform.py   per-platform resolver branches    <- tested
  fingerprints.py    fingerprint harness
  intake.py          device -> analysed tree + ad census
  blutter_stage.py   stage Flutter natives, write BLUTTER.md
  desktop.py         locate/verify/download the pinned desktop CLI
  patch.py           merge splits -> patch -> graft -> zipalign -> sign
  device.py          scripted device pass + stock/patched A/B marker diff
  pipeline.py        doctor + the whole loop
  verify.py          pre-commit gate
  appdata/<key>.yml  per-app fingerprints
  testplans/<key>.json per-app device pass
```
