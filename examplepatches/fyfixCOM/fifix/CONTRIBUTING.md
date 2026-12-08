# Contributing

Fifix patches Discord 355.10 for Android. Everything is offline: no remote code, no telemetry, no sign-in.

## Before anything else

```sh
python3 scripts/build.py            # toolchains, compile, every test, tests/libs/fifix-<version>.mpp
python3 scripts/build.py --check-metadata
```

`build.py` must end green before a branch is worth reviewing. It also refuses a release whose CHANGELOG entry
Morphe Manager can't split into sections (`scripts/release_notes.py --check`).

## What runs where

Tests are split by what they need, so you know what your machine can run:

| Tier | Needs | Run |
| --- | --- | --- |
| Offline | `work/tools` only | `python3 scripts/build.py` |
| Runtime | Node 22 | `node scripts/hbc/runtime_audit.cjs --built`, `node tests/badge_engine.cjs` |
| APKM | Discord **355.10 (355010)** APKM/APK in `~/uploaded_files` | `sh tests/test_all.sh` |
| UI | Chromium (`tests/ui/setup.sh`) | `ONLY=ui sh tests/test_all.sh` |

`sh tests/test_all.sh` steps are tagged: `build` is offline, `setup port ui boot verify` need the APKM.
`verify` is the one step that proves the output is loadable — it patches the real APKM with all 184 patches,
runs `tests/native/VerifyApk.kt`, then the dalvik verifier sweep (`scripts/verify_methods.py`).

## The rule both crashes taught us

Morphe's patcher accepts code that dalvik then rejects at class load. Two releases shipped that way:

* a `Context` parameter fed a constant register → `VerifyError` at startup;
* `if-eqz` on the callback parameter of a billing helper → `VerifyError` the first time it ran, because R8 had
  turned that parameter into a `long`.

So, when you write or change an injected prologue:

1. **Never branch on a parameter whose type you did not verify.** R8 widens parameters; branch on the *last*
   parameter (a callback or flag) and check the register is `< 16` and not wide.
2. **Return from a scratch register**, not from a parameter. A parameter can be wide or already hold a value the
   rest of the method needs.
3. **Require the self parameter** when you fingerprint an R8 instance method (`params.firstOrNull() == definingClass`),
   otherwise a static helper with the same shape and the same call will match first.
4. Run `python3 scripts/verify_methods.py <apk|mpp>` locally. CI runs it on every bundle; it fails on wide-register
   branches and on any method `MethodAnalyzer` can't type.

## Patches

* One patch per file section, grouped with `section(CORE|CHAT|VOICE_MEDIA|APPEARANCE|SERVERS_PROFILES|PRIVACY|ACCOUNT_RISK)`.
* Descriptions start with `Safe`, `Client-only:` or `Account risk:` — that prefix drives PATCHES.md and README counts,
  and `--check-metadata` fails if the numbers stop matching.
* In-app features stay **off** in Discord's settings; all patches are **on** in Morphe. A patch that changes Discord
  without the user switching the feature on is a bug.
* Text shown inside Discord goes through `tr()`/`pl()` in `patches/src/main/resources/fifix/bootstrap.js`, and every
  string needs all 29 languages (`scripts/i18n_strings.cjs` lists what is missing; `check_languages()` is fatal).

## Porting fixes from the wider family

Fixes reported against Venus, Bettercord or a fork usually apply here too, because the same upstream code sits
behind all of them. Check a report against this bundle before taking it — the fingerprints, the Discord
version and the runtime differ — and record the result in `CHANGELOG.md` under *Bug Fixes* with the
reporter's symptom, so the next person doesn't re-check it.

## Commits and releases

* Commit as `fyfixCOM <pashakeren100@gmail.com>`.
* `gradle.properties` holds the single version; `patches-bundle.json` is generated, never hand-edited.
* Releases are tagged `vX.Y.Z`; CI builds, signs (`.github/workflows/build.yml`), and publishes on tag push.
  Keep an encrypted offline backup of `MORPHE_SIGNING_KEY` outside CI/build machines — losing it prevents
  Morphe Manager from verifying subsequent updates under `morphe-signing.pub`.
  `scripts/release.sh <version>` does the whole sequence in order and stops at the first failed check.
* `0.1.x` is for fixes to this Discord build. A new Discord version is `0.2.0` and needs its own patch port — see
  `README.md` for what a port touches.
